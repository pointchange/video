package com.pointchange.samplevideo.database

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.pointchange.samplevideo.database.VideoRepository.videoDao
import com.pointchange.samplevideo.database.queue.PlaylistItemEntity
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.utils.paging.MyPaging
import com.pointchange.samplevideo.utils.util.AppData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlin.properties.Delegates

@OptIn(ExperimentalCoroutinesApi::class)
object VideoRepository {
    lateinit var videoDao: VideoDao
        private set
    lateinit var repository: Repository
    private val _parentPath = MutableStateFlow("")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun init(dao: VideoDao) {
        videoDao = dao
        repository = Repository(dao)
//        repository?.init()
    }

    fun searchVideos(keyword: String) = Pager(
        config = PagingConfig(pageSize = 20, prefetchDistance = 5, enablePlaceholders = false),
        pagingSourceFactory = {
            videoDao.searchVideos(keyword)
        }
    ).flow

    val videos = _parentPath.flatMapLatest { folderPath ->
        Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 5, enablePlaceholders = false),
            pagingSourceFactory = {
                videoDao.pagingVideosInFolder(folderPath)
            }
        ).flow
    }.cachedIn(scope)
    val allVideos = Pager(
        config = PagingConfig(pageSize = 20, prefetchDistance = 5, enablePlaceholders = false),
        pagingSourceFactory = {
            videoDao.pagingAllVideos()
        }
    ).flow.cachedIn(scope)

//    val favors = Pager(
//        config = PagingConfig(pageSize = 20, prefetchDistance = 5, enablePlaceholders = false),
//        pagingSourceFactory = {
//            videoDao.getAllFavoriteVideo()
//        }
//    ).flow.cachedIn(scope)

    fun setParentPath(parentPath: String) {
        _parentPath.value = parentPath
    }

    fun loadAddPlaylistData() {
        scope.launch {
            MyPaging.loading(videoDao)
        }
    }

    fun editFavors(list: List<PlaylistItemEntity>) {
        scope.launch {

        }
    }

    fun deleteAll() {
        scope.launch {
            videoDao.deleteAll()
        }
    }

}