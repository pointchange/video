package com.pointchange.samplevideo.utils.resolver

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

class CoverResolver {
    private val MAX_SIZE = 1000
    private val JPEG_QUALITY = 90

    suspend fun save(bitmap: Bitmap, sourceParentPath: String,sourcePath:String):String? = withContext(Dispatchers.IO) {
        val target = File(sourceParentPath, "${sha256(sourcePath)}.jpg")
        val temp = File(sourceParentPath, "${target.name}.jpg")

        val bitmap = scaleToMaxSize(bitmap)
        try {
            temp.outputStream().use { output ->
                val success = bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    JPEG_QUALITY,
                    output,
                )

                if (!success) {
                    return@withContext null
                }

                output.flush()
            }

            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }

            target.absolutePath
        } finally {
            bitmap.recycle()
        }

    }

    fun scaleToMaxSize(bitmap: Bitmap, maxSize: Int = MAX_SIZE): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxSize && height <= maxSize) {
            return bitmap
        }

        val scale = maxSize.toFloat() / maxOf(width, height)
        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()
        val scaled = bitmap.scale(newWidth, newHeight)
        if (scaled !== bitmap) {
            bitmap.recycle()
        }

        return scaled
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}