package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

class MediaStorageHelper(private val context: Context) {
    private val mediaRoot: File
        get() = File(context.filesDir, "studio_creations").also { if (!it.exists()) it.mkdirs() }

    suspend fun saveGeneratedBitmap(bitmap: Bitmap): File = withContext(Dispatchers.IO) {
        val dir = File(mediaRoot, "images").also { if (!it.exists()) it.mkdirs() }
        val file = File(dir, "studio_img_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file
    }

    fun createTargetAudioFile(): File {
        val dir = File(mediaRoot, "music").also { if (!it.exists()) it.mkdirs() }
        return File(dir, "studio_music_${UUID.randomUUID()}.mp3")
    }

    fun createTargetVideoFile(): File {
        val dir = File(mediaRoot, "videos").also { if (!it.exists()) it.mkdirs() }
        return File(dir, "studio_video_${UUID.randomUUID()}.mp4")
    }

    suspend fun deleteFile(path: String) = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }

    suspend fun clearAllMedia() = withContext(Dispatchers.IO) {
        runCatching {
            if (mediaRoot.exists()) {
                mediaRoot.deleteRecursively()
            }
        }
    }

    /**
     * Exports a real saved image, audio, or video file to the device's public MediaStore
     * (Pictures/, Music/, or Movies/) under "AI Studio AR Master" with zero broad storage permissions on Android 10+.
     */
    suspend fun exportToDeviceGallery(creation: CreationEntity): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val source = File(creation.filePath)
            if (!source.exists()) {
                throw IllegalStateException("File does not exist on device.")
            }

            val ext = when (creation.type) {
                CreationType.MUSIC -> "mp3"
                CreationType.VIDEO -> "mp4"
                else -> "png"
            }
            val displayName = "AIStudio_${System.currentTimeMillis()}.$ext"

            val (collection, relativeDir) = when (creation.type) {
                CreationType.MUSIC -> Pair(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    "${Environment.DIRECTORY_MUSIC}/AI Studio AR Master"
                )
                CreationType.VIDEO -> Pair(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    "${Environment.DIRECTORY_MOVIES}/AI Studio AR Master"
                )
                else -> Pair(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    "${Environment.DIRECTORY_PICTURES}/AI Studio AR Master"
                )
            }

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, creation.mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val resolver = context.contentResolver
            val itemUri = resolver.insert(collection, values)
                ?: throw IllegalStateException("Could not create MediaStore entry.")

            try {
                resolver.openOutputStream(itemUri)?.use { out ->
                    FileInputStream(source).use { input ->
                        input.copyTo(out)
                    }
                } ?: throw IllegalStateException("Could not open output stream.")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                }
            } catch (e: Exception) {
                resolver.delete(itemUri, null, null)
                throw e
            }

            displayName
        }
    }
}
