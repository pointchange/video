package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.queue.PlaylistItemRepository
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.database.queue.PlaylistUI
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.DataContainer

enum class PlayListItemBottomSheetState {
    MORE,
    PLAYLIST,
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayListItem(
    item: PlaylistUI,
    playlistUIList: List<PlaylistUI> = emptyList(),
    coverType: CoverType = CoverType.VIDEO,
    onClick: () -> Unit = {}
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showClearFavorDialog by remember { mutableStateOf(false) }
    var playListItemBottomSheetState by remember { mutableStateOf(PlayListItemBottomSheetState.MORE) }
    val list = if (coverType == CoverType.FAVOR) {
        listOf(
            DataContainer(R.string.add_playlist, R.drawable.round_playlist_add_24) {
                playListItemBottomSheetState = PlayListItemBottomSheetState.PLAYLIST
            },
            DataContainer(R.string.clear_favor, R.drawable.baseline_clear_all_24) {
                showClearFavorDialog = true
            }
        )
    } else {
        listOf(
            DataContainer(R.string.playlist_rename, R.drawable.round_drive_file_rename_outline_24) {
                playListItemBottomSheetState = PlayListItemBottomSheetState.MORE
                showRenameDialog = true
                showBottomSheet = false
            },
            DataContainer(R.string.delete, R.drawable.baseline_delete_24) {
                playListItemBottomSheetState = PlayListItemBottomSheetState.MORE
                showDeleteDialog = true
                showBottomSheet = false
            },
            DataContainer(R.string.add_playlist, R.drawable.round_playlist_add_24) {
                playListItemBottomSheetState = PlayListItemBottomSheetState.PLAYLIST
            }
        )
    }

    LeaderContentTailItem(
        item = item,
        coverType = coverType,
        tailing = {
            MoreButton {
                showBottomSheet = true
            }
        }
    ) {
        onClick()
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false }
        ) {
            when (playListItemBottomSheetState) {
                PlayListItemBottomSheetState.MORE -> {
                    ModalBottomSheetItems(
                        list,
                        item.name,
                        R.drawable.round_playlist_play_24
                    )
                }

                PlayListItemBottomSheetState.PLAYLIST -> {
                    LazyColumn {
                        items(items = playlistUIList, key = { it.id }) { playlistUIListItem ->
                            LeaderContentTailItem(item = playlistUIListItem) {
                                PlaylistItemRepository.addPlayList(item.id, playlistUIListItem.id)
                                showBottomSheet = false
                            }
                        }
                    }
                }
            }

        }
    }
    if (showRenameDialog) {
        TitleTextFieldDialog(
            title = stringResource(R.string.playlist_rename),
            onConfirm = { value ->
                PlaylistRepository.renamePlaylist(item.id, value)
            }
        ) { showRenameDialog = false }
    }
    if (showDeleteDialog) {
        TitleDialog(
            title = stringResource(R.string.delete_playlist),
            onConfirm = {
                PlaylistRepository.delete(item.id)
            }
        ) { showDeleteDialog = false }
    }
    if (showClearFavorDialog) {
        TitleDialog(
            title = stringResource(R.string.clear_favor_playlist),
            onConfirm = {
                PlaylistItemRepository.delete(item.id)
            }
        ) { showClearFavorDialog = false }
    }
}