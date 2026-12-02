package com.pointchange.samplevideo.utils

val VIDEO_EXTENSIONS: Set<String> = setOf(
    // 常见视频
    "mp4", "m4v", "mkv", "avi", "mov",
    "wmv", "flv", "f4v", "webm", "mpeg",
    "mpg", "mpe", "m2v", "m2ts", "mts",
    "ts", "m2t", "vob", "ogv", "ogg",

    // MPEG / DVD / 蓝光
    "mpv", "mp2v", "mp4v", "m1v", "m2p",
    "ifo", "evo", "bdmv", "mpl", "mpls",

    // 高清及专业视频
    "hevc", "h264", "h265", "264", "265",
    "avc", "av1", "mxf", "yuv", "dv",
    "dvx", "qt", "tod", "mod", "rec",

    // 3GP / 移动设备
    "3gp", "3g2", "amv", "asf", "rm",
    "rmvb", "nsv", "roq", "nuv", "nut",

    // 其他容器及流媒体
    "ogm", "ogv", "wtv", "dvr-ms", "wtv",
    "ismv", "isma", "f4p", "f4v", "mkv",
    "m2ts", "mts", "ts", "trp", "tp",

    // 动态图像及特殊格式
//    "gif", "apng"
)

data class DataContainer(
    val text: Int,
    val icon: Int,
    val handle: () -> Unit
)

val supportedSubtitleFormats = setOf(
    "srt",   // SubRip Text
    "ass",   // Advanced SubStation Alpha
    "ssa",   // SubStation Alpha
    "sub",   // MicroDVD / VobSub (IDX+SUB)
    "idx",   // VobSub Index
    "vtt",   // WebVTT
    "smi",   // SAMI
    "mpl",   // MPL2
    "txt",   // Plain Text
    "aqt",   // AQTitle
    "jss",   // JACOsub
    "psb",   // PowerSub
    "rt"     // RealText
)
