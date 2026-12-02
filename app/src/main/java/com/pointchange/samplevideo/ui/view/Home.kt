package com.pointchange.samplevideo.ui.view

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoDisplayState
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.Settings
import com.pointchange.samplevideo.ui.components.resusable.ColumnMaxSizeCenter
import com.pointchange.samplevideo.ui.components.resusable.DeleteItemDialog
import com.pointchange.samplevideo.ui.components.resusable.ModalBottomSheetItems
import com.pointchange.samplevideo.ui.components.resusable.SearchBarIconButton
import com.pointchange.samplevideo.ui.components.resusable.VideoList
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.nav.bottom.BottomNav3
import com.pointchange.samplevideo.ui.nav.bottom.BottomRoute
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.DataContainer
import com.pointchange.samplevideo.utils.san.Scanner
import com.pointchange.samplevideo.utils.saveable.ObserveData

data class SelectedItem(
    val folderName: String? = null,
    val parentPath: String? = null,
)

private enum class BottomSheetState {
    NULL,
    SETTINGS
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val settingState by Player.settingState.collectAsStateWithLifecycle()
    val scanState by Scanner.scanState.collectAsStateWithLifecycle()
    val scanProgress by Scanner.scanProgress.collectAsStateWithLifecycle()
//    val folders by
//    VideoRepository.videoDao.observeFolders()
//        .collectAsStateWithLifecycle(initialValue = emptyList())
    val firstFolders by
    VideoRepository.repository.firstFolders.collectAsStateWithLifecycle()
    val folders by
    VideoRepository.repository.folders.collectAsStateWithLifecycle(firstFolders)

    val videos = VideoRepository.allVideos.collectAsLazyPagingItems()

    var showModalBottomSheet by remember { mutableStateOf(false) }
    var searchBarExpanded by rememberSaveable { mutableStateOf(false) }
    var selected by remember { mutableStateOf(SelectedItem()) }
    val query by ObserveData.query.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
//    val count by VideoRepository.videoDao.countFlow().collectAsStateWithLifecycle(0)
//    var homeDisplayState by rememberSaveable { mutableStateOf(HomeDisplayState.FOLDER) }

    val videoDisplayState by VideoRepository.repository.videoDisplayState.collectAsStateWithLifecycle()

//    LaunchedEffect(count) {
//        if (count == 0 && folders.isEmpty()) {
//            homeDisplayState = HomeDisplayState.EMPTY
//        } else {
//            //
//            if (settingState.isVideoItemDisplay) {
//                homeDisplayState = HomeDisplayState.VIDEO
//            } else {
//                homeDisplayState = HomeDisplayState.FOLDER
//            }
//        }
//    }
    var showBottomSheet by remember { mutableStateOf(BottomSheetState.NULL) }

        Scaffold(
            topBar = {
                SearchBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { traversalIndex = 0f }
                        .padding(if (searchBarExpanded) 0.dp else MaterialTheme.ext.spacing.medium),
                    inputField = {
                        val searchBarLeadingIconList = listOf(
                            DataContainer(R.string.search, R.drawable.baseline_search_24) {

                            },
                            DataContainer(R.string.back, R.drawable.baseline_arrow_back_24) {
                                searchBarExpanded = false
                            },
                        )

                        val searchBarTrailingIconList = listOf(
                            DataContainer(R.string.settings, R.drawable.round_settings_24) {
                                showBottomSheet = BottomSheetState.SETTINGS
                            },
                            DataContainer(R.string.clear, R.drawable.baseline_close_24) {
                                ObserveData.setQuery()
                            },
                        )
                        SearchBarDefaults.InputField(
                            query = query,
                            onQueryChange = { ObserveData.setQuery(it) },
                            onSearch = {
                                searchBarExpanded = false
                            },
                            expanded = searchBarExpanded,
                            onExpandedChange = { searchBarExpanded = it },
                            placeholder = { Text(text = stringResource(R.string.search)) },
                            leadingIcon = {
                                val searchBarLeadingIconState =
                                    if (searchBarExpanded) searchBarLeadingIconList.last() else searchBarLeadingIconList.first()
                                SearchBarIconButton(searchBarLeadingIconState)
                            },
                            trailingIcon = {
                                if (searchBarExpanded) {
                                    SearchBarIconButton(
                                        searchBarTrailingIconList.last(),
                                        show = query.isNotEmpty()
                                    )
                                } else {
                                    SearchBarIconButton(searchBarTrailingIconList.first())
                                }
                            }
                        )
                    },
                    expanded = searchBarExpanded,
                    onExpandedChange = { searchBarExpanded = it },
                ) {
                    val searchResult = ObserveData.searchResult.collectAsLazyPagingItems()
                    when (searchResult.loadState.refresh) {
                        is LoadState.Error -> {
                            ColumnMaxSizeCenter {
                                Icon(
                                    painterResource(R.drawable.baseline_error_24),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = stringResource(R.string.error),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        LoadState.Loading -> {
                            ColumnMaxSizeCenter {
                                CircularProgressIndicator()
                            }
                        }

                        is LoadState.NotLoading -> {
                            VideoList(list = searchResult.itemSnapshotList.items)
                        }
                    }
                }
            },
            bottomBar = {
                val list = listOf(
                    DataContainer(R.string.video_view, R.drawable.baseline_movie_24) {
                        Navigation3Manager.bottomNavigate(BottomRoute.HOME)
                    },
                    DataContainer(R.string.playlist, R.drawable.round_playlist_play_24) {
                        Navigation3Manager.bottomNavigate(BottomRoute.PLAYLIST)
                    },
                )
                var selectedDestination by rememberSaveable { mutableIntStateOf(0) }
                NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                    list.forEachIndexed { index, container ->
                        NavigationBarItem(
                            selected = selectedDestination == index,
                            onClick = {
                                container.handle()
                                selectedDestination = index
                            },
                            icon = {
                                Icon(painterResource(container.icon), contentDescription = null)
                            },
                            label = {
                                Text(text = stringResource(container.text))
                            }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
            ) {
                BottomNav3()
            }
        }



    if (showBottomSheet != BottomSheetState.NULL) {
        fun close() {
            showBottomSheet = BottomSheetState.NULL
        }
        ModalBottomSheet(onDismissRequest = { close() }) {
            when (showBottomSheet) {
                BottomSheetState.SETTINGS -> {
                    Settings(onClose = { close() })
                }

                else -> {}
            }
        }
    }

}