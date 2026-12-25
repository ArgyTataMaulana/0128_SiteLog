package com.argy.sitelog.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale

object LocalFileManager {
    private const val UPLOAD_CACHE_DIR = "sitelog_uploads"
    private const val RAW_CAMERA_PREFIX = "raw_cam_"
    private const val PROCESSED_PREFIX = "wm_upload_"

    private fun getUploadCacheDir(context: Context): File {
        val dir = File(context.cacheDir, UPLOAD_CACHE_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun createCameraCaptureFile(context: Context): Pair<File, Uri> {
        val file = File(
            getUploadCacheDir(context),
            "${RAW_CAMERA_PREFIX}${System.currentTimeMillis()}.jpg"
        )
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    fun createWatermarkedOutputFile(context: Context): File {
        return File(
            getUploadCacheDir(context),
            "${PROCESSED_PREFIX}${System.currentTimeMillis()}.jpg"
        )
    }

    fun deleteFileSafely(file: File?) {
        try {
            if (file != null && file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
            // Abaikan error penghapusan cache sementara
        }
    }

    fun cleanupRawCameraFiles(context: Context) {
        try {
            val dir = getUploadCacheDir(context)
            dir.listFiles()?.forEach { f ->
                if (f.isFile && f.name.startsWith(RAW_CAMERA_PREFIX)) {
                    f.delete()
                }
            }
        } catch (_: Exception) {
            // Abaikan error pembersihan cache sementara
        }
    }

    fun clearAllUploadCache(context: Context) {
        try {
            val dir = getUploadCacheDir(context)
            dir.listFiles()?.forEach { f ->
                if (f.isFile) {
                    f.delete()
                }
            }
        } catch (_: Exception) {
            // Abaikan error pembersihan cache
        }
    }

    fun formatFileSizeKb(bytes: Long): String {
        val kb = bytes / 1024.0
        return if (kb >= 1024.0) {
            String.format(Locale.US, "%.2f MB", kb / 1024.0)
        } else {
            String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
    }
}
