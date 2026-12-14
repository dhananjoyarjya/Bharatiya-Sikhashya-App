package com.example.platform

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File

data class PickedMediaPayload(
    val displayName: String,
    val mimeType: String,
    val bytes: ByteArray,
    val sourceUri: Uri,
) {
    val sizeKb: Long get() = (bytes.size / 1024L).coerceAtLeast(1L)
}

object MediaFileHelper {
    private const val MAX_UPLOAD_BYTES = 10 * 1024 * 1024 // 10 MB safety limit
    private val ALLOWED_MIMES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp",
        "application/pdf",
    )

    fun createCameraCaptureUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
    }

    fun readValidatedMedia(context: Context, uri: Uri): Result<PickedMediaPayload> {
        return runCatching {
            val resolver = context.contentResolver
            val detectedMime = resolver.getType(uri)?.lowercase() ?: "image/jpeg"
            if (detectedMime !in ALLOWED_MIMES) {
                error("Unsupported file type ($detectedMime). Allowed: JPG, PNG, WebP, or PDF.")
            }

            var displayName = "upload_${System.currentTimeMillis()}"
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) displayName = sanitizeFileName(name)
                    }
                }
            }

            val bytes = resolver.openInputStream(uri)?.use { input ->
                val data = input.readBytes()
                if (data.isEmpty()) error("Selected file is empty.")
                if (data.size > MAX_UPLOAD_BYTES) {
                    error("File exceeds 10 MB limit.")
                }
                data
            } ?: error("Unable to read selected file.")

            PickedMediaPayload(
                displayName = displayName,
                mimeType = detectedMime,
                bytes = bytes,
                sourceUri = uri,
            )
        }
    }

    fun sanitizeFileName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return cleaned.take(80).ifBlank { "attachment_${System.currentTimeMillis()}" }
    }
}
