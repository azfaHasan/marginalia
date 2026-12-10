package com.example.marginalia.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import kotlin.math.max
import kotlin.math.roundToInt

object ProfileImageCache {
    private val cache = LruCache<String, ImageBitmap>(40)

    fun get(url: String): ImageBitmap? = cache.get(url)

    suspend fun load(url: String): ImageBitmap? {
        if (url.isBlank()) return null
        cache.get(url)?.let { return it }

        return withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    instanceFollowRedirects = true
                }
                try {
                    if (connection.responseCode !in 200..299) return@runCatching null
                    connection.inputStream.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()?.also { bitmap ->
                            cache.put(url, bitmap)
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
        }
    }
}

suspend fun decodeSampledBitmapFromUri(
    context: Context,
    uri: Uri,
    maxDimensionPx: Int = 512
): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val rawWidth = boundsOptions.outWidth
        val rawHeight = boundsOptions.outHeight
        if (rawWidth <= 0 || rawHeight <= 0) return@runCatching null

        var sampleSize = 1
        while (rawWidth / sampleSize > maxDimensionPx * 2 || rawHeight / sampleSize > maxDimensionPx * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return@runCatching null

        val rotationDegrees = context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        val rotated = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val maxSide = max(rotated.width, rotated.height)
        if (maxSide > maxDimensionPx) {
            val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
            val targetW = (rotated.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (rotated.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(rotated, targetW, targetH, true).also {
                if (it !== rotated) rotated.recycle()
            }
        } else {
            rotated
        }
    }.getOrNull()
}

suspend fun compressAvatarUriToJpeg(
    context: Context,
    uri: Uri,
    maxDimensionPx: Int = 512,
    quality: Int = 82
): ByteArray? = withContext(Dispatchers.IO) {
    val bitmap = decodeSampledBitmapFromUri(context, uri, maxDimensionPx) ?: return@withContext null
    try {
        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            out.toByteArray()
        }
    } finally {
        bitmap.recycle()
    }
}

fun formatRelativeTimeId(
    isoTimestamp: String?,
    nowInstant: Instant = Instant.now()
): String {
    if (isoTimestamp.isNullOrBlank()) return ""
    val parsed = runCatching { Instant.parse(isoTimestamp.trim()) }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(isoTimestamp.trim()).toInstant() }.getOrNull()
        ?: return ""

    val seconds = Duration.between(parsed, nowInstant).seconds.coerceAtLeast(0L)
    val minutes = seconds / 60L
    val hours = minutes / 60L
    val days = hours / 24L

    return when {
        minutes < 1L -> "Baru saja"
        minutes < 60L -> "$minutes menit lalu"
        hours < 24L -> "$hours jam lalu"
        days < 30L -> "$days hari lalu"
        days < 365L -> "${(days / 30L).coerceAtLeast(1L)} bulan lalu"
        else -> "${(days / 365L).coerceAtLeast(1L)} tahun lalu"
    }
}
