package com.pointchange.samplevideo.database.queue

import androidx.compose.runtime.mutableStateListOf
import com.pointchange.samplevideo.database.VideoEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PlayListPlayMode {
    ORDER,
    RANDOM,
    REPEAT
}

object PlayList {
    private val _playListPlayMode = MutableStateFlow(PlayListPlayMode.ORDER)
    val playListPlayMode = _playListPlayMode.asStateFlow()
    val list = mutableStateListOf<VideoEntity>()
    fun add(videoEntity: VideoEntity) {
        list.add(videoEntity)
    }

    fun remove(videoEntity: VideoEntity) {
        list.remove(videoEntity)
    }

    fun removeAt(index: Int) {
        list.removeAt(index)
    }

    fun clearAndAddAll(parsedResult: List<VideoEntity>) {
        list.clear()
        list.addAll(parsedResult)
    }

    fun previous(index: Int): Pair<VideoEntity?, Int> {
        return nextItem(index, list.size - 1)
    }

    fun next(index: Int): Pair<VideoEntity?, Int> {
        return nextItem(index, 0)
    }

    fun setPositionMs(index: Int, positionMs: Long) {
        list[index]=list[index].copy(lastPosition =  positionMs)
    }

    fun nextItem(index: Int, defaultIndex: Int): Pair<VideoEntity?, Int> {
        if (list.isEmpty()) return null to -1
        val item = list.getOrNull(index)
        return if (item == null) {
            list.getOrNull(defaultIndex) to defaultIndex
        } else {
            item to index
        }
    }


    fun switchPlayListPlayMode() {
        var i = _playListPlayMode.value.ordinal
        _playListPlayMode.value = PlayListPlayMode.entries.getOrNull(++i) ?: PlayListPlayMode.ORDER
    }
}