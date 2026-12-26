package com.example.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object MediaPickerHelper {

    suspend fun savePickedUriLocally(
        context: Context,
        uri: Uri,
        subfolder: String,
        prefix: String
    ): String? = withContext(Dispatchers.IO) {
        var targetFile: File? = null
        try {
            val contentResolver = context.contentResolver
            val extension = when (contentResolver.getType(uri)?.lowercase()) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            val dir = File(context.filesDir, subfolder).apply { mkdirs() }
            val fileName = "${prefix}_${System.currentTimeMillis()}.$extension"
            val outFile = File(dir, fileName)
            targetFile = outFile

            val copied = contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(outFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            if (copied == null || !outFile.exists() || outFile.length() == 0L) {
                outFile.delete()
                return@withContext null
            }

            // Remove previous saved copies for the same prefix to prevent storage leaks
            dir.listFiles()?.forEach { existing ->
                if (existing.isFile &&
                    existing.name.startsWith("${prefix}_") &&
                    existing.name != outFile.name
                ) {
                    existing.delete()
                }
            }

            outFile.absolutePath
        } catch (e: Exception) {
            targetFile?.delete()
            e.printStackTrace()
            null
        }
    }
}
