package com.pointchange.samplevideo.utils.resolver

import com.pointchange.samplevideo.utils.util.baseChannelName
import com.pointchange.samplevideo.utils.util.formatBitrate
import com.pointchange.samplevideo.utils.util.formatFileSize
import com.pointchange.samplevideo.utils.util.formatTimestamp
import com.pointchange.samplevideo.utils.util.orientationName
import com.pointchange.samplevideo.utils.util.toFormatTime
import kotlin.collections.joinToString

data class MediaInfo(
    val mediaType: Int,
    val durationMs: Long,
    val metadata: Map<String, String?>,
    val tracks: List<TrackInfo>,
    val videoTracks: List<VideoTrackInfo>,
    val audioTracks: List<AudioTrackInfo>,
    val subtitleTracks: List<SubtitleTrackInfo>,
    val unknownTracks: List<TrackInfo>,
    val trackCount: Int,
)

fun MediaInfo.toMetadata(): List<InfoItem> {
    val labels = mapOf(
        "title" to "标题",
        "artist" to "艺术家",
        "genre" to "类型",
        "copyright" to "版权",
        "album" to "专辑",
        "trackNumber" to "曲目编号",
        "description" to "描述",
        "rating" to "评分",
        "date" to "日期",
        "setting" to "设置",
        "url" to "媒体链接",
        "language" to "语言",
        "nowPlaying" to "正在播放",
        "publisher" to "发布者",
        "encodedBy" to "编码者",
        "artworkUrl" to "封面链接",
        "trackId" to "轨道 ID",
        "trackTotal" to "总曲目数",
        "director" to "导演",
        "season" to "季",
        "episode" to "集",
        "showName" to "节目名称",
        "actors" to "演员",
        "albumArtist" to "专辑艺术家",
        "discNumber" to "碟片编号"
    )
    return this.metadata.map { (key, value) ->
        InfoItem(
            label = labels[key] ?: key,
            value = value
        )
    }
}

fun MediaInfo.toGeneral(): List<InfoItem> = listOf(
    InfoItem("媒体类型", this.mediaType.toString()),
    InfoItem("媒体时长", this.durationMs.toFormatTime()),
    InfoItem("轨道总数", this.trackCount.toString()),
    InfoItem("视频轨道数量", this.videoTracks.size.toString()),
    InfoItem("音频轨道数量", this.audioTracks.size.toString()),
    InfoItem("字幕轨道数量", this.subtitleTracks.size.toString()),
    InfoItem("未知轨道数量", this.unknownTracks.size.toString())
)

open class TrackInfo(
    val type: Int,
    val codec: String?,
    val originalCodec: String?,
    val id: Int,
    val profile: Int,
    val level: Int,
    val bitrate: Int,
    val language: String?,
    val description: String?
)

fun TrackInfo.unknown(): List<InfoItem> = listOf(
    InfoItem("轨道类型", this.type.toString()),
    InfoItem("轨道 ID", this.id.toString()),
    InfoItem("编码", this.codec),
    InfoItem("原始编码", this.originalCodec),
    InfoItem("Profile", this.profile.toString()),
    InfoItem("Level", this.level.toString()),
    InfoItem("码率", formatBitrate(this.bitrate)),
    InfoItem("语言", this.language),
    InfoItem("描述", this.description)
)

data class VideoTrackInfo(
    val base: TrackInfo,
    val width: Int,
    val height: Int,
    val sarNum: Int,
    val sarDen: Int,
    val frameRateNum: Int,
    val frameRateDen: Int,
    val orientation: Int,
    val projection: Int
) {
    val frameRate: Double?
        get() = if (frameRateDen > 0)
            frameRateNum.toDouble() / frameRateDen
        else null

    val displayAspectRatio: Double?
        get() {
            if (height <= 0 || sarDen <= 0) return null
            return width.toDouble() * sarNum /
                    (height.toDouble() * sarDen)
        }
}

fun VideoTrackInfo.video(): List<InfoItem> {
    val base = this.base
    return listOf(
        InfoItem("轨道类型", "视频"),
        InfoItem("轨道 ID", base.id.toString()),
        InfoItem("视频编码", base.codec),
        InfoItem("原始编码 FourCC", base.originalCodec),
        InfoItem("编码 Profile", base.profile.toString()),
        InfoItem("编码 Level", base.level.toString()),
        InfoItem("视频码率", formatBitrate(base.bitrate)),
        InfoItem("视频宽度", "${this.width} px"),
        InfoItem("视频高度", "${this.height} px"),
        InfoItem("视频分辨率", "${this.width} × ${this.height}"),
        InfoItem("帧率", this.frameRate?.let {
            "%.3f FPS".format(it)
        }),
        InfoItem("帧率分子", this.frameRateNum.toString()),
        InfoItem("帧率分母", this.frameRateDen.toString()),
        InfoItem("像素宽高比 SAR", "${this.sarNum}:${this.sarDen}"),
        InfoItem("显示宽高比 DAR", this.displayAspectRatio?.let {
            "%.3f".format(it)
        }),
        InfoItem("视频方向", orientationName(this.orientation)),
        InfoItem("投影类型", this.projection.toString()),
        InfoItem("轨道语言", base.language),
        InfoItem("轨道描述", base.description)
    )
}


data class AudioTrackInfo(
    val base: TrackInfo,
    val channels: Int,
    val sampleRate: Int
)

fun AudioTrackInfo.audio(): List<InfoItem> {
    val base = this.base

    return listOf(
        InfoItem("轨道类型", "音频"),
        InfoItem("轨道 ID", base.id.toString()),
        InfoItem("音频编码", base.codec),
        InfoItem("原始编码 FourCC", base.originalCodec),
        InfoItem("编码 Profile", base.profile.toString()),
        InfoItem("编码 Level", base.level.toString()),
        InfoItem("音频码率", formatBitrate(base.bitrate)),
        InfoItem("声道数量", baseChannelName(this.channels)),
        InfoItem("采样率", "${this.sampleRate} Hz"),
        InfoItem("轨道语言", base.language),
        InfoItem("轨道描述", base.description)
    )
}

data class SubtitleTrackInfo(
    val base: TrackInfo,
    val encoding: String?
)

fun SubtitleTrackInfo.subtitle(): List<InfoItem> {
    val base = this.base

    return listOf(
        InfoItem("轨道类型", "字幕"),
        InfoItem("轨道 ID", base.id.toString()),
        InfoItem("字幕编码", base.codec),
        InfoItem("原始编码 FourCC", base.originalCodec),
        InfoItem("字幕字符编码", this.encoding),
        InfoItem("轨道语言", base.language),
        InfoItem("轨道描述", base.description)
    )
}

data class FileInfo(
    val path: String,
    val fileSize: Long,
    val lastModifier: Long,
)

fun FileInfo.formatString(): String {
    return defineJoinToString(this.info())
}

// fileSize.formatFileSize() + " ( $fileSize bytes)"
fun FileInfo.info(): List<InfoItem> {
    return listOf(
        InfoItem("路径", path),
        InfoItem("文件大小", "%s ( %d bytes)".format(fileSize.formatFileSize(), fileSize)),
        InfoItem("日期", lastModifier.formatTimestamp()),
    )
}

data class InfoItem(
    val label: String,
    val value: String?
)

data class MediaInfoLists(
    val general: List<InfoItem> = emptyList(),
    val metadata: List<InfoItem> = emptyList(),
    val videos: List<List<InfoItem>> = emptyList(),
    val audios: List<List<InfoItem>> = emptyList(),
    val subtitles: List<List<InfoItem>> = emptyList(),
    val unknown: List<List<InfoItem>> = emptyList(),
)


fun InfoItem.formatInfo(): String {
    return "%s : %s".format(label, value ?: "未知")
}

// it.label + " : " + it.value + "\n"
fun defineJoinToString(string: List<InfoItem>) =
    string.joinToString(separator = "\n") { it.formatInfo() }

fun MediaInfoLists.formatString(): String {
    return """
        ${defineJoinToString(general)}
        ${defineJoinToString(metadata)}
        ${defineJoinToString(videos.flatten())}
        ${defineJoinToString(audios.flatten())}
        ${defineJoinToString(subtitles.flatten())}
        ${defineJoinToString(unknown.flatten())}
    """.trimIndent()


//    return this.general.joinToString(separator = ", ") { it.label + " : " + it.value +"\n"  } +
//            this.metadata.joinToString(separator = ", ") { it.label + " : " + it.value +"\n"  } +
//            this.videos.flatten().joinToString(separator = ", ") { it.label + " : " + it.value +"\n"  } +
//            this.audios.flatten().joinToString(separator = ", ") { it.label + " : " + it.value +"\n"  } +
//            this.subtitles.flatten().joinToString(separator = ", ") { it.label + " : " + it.value +"\n"  } +
//            this.unknown.flatten().joinToString(separator = ", ") { it.label + " : " + it.value +"\n"  }
}

fun MediaInfo.toInfoLists():MediaInfoLists = MediaInfoLists(
    general = this.toGeneral(),
    metadata = this.toMetadata(),
    videos = videoTracks.map { it.video() },
    audios = audioTracks.map { it.audio() },
    subtitles = subtitleTracks.map { it.subtitle() },
    unknown = unknownTracks.map { it.unknown() },
)
