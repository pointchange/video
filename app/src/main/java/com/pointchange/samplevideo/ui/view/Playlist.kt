package com.pointchange.samplevideo.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.database.queue.PlaylistUI
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.Cover
import com.pointchange.samplevideo.ui.components.resusable.CoverType
import com.pointchange.samplevideo.ui.components.resusable.MoreButton
import com.pointchange.samplevideo.ui.components.resusable.PlayListItem
import com.pointchange.samplevideo.ui.components.resusable.TitleTextFieldDialog
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Playlist(): Unit {
    val playlists by PlaylistRepository.playlistDao.observePlaylists()
        .collectAsStateWithLifecycle(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    Column {
        ListItem(
            headlineContent = {
                Text(text = "${playlists.size } " + "个播放器列表")
            },
            trailingContent = {
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(
                        painter = painterResource(R.drawable.round_add_24),
                        contentDescription = stringResource(R.string.add)
                    )
                }
            }
        )
        LazyColumn {
            items(count = playlists.size) { index ->
                val item = playlists.getOrNull(index)
                item?.let { playlistUI ->
                    PlayListItem(
                        playlistUIList = playlists,
                        item = playlistUI,
                        coverType = if (item.name == PlaylistRepository.FAVOR_NAME) CoverType.FAVOR else CoverType.VIDEO
                    ) {
                        Navigation3Manager.navigate(Route.PlaylistDetail(playlistUI))
                    }
                }
            }
        }
    }

    if( showAddDialog) {
        TitleTextFieldDialog(
            title = stringResource(R.string.create_list),
            onConfirm = { value ->
                PlaylistRepository.setNewName(value)
                showAddDialog = false
                Navigation3Manager.navigate(Route.AddPlaylist)
            }
        ) { showAddDialog = false }
    }

}