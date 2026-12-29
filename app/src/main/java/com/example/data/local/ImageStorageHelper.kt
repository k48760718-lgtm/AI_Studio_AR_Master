package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

private const val TAG = "ImageStorageHelper"
private const val IMAGES_DIR = "chat_images"
private const val MAX_IMAGE_DIMENSION = 1280
private const val JPEG_QUALITY = 85

class ImageStorageHelper(private val context: Context) {
    private val imagesDir: File
        get() = File(context.filesDir, IMAGES_DIR).also { if (!it.exists()) it.mkdirs() }

    /**
     * Copies and downscales a picked gallery URI into app-private storage so it stays safely
     * under Gemini's 20MB inline limit and persists inside local conversation history.
     */
    suspend fun savePickedImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val rawBitmap = decodeScaledBitmapFromUri(uri, MAX_IMAGE_DIMENSION)
            ?: throw IllegalStateException("خطا در خواندن تصویر انتخاب‌شده.")

        val rotatedBitmap = applyExifRotationFromUri(uri, rawBitmap)
        val outFile = File(imagesDir, "img_${UUID.randomUUID()}.jpg")
        FileOutputStream(outFile).use { stream ->
            rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
        }
        if (rotatedBitmap !== rawBitmap) {
            rawBitmap.recycle()
        }
        rotatedBitmap.recycle()
        outFile.absolutePath
    }

    suspend fun loadBitmapForAi(path: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (!file.exists()) return@withContext null
            decodeScaledBitmapFromFile(file, MAX_IMAGE_DIMENSION)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load bitmap for AI from $path", e)
            null
        }
    }

    suspend fun deleteImageFiles(paths: List<String>) = withContext(Dispatchers.IO) {
        paths.forEach { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) file.delete()
            }
        }
    }

    suspend fun clearAllImages() = withContext(Dispatchers.IO) {
        runCatching {
            if (imagesDir.exists()) {
                imagesDir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    private fun decodeScaledBitmapFromUri(uri: Uri, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        return scaleDownIfNeeded(decoded, maxDim)
    }

    private fun decodeScaledBitmapFromFile(file: File, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null
        return scaleDownIfNeeded(decoded, maxDim)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        val longest = maxOf(width, height)
        while ((longest / inSampleSize) > maxDim * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun applyExifRotationFromUri(uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
