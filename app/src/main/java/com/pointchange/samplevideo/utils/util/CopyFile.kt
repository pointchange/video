package com.pointchange.samplevideo.utils.util

import android.content.Context
import androidx.annotation.RawRes
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.file.Paths
import kotlin.io.path.deleteIfExists

object CopyFile {
    fun write(context: Context, @RawRes resourceId: Int, fileName: String): String? {
        val cacheDir = context.cacheDir
        val outputFile = File(cacheDir, fileName)
        if (outputFile.exists() && outputFile.length() > 0) {
            return outputFile.absolutePath
        }
        val inputStream: InputStream = context.resources.openRawResource(resourceId)
        try {
            FileOutputStream(outputFile).use { outputStream ->
                val buffer = ByteArray(1024)
                var length: Int
                while (inputStream.read(buffer).also { length = it } > 0) {
                    outputStream.write(buffer, 0, length)
                }
            }
            return outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            inputStream.close()
        }
    }

    fun clear(path: String) {
        Paths.get(path).deleteIfExists()
    }
}