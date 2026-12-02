package com.pointchange.samplevideo.database.queue

import android.util.Log
import com.pointchange.samplevideo.utils.util.limitMAX
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object PlaylistItemRepository {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    lateinit var playlistItemDao: PlaylistItemDao

    val MAX = 1000

    fun init(dao: PlaylistItemDao) {
        playlistItemDao = dao
        scope.launch {

        }
    }

    fun add(playlistId: Long, videoIds: List<Long>) {
        scope.launch {
            if (videoIds.isNotEmpty()) {
                val maxPosition = playlistItemDao.getPlaylistPosition(playlistId)
                val currentPosition = if (maxPosition == 0) 0 else maxPosition + 1
                val res = videoIds.mapIndexed { index, id ->
                    PlaylistItemEntity(
                        playlistId = playlistId,
                        mediaId = id,
                        position = currentPosition + index,
                    )
                }
                playlistItemDao.insertAllPlaylistItem(res.limitMAX(MAX))
            }
        }
    }

    fun delete(playlistId: Long) {
        scope.launch {
            playlistItemDao.deletePlaylistItemByPlaylistId(playlistId)
        }
    }

    fun switchPosition(newPosition: Pair<Long, Int>, oldPosition: Pair<Long, Int>) {
        scope.launch {
            playlistItemDao.updatePlaylistPosition(newPosition.first, newPosition.second)
            playlistItemDao.updatePlaylistPosition(oldPosition.first, oldPosition.second)
        }
    }

    fun addPlayList(fromPlaylistId: Long, toPlayListId: Long) {
        scope.launch {
            val target = playlistItemDao.getPlaylistItemById(playlistId = toPlayListId)
            val resource = playlistItemDao.getPlaylistItemById(fromPlaylistId)
            if (resource.isEmpty()) return@launch
            if (target.isEmpty()) {
                playlistItemDao.insertAllPlaylistItem(resource.mapIndexed { index, item ->
                    item.copy(
                        id = 0,
                        position = index,
                        playlistId = toPlayListId
                    )
                })
            } else {
                val oldList = target.map { it.id }
                val newList = target + resource
                val result = mutableListOf<PlaylistItemEntity>()
                val tempMap = mutableMapOf<Long, Int>()
                for (item in newList) {
                    if (tempMap.put(item.mediaId, item.position) == null) {
                        result.add(item)
                    }
                }
                val resultDistinct = result.mapIndexed { index, item ->
                    val id = if (oldList.contains(item.id)) item.id else 0L
                    item.copy(
                        id = id,
                        position = index,
                        playlistId = toPlayListId
                    )
                }
                playlistItemDao.upsert(resultDistinct.limitMAX(MAX))
//                playlistItemDao.deletePlaylistItemByPlaylistId(toPlayListId)
//                playlistItemDao.insertAllPlaylistItem(resultDistinct.limitMAX(MAX))
            }
        }
    }

    fun edit(list: List<PlaylistMediaRow>, playlistId: Long) {
        //list 缺少 addedAt 字段
        scope.launch {
            val source = playlistItemDao.getPlaylistItemById(playlistId)
            val sourceMap = source.associate { it.id to it.addedAt }
            val map1 = source.map { it.mediaId }
            val map2 = list.map { it.mediaId }
            if (map1 == map2) return@launch
            val handled = list.mapIndexed { index, item ->
                val addAt = sourceMap[item.itemId] ?:  System.currentTimeMillis()
                PlaylistItemEntity(
                    id = item.itemId,
                    playlistId = playlistId,
                    mediaId = item.mediaId,
                    position = index,
                    addedAt = addAt
                )
            }.toSet()
            val waitDeletes = source - handled

            playlistItemDao.deletePlaylistItemByIds(waitDeletes.map { it.id })
            playlistItemDao.upsert(handled.toList())


//            playlistItemDao.deletePlaylistItemByPlaylistId(playlistId)
//            playlistItemDao.insertAllPlaylistItem(list.mapIndexed { index, item ->
//                PlaylistItemEntity(
//                    playlistId = playlistId,
//                    mediaId = item.mediaId,
//                    position = index,
//                )
//            }.limitMAX(MAX))
        }
    }
}