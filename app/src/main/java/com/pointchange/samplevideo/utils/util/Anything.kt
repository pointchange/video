package com.pointchange.samplevideo.utils.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.pointchange.samplevideo.ui.components.FileType
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.stream.Collectors
import kotlin.collections.take
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.use

//fun filePathsToUris(context: Context, filePaths: List<String>): ArrayList<Uri> {
//    return ArrayList(filePaths.map { path ->
//        FileProvider.getUriForFile(
//            context,
//            "${context.packageName}.fileprovider",
//            File(path)
//        )
//    })
//}

fun defineGetUriForFile(context: Context, path: String): Uri {
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        File(path)
    )
}

fun shareMultipleFiles(context: Context, filePaths: List<String>) {
    val fileUris: ArrayList<Uri> = ArrayList(filePaths.map { path ->
        defineGetUriForFile(context, path)
    })
    val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "video/*"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, fileUris)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "分享文件"))
}

fun shareOneFile(context: Context, path: String) {
    val fileUri = defineGetUriForFile(context, path)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "video/*"
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "分享文件"))
}

fun Long.toFormatTime(): String {
    if (this < 0) return "未知"
    val s = this / 1000
    val second = s % 60
    val min = (s / 60)%60
    val hour = s / 3600
    return if (hour > 0) {
        "%02d:%02d:%02d".format( hour, min, second)
//        String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, min, second)
    } else {
        "%02d:%02d".format( min, second)
//        String.format(Locale.getDefault(), "%02d:%02d", min, second)
    }
}

fun <T> List<T>.limitMAX(maxSize: Int): List<T> {
    if (this.size > maxSize) {
        return this.take(maxSize)
    }
    return this
}

fun <T> MutableList<T>.swap(from: Int, to: Int): List<T> {
    if (from == to) return this
    val temp = this[to]
    this[to] = this[from]
    this[from] = temp
    return this
}

fun profileName(profile: Int): String {
    return when (profile) {
        0 -> "Profile 0"
        1 -> "Profile 1"
        2 -> "Profile 2"
        3 -> "Profile 3"
        -1 -> "Unknown"
        else -> "Profile $profile"
    }
}

fun formatBitrate(bitrate: Int): String {
    if (bitrate <= 0) return "Unknown"

    return if (bitrate >= 1_000_000) {
        "%.2f Mbps".format(bitrate / 1_000_000.0)
    } else {
        "%.0f Kbps".format(bitrate / 1000.0)
    }
}
fun orientationName(value: Int): String {
    return when (value) {
        0 -> "正常"
        1 -> "旋转 90°"
        2 -> "旋转 180°"
        3 -> "旋转 270°"
        else -> "未知 ($value)"
    }
}

fun baseChannelName(channels: Int): String {
    return when (channels) {
        1 -> "单声道 (Mono)"
        2 -> "立体声 (Stereo)"
        6 -> "5.1 声道"
        8 -> "7.1 声道"
        else -> "$channels 声道"
    }
}

fun Long.formatFileSize(): String {
    if (this < 1024) {
        return " $this B"
    }

    val kb = this / 1024.0

    if (kb < 1024) {
        return " %.2f KB".format(kb)
    }

    val mb = kb / 1024.0

    if (mb < 1024) {
        return " %.2f MB".format(mb)
    }

    val gb = mb / 1024.0

    return " %.2f GB".format(gb)
}

fun Long.formatTimestamp(): String {
    // 1. 将毫秒时间戳转为 Instant
    val instant = Instant.ofEpochMilli(this)

    // 2. 转换为指定时区的 ZonedDateTime (这里使用系统默认时区，也可指定 ZoneId.of("Asia/Shanghai"))
    val zonedDateTime = instant.atZone(ZoneId.systemDefault())

    // 3. 定义格式并格式化
    // yyyy-MM-dd HH:mm:ss 是常见格式，若需毫秒可加 .SSS
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    return zonedDateTime.format(formatter)
}

fun getSubFolders(path: String,filterExtension:Set<String> = emptySet()): List<FileType> {
    return try {
        Files.list(Paths.get(path)).use { stream ->
            stream.filter {
                if (it.isDirectory()) {
                    true
                } else {
                    it.extension.lowercase() in filterExtension
                }
            }.map {
                FileType(
                    isFolder = Files.isDirectory(it),
                    name = it.fileName.toString()
                )
            }.collect(Collectors.toList())
        }
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}