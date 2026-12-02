package com.pointchange.samplevideo.utils.paging

import com.pointchange.samplevideo.database.AddPlayListVideoItem
import com.pointchange.samplevideo.database.VideoDao
import com.pointchange.samplevideo.database.VideoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

object MyPaging {
    private val _items = MutableStateFlow<List<AddPlayListVideoItem>>(emptyList())
    val items = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    private var currentPage = 0
    private val pageSize = 1000
    private var totalCount = 0

    suspend fun loading(videoDao: VideoDao) {
        _isLoading.value = true
        withContext(Dispatchers.IO) {
            try {
                totalCount = videoDao.count()
                while (_isLoading.value) {
                    if (currentPage == totalCount) {
                        break
                    }
                    val newItems = videoDao.getItemsPage(pageSize, currentPage * pageSize)
                    _items.update { old -> old + newItems }
                    currentPage += newItems.size - 1
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
}