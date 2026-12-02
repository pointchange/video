package com.pointchange.samplevideo.ui.view

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.components.resusable.ColumnMaxSizeCenter
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.theme.ext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaylist(): Unit {
    var count by remember { mutableIntStateOf(0) }
//    val allVideos by MyPaging.items.collectAsStateWithLifecycle()
    val allVideos by VideoRepository.videoDao.getAllVideos()
        .collectAsStateWithLifecycle(emptyList())

    val videosBoolean = remember(allVideos) {
        if (allVideos.isEmpty()) {
            mutableStateListOf<Boolean>()
        } else {
            mutableStateListOf<Boolean>().apply { addAll(allVideos.indices.toList().map { false }) }
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    BackButton()
                },
                title = {
                    Text(text = "$count " + stringResource(R.string.selected_item))
                },
                actions = {
                    IconButton(onClick = {
                        PlaylistRepository.createAndAdd(allVideos, videosBoolean)
                        Navigation3Manager.pop()
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.round_check_24),
                            contentDescription = stringResource(R.string.ok)
                        )
                    }
                }

            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(MaterialTheme.ext.spacing.medium)
        ) {
            if (allVideos.isEmpty()) {
                item {
                    ColumnMaxSizeCenter {
                        CircularProgressIndicator()
                    }
                }
            } else {
                item {
                    var allChecked by remember { mutableStateOf(false) }
                    ListItem(
                        modifier = Modifier.clickable {
                            allChecked = !allChecked
                            for (index in videosBoolean.indices) {
                                videosBoolean[index] = allChecked
                            }
                            count = if (allChecked) videosBoolean.size else 0
                        },
                        headlineContent = {
                            Text(text = stringResource(R.string.selected_all))
                        },
                        trailingContent = {
                            Checkbox(
                                checked = allChecked,
                                onCheckedChange = null
                            )
                        }
                    )
//                AddPlaylistItem(text = stringResource(R.string.selected_all)){selected ->
//                    if(selected){
//
//                    }else{
//
//                    }
//                }
                }
                items(count = allVideos.size) { index ->
                    val item = allVideos[index]
                    ListItem(
                        modifier = Modifier.clickable {
                            if (videosBoolean.getOrNull(index) == null) return@clickable
                            videosBoolean[index] = !videosBoolean[index]
                            count = if (videosBoolean[index]) count + 1 else count - 1
                        },
                        headlineContent = {
                            Text(text = item.path.substringAfterLast("/"))
                        },
                        trailingContent = {
                            Checkbox(
                                checked = videosBoolean.getOrNull(index) ?: false,
                                onCheckedChange = null
                            )
                        }
                    )

//                AddPlaylistItem(text = item.path.substringAfterLast("/")) { selected ->
//                    count = if (selected) count + 1 else count - 1
//                }
                }
            }
        }
    }
}