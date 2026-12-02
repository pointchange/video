package com.pointchange.samplevideo.utils.util

import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import android.os.storage.StorageVolume
import com.pointchange.samplevideo.database.VideoDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn

object AppData {
    lateinit var filesDirPath: String
        private set

    fun init(context: Context) {
        filesDirPath = context.filesDir.absolutePath
    }

}