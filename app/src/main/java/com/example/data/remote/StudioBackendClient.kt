package com.example.data.remote

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class BackendNotConfiguredException : IllegalStateException(
    "Secure backend endpoint is not configured."
)

data class MusicGenerationRequest(
    val prompt: String,
    val genre: String,
    val vocalMode: String, // "instrumental", "male", "female"
    val durationSeconds: Int = 60,
)

data class VideoGenerationRequest(
    val prompt: String,
    val aspectRatio: String,
    val durationSeconds: Int = 5,
    val referenceImageBytes: ByteArray? = null,
)

data class MediaJobResult(
    val jobId: String,
    val status: String, // "queued", "processing", "completed", "failed"
    val progressPercent: Int = 0,
    val mediaUrl: String? = null,
    val errorMessage: String? = null,
)

/**
 * Real HTTPS client for a user/operator-hosted creative AI backend server.
 * Keeping secret provider API keys (for Lyria/Suno/Udio/Veo/Runway/Kling) strictly on the server
 * ensures no secret API keys are ever embedded in the Android APK.
 *
 * Expected REST API contract:
 *  - POST {baseUrl}/api/music/generate   -> { "jobId": "...", "status": "processing|completed", "mediaUrl": "..." }
 *  - POST {baseUrl}/api/video/generate   -> { "jobId": "...", "status": "processing|completed", "mediaUrl": "..." }
 *  - GET  {baseUrl}/api/jobs/{jobId}     -> { "jobId": "...", "status": "...", "progress": 0..100, "mediaUrl": "...", "error": "..." }
 */
class StudioBackendClient {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    fun isValidSecureEndpoint(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) && trimmed.length > 10
    }

    suspend fun requestMusicGeneration(
        baseUrl: String,
        requestData: MusicGenerationRequest,
        onProgress: (Int) -> Unit,
        outputFile: File,
    ): File = withContext(Dispatchers.IO) {
        val normalized = normalizeBaseUrl(baseUrl)
        val bodyJson = JSONObject().apply {
            put("prompt", requestData.prompt)
            put("genre", requestData.genre)
            put("vocalMode", requestData.vocalMode)
            put("durationSeconds", requestData.durationSeconds)
        }
        val job = startJob("$normalized/api/music/generate", bodyJson)
        val finalUrl = awaitJobCompletion(normalized, job, onProgress)
        downloadFile(finalUrl, outputFile)
    }

    suspend fun requestVideoGeneration(
        baseUrl: String,
        requestData: VideoGenerationRequest,
        onProgress: (Int) -> Unit,
        outputFile: File,
    ): File = withContext(Dispatchers.IO) {
        val normalized = normalizeBaseUrl(baseUrl)
        val bodyJson = JSONObject().apply {
            put("prompt", requestData.prompt)
            put("aspectRatio", requestData.aspectRatio)
            put("durationSeconds", requestData.durationSeconds)
            if (requestData.referenceImageBytes != null) {
                put(
                    "referenceImageBase64",
                    Base64.encodeToString(requestData.referenceImageBytes, Base64.NO_WRAP)
                )
            }
        }
        val job = startJob("$normalized/api/video/generate", bodyJson)
        val finalUrl = awaitJobCompletion(normalized, job, onProgress)
        downloadFile(finalUrl, outputFile)
    }

    private fun normalizeBaseUrl(baseUrl: String): String {
        val trimmed = baseUrl.trim().trimEnd('/')
        if (trimmed.isEmpty()) throw BackendNotConfiguredException()
        if (!isValidSecureEndpoint(trimmed)) {
            throw IllegalArgumentException("Backend URL must start with https:// for security.")
        }
        return trimmed
    }

    private fun startJob(endpoint: String, payload: JSONObject): MediaJobResult {
        val req = Request.Builder()
            .url(endpoint)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                val parsedError = runCatching { JSONObject(raw).optString("error") }.getOrNull()
                throw IllegalStateException(
                    parsedError?.takeIf { it.isNotBlank() }
                        ?: "Backend returned HTTP ${res.code}"
                )
            }
            val json = JSONObject(raw)
            return MediaJobResult(
                jobId = json.optString("jobId"),
                status = json.optString("status", "processing"),
                progressPercent = json.optInt("progress", 10),
                mediaUrl = json.optString("mediaUrl").takeIf { it.isNotBlank() },
                errorMessage = json.optString("error").takeIf { it.isNotBlank() },
            )
        }
    }

    private suspend fun awaitJobCompletion(
        baseUrl: String,
        initialJob: MediaJobResult,
        onProgress: (Int) -> Unit,
    ): String {
        onProgress(initialJob.progressPercent.coerceIn(5, 95))
        if (initialJob.status.equals("completed", ignoreCase = true) && !initialJob.mediaUrl.isNullOrBlank()) {
            onProgress(100)
            return initialJob.mediaUrl
        }
        if (initialJob.status.equals("failed", ignoreCase = true)) {
            throw IllegalStateException(initialJob.errorMessage ?: "Generation failed on backend.")
        }
        if (initialJob.jobId.isBlank()) {
            throw IllegalStateException("Backend did not return a jobId or mediaUrl.")
        }

        repeat(60) {
            delay(3000)
            val req = Request.Builder()
                .url("$baseUrl/api/jobs/${initialJob.jobId}")
                .get()
                .build()
            val result = client.newCall(req).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    throw IllegalStateException("Job status check failed (HTTP ${res.code})")
                }
                val json = JSONObject(raw)
                MediaJobResult(
                    jobId = initialJob.jobId,
                    status = json.optString("status", "processing"),
                    progressPercent = json.optInt("progress", 25),
                    mediaUrl = json.optString("mediaUrl").takeIf { it.isNotBlank() },
                    errorMessage = json.optString("error").takeIf { it.isNotBlank() },
                )
            }
            onProgress(result.progressPercent.coerceIn(10, 95))
            when (result.status.lowercase()) {
                "completed" -> {
                    val url = result.mediaUrl
                        ?: throw IllegalStateException("Job completed without a mediaUrl.")
                    onProgress(100)
                    return url
                }
                "failed", "error" -> {
                    throw IllegalStateException(result.errorMessage ?: "Media generation failed on server.")
                }
            }
        }
        throw IllegalStateException("Timed out waiting for media generation job.")
    }

    private fun downloadFile(mediaUrl: String, outputFile: File): File {
        if (!mediaUrl.startsWith("https://", ignoreCase = true)) {
            throw IllegalStateException("Backend returned an insecure media URL.")
        }
        val req = Request.Builder().url(mediaUrl).get().build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException("Failed to download generated media (HTTP ${res.code}).")
            }
            val body = res.body ?: throw IllegalStateException("Empty media response body.")
            outputFile.parentFile?.mkdirs()
            FileOutputStream(outputFile).use { out ->
                body.byteStream().copyTo(out)
            }
        }
        return outputFile
    }
}
