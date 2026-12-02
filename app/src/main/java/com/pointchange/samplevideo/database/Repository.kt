package com.pointchange.samplevideo.database

import com.pointchange.samplevideo.database.queue.PlaylistEntity
import com.pointchange.samplevideo.database.queue.PlaylistItemEntity
import com.pointchange.samplevideo.database.queue.PlaylistItemRepository
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.datastore.DataStoreKey
import com.pointchange.samplevideo.datastore.DataStoreProvider
import com.pointchange.samplevideo.player.Player.settingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class Repository(private val videoDao: VideoDao) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val folders = videoDao.observeFolders()
        .shareIn(scope, started = SharingStarted.Eagerly, replay = Int.MAX_VALUE)
    private val _firstFolders = MutableStateFlow<List<FolderItem>>(emptyList())
    val firstFolders = _firstFolders.asStateFlow()
    private val _firstVideos = MutableStateFlow<List<VideoEntity>>(emptyList())
    val firstVideos = _firstVideos.asStateFlow()
    private val _videoDisplayState = MutableStateFlow(VideoDisplayState.EMPTY)
    val videoDisplayState = _videoDisplayState.asStateFlow()

    init {
        scope.launch {
            launch {
                _firstFolders.value = videoDao.getSomeFolders(10)
                _firstVideos.value = videoDao.getSomeVideos(10)
            }
            launch {
                videoDao.countFlow().collect { count ->
                    if (count == 0) {
                        setVideoDisplayState(VideoDisplayState.EMPTY)
                    } else {
                        val isVideoDisplay = DataStoreProvider.INSTANCE.getIsVideoDisplay().first()
                        if (isVideoDisplay) {
                            setVideoDisplayState(VideoDisplayState.VIDEO)
                        } else {
                            setVideoDisplayState(VideoDisplayState.FOLDER)
                        }

                    }
                }
            }
//            launch {
//                suspend fun handle(list: List<Long>) {
//                    val count = PlaylistRepository.playlistDao.getCount()
//                    val id = if (count == 0) {
//                        PlaylistRepository.playlistDao.insertPlaylist(
//                            PlaylistEntity(
//                                name = "我的收藏"
//                            )
//                        )
//                    } else 1L
//                    PlaylistItemRepository.playlistItemDao.deletePlaylistItemByPlaylistId(id)
//                    val map = list.mapIndexed { index, entity ->
//                        PlaylistItemEntity(
//                            mediaId = entity,
//                            position = index,
//                            playlistId = id,
//                        )
//                    }
//                    PlaylistItemRepository.playlistItemDao.insertAllPlaylistItem(map)
//                }
//                videoDao.getAllFavoriteVideoFlow().collect {
//                    try {
//                        handle(it)
//                    } catch (e: Exception) {
//                        delay(2000.milliseconds)
//                        handle(it)
//                    }
//                }
//            }

        }
    }

    fun setVideoDisplayState(videoDisplayState: VideoDisplayState) {
        _videoDisplayState.value = videoDisplayState
        scope.launch {
            DataStoreProvider.INSTANCE.setIsVideoDisplay(VideoDisplayState.VIDEO == videoDisplayState)
        }
    }
//    fun init() {
//        scope.launch {
//            _firstFolders.value = videoDao.getSomeFolders(10)
//            _firstVideos.value = videoDao.getSomeVideos(10)
//        }
//    }

}