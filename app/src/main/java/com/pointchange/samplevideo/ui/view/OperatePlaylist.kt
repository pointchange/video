package com.pointchange.samplevideo.ui.view

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.queue.OperatePlaylistItem
import com.pointchange.samplevideo.database.queue.PlaylistItemRepository
import com.pointchange.samplevideo.database.queue.PlaylistMediaRow
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.components.resusable.ColumnMaxSizeCenter
import com.pointchange.samplevideo.ui.components.resusable.EmptyText
import com.pointchange.samplevideo.ui.components.resusable.TitleSubTitle
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.util.swap
import com.pointchange.samplevideo.utils.util.toFormatTime
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatePlaylist(
    playlistId: Long,
    playlistName: String,
    list: List<PlaylistMediaRow>
) {
    val list = remember { list.toMutableStateList() }

    val lazyListState = rememberLazyListState()
    val reorderableListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        list.swap(from.index, to.index)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton() },
                title = {
                    Text(text = playlistName)
                },
                actions = {
                    IconButton(onClick = {
                        PlaylistItemRepository.edit(list, playlistId)
                        Navigation3Manager.pop()
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.round_check_24),
                            contentDescription = stringResource(R.string.ok),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (list.isEmpty()) {
            EmptyText(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            items(count = list.size, key = { index -> list[index].itemId }) { index ->
                val item = list[index]
                ReorderableItem(state = reorderableListState, key = item.itemId) {
                    Box(modifier = Modifier.longPressDraggableHandle()) {
                        Row(
                            modifier = Modifier
                                .clickable {}
                                .background(color = MaterialTheme.colorScheme.surface)
                                .fillMaxWidth()
                                .padding(
                                    vertical = MaterialTheme.ext.spacing.small
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(modifier = Modifier.draggableHandle(), onClick = {}) {
                                Icon(
                                    painter = painterResource(R.drawable.baseline_drag_handle_24),
                                    contentDescription = stringResource(R.string.drag)
                                )
                            }

                            TitleSubTitle(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = MaterialTheme.ext.spacing.small),
                                title = item.name,
                                subTitle = item.duration.toFormatTime()
                            )
                            IconButton(onClick = {
                                list.removeAt(index)
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.baseline_delete_24),
                                    contentDescription = stringResource(R.string.delete)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

