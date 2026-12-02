package com.pointchange.samplevideo.ui.view

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.pointchange.samplevideo.database.FolderItem
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.components.resusable.VideoList
import com.pointchange.samplevideo.ui.nav.Navigation3Manager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderItem(folderItem: FolderItem) {
    val videos = VideoRepository.videos.collectAsLazyPagingItems()
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    BackButton()
                },
                title = {
                    Text(
                        text = folderItem.folderName,
                        modifier = Modifier.basicMarquee(),
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                actions = {}
            )
        },
    ) { paddingValues ->
        VideoList(
            modifier = Modifier.padding(paddingValues),
            list = videos.itemSnapshotList.items,
        )
    }

}


