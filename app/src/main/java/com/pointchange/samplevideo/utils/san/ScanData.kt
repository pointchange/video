package com.pointchange.samplevideo.utils.san

import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.utils.VIDEO_EXTENSIONS

enum class ScanningState {
    PREPARE,
    SCANNING,
    END,
    PARSE,
    FINISH,
    ERROR,
}

data class ScanState(
    val excludeFolderList: Set<String> = emptySet(),
    val extensions: Set<String> = VIDEO_EXTENSIONS,
    val result: List<String> = emptyList(),
    val state: ScanningState = ScanningState.PREPARE,
    val error: String? = null
)

data class ScanProgress(
    val isOpen: Boolean = false,
    val progressText: String = "",
    val count: Int = 0,
    val parsedResult: List<VideoEntity> = emptyList()
)