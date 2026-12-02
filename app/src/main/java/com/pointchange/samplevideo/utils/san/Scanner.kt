package com.pointchange.samplevideo.utils.san

import android.os.Environment
import android.util.Log
import com.pointchange.samplevideo.datastore.DataStoreProvider
import com.pointchange.samplevideo.utils.resolver.MediaResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.io.path.absolutePathString

object Scanner {
    private val _scanState = MutableStateFlow(ScanState())
    val scanState = _scanState.asStateFlow()
    private val _scanProgress = MutableStateFlow(ScanProgress())
    val scanProgress = _scanProgress.asStateFlow()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var scanJob: Job? = null
    fun startScan() {
        scanJob?.cancel()
        scanJob = scope.launch {
            val result = scanAllFile(isObserver = true)
//            val newList = mutableListOf<String>()
            _scanState.update { it.copy(state = ScanningState.PARSE) }

            val newList = MediaResolver().parseVideo(result)
            _scanState.update { it.copy(state = ScanningState.FINISH) }
            if (_scanProgress.value.isOpen) {
                _scanProgress.update {
                    it.copy(parsedResult = newList, count = newList.size)
                }
            }
        }
    }

    fun cancelScan() {
        scanJob?.cancel()
        scanJob = null
    }

    fun clear() {
        val config = _scanState.value
        _scanState.value =
            config.copy(result = emptyList(), error = null, state = ScanningState.PREPARE)
        _scanProgress.value = ScanProgress()
    }

    fun isExcludeFolder(fold: File, excludeFolders: Set<String>): Boolean {
        if (excludeFolders.isEmpty()) return false
        val path = fold.absolutePath
        return excludeFolders.any {
            val normalized = it.trimEnd(File.separatorChar)
            path == normalized || path.startsWith(normalized + File.separator)
        }
    }

    fun isFormatFile(extension: String, extensions: Set<String>): Boolean {
        if (extensions.isEmpty()) return true
        return extension.lowercase() in extensions
    }

    suspend fun scanAllFile(
        root: List<File> = getScanRoot(),
        isObserver: Boolean = false
    ): List<String> {
        _scanState.update { it.copy(state = ScanningState.SCANNING) }

        _scanProgress.update {
            it.copy(isOpen = isObserver,)
        }
        return withContext(Dispatchers.IO) {
            val result = ArrayList<String>()
            try {
                val stack = ArrayDeque<File>()
                val excludeFolderList = _scanState.value.excludeFolderList
                val extensions = _scanState.value.extensions

                root.forEach {
                    ensureActive()
                    if (it.isDirectory && !isExcludeFolder(it, excludeFolderList)) {
                        stack.addLast(it)
                    }
                }

                while (stack.isNotEmpty()) {
                    ensureActive()
                    val direction = stack.removeLast()
                    if (isExcludeFolder(direction, excludeFolderList)) continue
                    val files = direction.listFiles() ?: continue
                    for (file in files) {
                        ensureActive()
                        if (file.isDirectory) {
                            stack.addLast(file)
                            continue
                        }
                        if (!file.isFile) {
                            continue
                        }
                        if (!isFormatFile(
                                extension = file.extension,
                                extensions = extensions
                            )
                        ) continue
                        result += file.absolutePath
                        if (_scanProgress.value.isOpen) {
                            _scanProgress.update {
                                it.copy(
                                    count = result.size,
                                    progressText = file.name
                                )
                            }
                        }
                    }
                }
                _scanState.update { it.copy(result = result, state = ScanningState.END) }

                result
            } catch (e: Exception) {
                _scanState.update {
                    it.copy(
                        result = result,
                        state = ScanningState.ERROR,
                        error = e.message
                    )
                }
                result
            }
        }
    }


    private fun getScanRoot(): List<File> {
        return listOf(Environment.getExternalStorageDirectory())
    }

    fun setScanExtensions(extensions: Set<String>) {
        _scanState.update { it.copy(extensions = extensions) }
    }

    fun setScanExcludeFolderList(excludeFolderList: Set<String>) {
        _scanState.update { it.copy(excludeFolderList = excludeFolderList) }
    }

    fun save(format: List<String>) {
        scope.launch {
            DataStoreProvider.INSTANCE.setVideoFormats(format.toSet())
        }
    }
//    fun release() {
//        scope.cancel()
//    }
}