package com.example.data.remote

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val STUDIO_SYSTEM_INSTRUCTION = """
You are the creative AI assistant inside "AI Studio AR Master" (ای‌آی استودیو | ای‌آر مستر).
Guidelines:
- Respond fluently in the same language the user writes in (Persian / فارسی or English).
- Help users brainstorm, write prompts for AI music/image/video generation, write lyrics, analyze uploaded images, and answer creative or technical questions.
- Keep responses clean, structured, and easy to read on mobile screens without broken markdown tables.
"""

data class ChatTurn(
    val role: String, // "user" or "model"
    val text: String,
)

enum class StudioAspectRatio(val labelFa: String, val labelEn: String, val apiRatio: AspectRatio) {
    SQUARE("مربع ۱:۱", "Square 1:1", AspectRatio.SQUARE_1x1),
    PORTRAIT("عمودی ۳:۴", "Portrait 3:4", AspectRatio.PORTRAIT_3x4),
    LANDSCAPE("افقی ۴:۳", "Landscape 4:3", AspectRatio.LANDSCAPE_4x3),
    WIDE("سینمایی ۱۶:۹", "Wide 16:9", AspectRatio.LANDSCAPE_16x9),
}

class GeminiAiService {
    private val sharedSystemInstruction by lazy {
        content { text(STUDIO_SYSTEM_INSTRUCTION) }
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction,
        )

    private val primaryChatModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun createImageModel(ratio: StudioAspectRatio): GenerativeModel {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(ratio.apiRatio)
                .setImageSize(ImageSize.SIZE_1K)
                .build()
        }
        return Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = config,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryChatModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackChatModel) }
    }

    suspend fun streamChatReply(
        history: List<ChatTurn>,
        userPrompt: String,
        image: Bitmap? = null,
        onChunk: (accumulatedText: String) -> Unit,
    ): String {
        val effectiveHistory: List<Content> = history.map { turn ->
            val safeRole = if (turn.role == "model") "model" else "user"
            content(safeRole) { text(turn.text) }
        }

        val finalPromptText = when {
            userPrompt.isNotBlank() -> userPrompt
            image != null -> "Please analyze and describe this image clearly."
            else -> throw IllegalArgumentException("Prompt cannot be empty.")
        }

        val promptContent = content("user") {
            if (image != null) {
                image(image)
            }
            text(finalPromptText)
        }

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            val stream = if (effectiveHistory.isNotEmpty()) {
                model.startChat(history = effectiveHistory).sendMessageStream(promptContent)
            } else {
                model.generateContentStream(promptContent)
            }

            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }

            val result = accumulated.toString().trim()
            if (result.isEmpty()) {
                throw IllegalStateException("Empty response from Gemini.")
            }
            result
        }
    }

    /**
     * Generates a REAL image via Firebase AI Logic using gemini-nano-banana-2.1.
     * Never returns fake placeholder drawings or mock assets on failure.
     */
    suspend fun generateRealImage(
        prompt: String,
        styleTag: String,
        ratio: StudioAspectRatio,
        referenceImage: Bitmap? = null,
    ): Bitmap {
        val enrichedPrompt = if (styleTag.isNotBlank()) {
            "$prompt, style: $styleTag, high quality, detailed studio output"
        } else {
            prompt
        }

        val model = createImageModel(ratio)
        val response = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            if (referenceImage != null) {
                model.generateContent(
                    content {
                        image(referenceImage)
                        text(enrichedPrompt)
                    }
                )
            } else {
                model.generateContent(enrichedPrompt)
            }
        }

        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()

        return imagePart?.image
            ?: throw IllegalStateException("مدل تصویری خروجی برنگرداند. پرامپت را کمی واضح‌تر بنویسید و دوباره تلاش کنید.")
    }

    /**
     * Uses live Gemini chat model to craft rich prompts or song lyrics for Music/Image/Video studios.
     */
    suspend fun craftStudioAssistantText(
        instruction: String,
        onChunk: (String) -> Unit,
    ): String {
        return streamChatReply(
            history = emptyList(),
            userPrompt = instruction,
            image = null,
            onChunk = onChunk,
        )
    }

    fun toUserFacingErrorMessage(error: Throwable, isPersian: Boolean): String {
        val raw = error.message.orEmpty()
        val lower = raw.lowercase()
        Log.e(TAG, "Gemini operation failed: $raw", error)
        return if (isPersian) {
            when {
                error is TimeoutCancellationException || error is RequestTimeoutException ->
                    "زمان انتظار به پایان رسید. لطفاً اتصال اینترنت را بررسی و دوباره تلاش کنید."
                "billing" in lower || "blaze" in lower || "not enabled" in lower || "upgrade" in lower ->
                    "ساخت تصویر واقعی با مدل Gemini Nano Banana نیازمند فعال‌سازی پلن Blaze در پروژه Firebase است. لطفاً تنظیمات صورتحساب Firebase را بررسی کنید."
                "app check" in lower || "403" in lower ->
                    "تأیید امنیتی App Check ناموفق بود یا دسترسی به این مدل فعال نیست. تنظیمات Firebase را بررسی کنید."
                "quota" in lower || "429" in lower || "resource_exhausted" in lower || "rate limit" in lower ->
                    "سهمیه موقت سرویس تکمیل شده است (یا پلن Blaze برای تولید تصویر فعال نیست). کمی بعد دوباره تلاش کنید."
                "unable to resolve host" in lower || "network" in lower || "failed to connect" in lower || "unknownhost" in lower ->
                    "اتصال اینترنت برقرار نیست. لطفاً شبکه را بررسی کنید."
                "unavailable" in lower || "503" in lower || "overloaded" in lower ->
                    "سرویس هوش مصنوعی موقتاً شلوغ است. لحظه‌ای بعد دوباره تلاش کنید."
                !error.localizedMessage.isNullOrBlank() ->
                    "خطای واقعی سرویس: ${error.localizedMessage}"
                else -> "خطا در ارتباط با سرویس Gemini."
            }
        } else {
            when {
                error is TimeoutCancellationException || error is RequestTimeoutException ->
                    "Request timed out. Please check your connection and try again."
                "billing" in lower || "blaze" in lower || "not enabled" in lower || "upgrade" in lower ->
                    "Real image generation with Gemini Nano Banana requires the Firebase Blaze pay-as-you-go plan."
                "app check" in lower || "403" in lower ->
                    "App Check verification failed or this model is not enabled on the Firebase project (HTTP 403)."
                "quota" in lower || "429" in lower || "resource_exhausted" in lower || "rate limit" in lower ->
                    "Rate limit or quota reached (real image generation also requires Blaze billing)."
                "unable to resolve host" in lower || "network" in lower || "failed to connect" in lower || "unknownhost" in lower ->
                    "No internet connection detected. Please check your network."
                "unavailable" in lower || "503" in lower || "overloaded" in lower ->
                    "AI service is temporarily overloaded. Please retry shortly."
                !error.localizedMessage.isNullOrBlank() ->
                    "Provider error: ${error.localizedMessage}"
                else -> "Failed to connect to Gemini."
            }
        }
    }
}
