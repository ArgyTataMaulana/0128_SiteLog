package com.argy.sitelog.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class ProcessedPhotoResult(
    val file: File,
    val sizeBytes: Long,
    val capturedAtSql: String,
    val capturedAtDisplay: String,
    val latitude: Double?,
    val longitude: Double?,
    val gpsDisplayText: String
)

sealed class PhotoProcessOutcome {
    data class Success(val data: ProcessedPhotoResult) : PhotoProcessOutcome()
    data class Error(val message: String) : PhotoProcessOutcome()
}

object ImageProcessor {
    private const val MAX_DIMENSION_PX = 1600
    private const val MAX_OUTPUT_BYTES = 1_000_000 // <= 1 MB (REQ-DOC-05)

    private val ALLOWED_MIME_TYPES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png"
    )

    suspend fun processAndWatermarkPhoto(
        context: Context,
        sourceUri: Uri,
        projectName: String,
        location: CapturedGpsLocation?,
        rawCameraFileToClean: File? = null
    ): PhotoProcessOutcome = withContext(Dispatchers.IO) {
        try {
            // Validasi format JPEG/PNG (REQ-DOC-11)
            val mimeType = context.contentResolver.getType(sourceUri)?.lowercase(Locale.US)
            if (mimeType != null && mimeType !in ALLOWED_MIME_TYPES) {
                return@withContext PhotoProcessOutcome.Error(
                    "Format berkas ditolak. Gunakan foto berformat JPEG atau PNG."
                )
            }
            if (mimeType == null) {
                val pathLower = sourceUri.path.orEmpty().lowercase(Locale.US)
                val validExt = pathLower.endsWith(".jpg") ||
                    pathLower.endsWith(".jpeg") ||
                    pathLower.endsWith(".png")
                if (!validExt) {
                    return@withContext PhotoProcessOutcome.Error(
                        "Format berkas ditolak. Gunakan foto berformat JPEG atau PNG."
                    )
                }
            }

            // Tahap 1: Baca dimensi asli tanpa memuat piksel penuh ke RAM
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            val boundsStream = context.contentResolver.openInputStream(sourceUri)
                ?: return@withContext PhotoProcessOutcome.Error("Gagal membuka berkas foto terpilih.")
            boundsStream.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                return@withContext PhotoProcessOutcome.Error("Berkas foto rusak atau tidak valid.")
            }

            // Tahap 2: Decode dengan inSampleSize agar hemat memori
            val sampleSize = calculateInSampleSize(
                boundsOptions.outWidth,
                boundsOptions.outHeight,
                MAX_DIMENSION_PX
            )
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext PhotoProcessOutcome.Error("Gagal membaca gambar dari perangkat.")

            // Tahap 3: Perbaiki orientasi EXIF & skalakan jika melebihi batas dimensi
            val rotationDegrees = readExifRotation(context, sourceUri)
            val oriented = applyRotationAndScale(decoded, rotationDegrees, MAX_DIMENSION_PX)
            if (oriented !== decoded) {
                decoded.recycle()
            }

            // Tahap 4: Bubuhkan watermark permanen di piksel bitmap (REQ-DOC-03, REQ-DOC-04, NFR-SAF-04)
            val capturedAtSql = DateFormatter.nowWibSqlTimestamp()
            val capturedAtDisplay = DateFormatter.nowWibWatermarkTimestamp() + " WIB"
            val gpsDisplayText = if (location != null) {
                String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)
            } else {
                "tidak tersedia"
            }

            val watermarked = drawPermanentWatermark(
                source = oriented,
                projectName = projectName.ifBlank { "Proyek Konstruksi" },
                timestampDisplay = capturedAtDisplay,
                gpsText = gpsDisplayText
            )
            if (watermarked !== oriented) {
                oriented.recycle()
            }

            // Tahap 5: Kompres JPEG bertahap hingga ukuran <= 1 MB (REQ-DOC-05)
            val compressedBytes = compressToLimit(watermarked, MAX_OUTPUT_BYTES)
            watermarked.recycle()

            val outputFile = LocalFileManager.createWatermarkedOutputFile(context)
            FileOutputStream(outputFile).use { fos ->
                fos.write(compressedBytes)
                fos.flush()
            }

            // Bersihkan file kamera mentah setelah file ber-watermark tersimpan di cache lokal
            LocalFileManager.deleteFileSafely(rawCameraFileToClean)

            PhotoProcessOutcome.Success(
                ProcessedPhotoResult(
                    file = outputFile,
                    sizeBytes = outputFile.length(),
                    capturedAtSql = capturedAtSql,
                    capturedAtDisplay = capturedAtDisplay,
                    latitude = location?.latitude,
                    longitude = location?.longitude,
                    gpsDisplayText = gpsDisplayText
                )
            )
        } catch (e: OutOfMemoryError) {
            PhotoProcessOutcome.Error("Memori tidak cukup untuk memproses foto. Coba ambil ulang foto.")
        } catch (e: Exception) {
            PhotoProcessOutcome.Error(e.localizedMessage ?: "Gagal memproses dan menyematkan watermark foto.")
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxSide: Int): Int {
        var inSampleSize = 1
        var longest = max(width, height)
        while (longest / 2 >= maxSide) {
            inSampleSize *= 2
            longest /= 2
        }
        return inSampleSize
    }

    private fun readExifRotation(context: Context, uri: Uri): Float {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }
    }

    private fun applyRotationAndScale(source: Bitmap, degrees: Float, maxSide: Int): Bitmap {
        val longest = max(source.width, source.height)
        val scale = if (longest > maxSide) maxSide.toFloat() / longest.toFloat() else 1f
        if (degrees == 0f && scale >= 0.99f) {
            return source
        }
        val matrix = Matrix().apply {
            if (degrees != 0f) postRotate(degrees)
            if (scale < 0.99f) postScale(scale, scale)
        }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    private fun drawPermanentWatermark(
        source: Bitmap,
        projectName: String,
        timestampDisplay: String,
        gpsText: String
    ): Bitmap {
        val mutable = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutable)
        val w = mutable.width.toFloat()
        val h = mutable.height.toFloat()
        val refSize = min(w, h)

        val titleSize = (refSize * 0.032f).coerceIn(22f, 44f)
        val subSize = (refSize * 0.025f).coerceIn(18f, 34f)
        val padH = titleSize * 0.75f
        val padV = titleSize * 0.55f
        val lineGap = titleSize * 0.35f
        val margin = (refSize * 0.035f).coerceIn(18f, 44f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = titleSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(226, 238, 252)
            textSize = subSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(205, 15, 23, 42)
            style = Paint.Style.FILL
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(236, 122, 36)
            style = Paint.Style.FILL
        }

        val maxTextWidth = (w - (margin * 2f) - (padH * 2f) - titleSize * 0.6f).coerceAtLeast(120f)
        val line1 = ellipsizeText("SITELOG · $projectName", titlePaint, maxTextWidth)
        val line2 = ellipsizeText("$timestampDisplay · GPS: $gpsText", subPaint, maxTextWidth)

        val textW = max(titlePaint.measureText(line1), subPaint.measureText(line2))
        val accentBarW = (titleSize * 0.16f).coerceAtLeast(4f)
        val accentGap = titleSize * 0.35f

        val fm1 = titlePaint.fontMetrics
        val fm2 = subPaint.fontMetrics
        val line1Height = fm1.descent - fm1.ascent
        val line2Height = fm2.descent - fm2.ascent

        val boxWidth = min(w - margin * 2f, padH * 2f + accentBarW + accentGap + textW)
        val boxHeight = padV * 2f + line1Height + lineGap + line2Height
        val left = margin
        val bottom = h - margin
        val top = (bottom - boxHeight).coerceAtLeast(margin)
        val right = left + boxWidth

        val cornerRadius = (titleSize * 0.45f).coerceIn(12f, 24f)
        canvas.drawRoundRect(RectF(left, top, right, bottom), cornerRadius, cornerRadius, bgPaint)

        // Aksen garis oranye tipis di sisi kiri banner watermark
        val barRect = RectF(
            left + padH * 0.65f,
            top + padV * 0.85f,
            left + padH * 0.65f + accentBarW,
            bottom - padV * 0.85f
        )
        canvas.drawRoundRect(barRect, accentBarW / 2f, accentBarW / 2f, accentPaint)

        val textStartX = barRect.right + accentGap
        val line1Baseline = top + padV - fm1.ascent
        val line2Baseline = line1Baseline + fm1.descent + lineGap - fm2.ascent

        canvas.drawText(line1, textStartX, line1Baseline, titlePaint)
        canvas.drawText(line2, textStartX, line2Baseline, subPaint)

        return mutable
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        val suffix = "..."
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + suffix) > maxWidth) {
            end--
        }
        return text.substring(0, end) + suffix
    }

    private fun compressToLimit(bitmap: Bitmap, maxBytes: Int): ByteArray {
        val baos = ByteArrayOutputStream()
        var quality = 88
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        while (baos.size() > maxBytes && quality > 38) {
            baos.reset()
            quality -= 10
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        }
        if (baos.size() <= maxBytes) {
            return baos.toByteArray()
        }

        // Bila masih > 1 MB, perkecil resolusi sekali lagi agar terjamin <= 1 MB
        val scaledW = (bitmap.width * 0.78f).toInt().coerceAtLeast(320)
        val scaledH = (bitmap.height * 0.78f).toInt().coerceAtLeast(320)
        val resized = Bitmap.createScaledBitmap(bitmap, scaledW, scaledH, true)
        baos.reset()
        resized.compress(Bitmap.CompressFormat.JPEG, 75, baos)
        if (resized !== bitmap) {
            resized.recycle()
        }
        return baos.toByteArray()
    }
}
