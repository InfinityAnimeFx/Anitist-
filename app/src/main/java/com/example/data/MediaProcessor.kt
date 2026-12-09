package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object MediaProcessor {

    private const val MAX_IMAGE_DIMENSION = 960
    private const val MAX_AVATAR_DIMENSION = 360
    private const val MAX_DATA_URI_CHARS = 320_000

    suspend fun encodeImageUriToDataUri(
        context: Context,
        uri: Uri,
        isAvatar: Boolean = false
    ): String? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
            val rawW = boundsOpts.outWidth
            val rawH = boundsOpts.outHeight
            if (rawW <= 0 || rawH <= 0) return@withContext null

            val targetMax = if (isAvatar) MAX_AVATAR_DIMENSION else MAX_IMAGE_DIMENSION
            var sampleSize = 1
            while ((rawW / sampleSize) > targetMax * 2 || (rawH / sampleSize) > targetMax * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null

            val bitmap = scaleBitmapIfNeeded(decoded, targetMax)
            if (bitmap !== decoded) decoded.recycle()

            compressToDataUri(bitmap).also { bitmap.recycle() }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun extractVideoThumbnailDataUri(
        context: Context,
        videoUri: Uri
    ): String? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, videoUri)
            val frame = retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
                ?: return@withContext null
            val scaled = scaleBitmapIfNeeded(frame, 640)
            if (scaled !== frame) frame.recycle()
            compressToDataUri(scaled).also { scaled.recycle() }
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun decodeDataUriToBitmap(dataUri: String): Bitmap? {
        if (!dataUri.startsWith("data:image")) return null
        val commaIndex = dataUri.indexOf(',')
        if (commaIndex == -1) return null
        return try {
            val base64 = dataUri.substring(commaIndex + 1)
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleBitmapIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val largest = max(src.width, src.height)
        if (largest <= maxDim) return src
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (src.width * ratio).roundToInt().coerceAtLeast(1)
        val newH = (src.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }

    private fun compressToDataUri(bitmap: Bitmap): String? {
        var quality = 80
        while (quality >= 35) {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            val dataUri = "data:image/jpeg;base64,$b64"
            if (dataUri.length <= MAX_DATA_URI_CHARS) {
                return dataUri
            }
            quality -= 12
        }
        return null
    }
}
