package com.pointchange.samplevideo.database.queue

import androidx.compose.ui.util.fastFilteredMap
import com.pointchange.samplevideo.database.AddPlayListVideoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object PlaylistRepository {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    lateinit var playlistDao: PlaylistDao
    private var addName = ""
    const val FAVOR_NAME = "我的收藏"
    fun init(dao: PlaylistDao): Unit {
        playlistDao = dao
        scope.launch {
            val count = playlistDao.getCount()
            if (count == 0) {
                playlistDao.insertPlaylist(
                    PlaylistEntity(
                        name = FAVOR_NAME
                    )
                )
            }
        }
    }

    fun setNewName(name: String) {
        addName = name
    }

    fun createAndAdd(allVideos: List<AddPlayListVideoItem>, videosBoolean: List<Boolean>) {
        scope.launch {
//            val isTrue = videosBoolean.associate {  }
//            val videoIds = if (isTrue.isEmpty()) emptyList() else
//                allVideos.filterIndexed { index, item -> isTrue.contains(index) }.map { it.id }
            val videoIds =
                allVideos.filterIndexed { index, item -> videosBoolean[index] }.map { it.id }
            val playlistId = playlistDao.insertPlaylist(PlaylistEntity(name = addName))
            if (videoIds.isEmpty()) return@launch
            PlaylistItemRepository.add(playlistId, videoIds)
        }
    }

    fun delete(id: Long) {
        scope.launch {
            playlistDao.deletePlaylist(id)
        }
    }

    fun renamePlaylist(id: Long, newName: String) {
        scope.launch {
            playlistDao.renamePlaylist(id, newName)
        }
    }

}