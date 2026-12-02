package com.pointchange.samplevideo.utils.saveable

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.utils.util.AppData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
object ObserveData {
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()
    val searchResult =
        _query.debounce(500.milliseconds).distinctUntilChanged().flatMapLatest { keyword ->
            if (keyword.isEmpty() || keyword.isBlank()) {
                flowOf(PagingData.empty())
            }else{
                VideoRepository.searchVideos(keyword)
            }
        }

    fun setQuery(query: String="") {
        _query.value = query
    }
}