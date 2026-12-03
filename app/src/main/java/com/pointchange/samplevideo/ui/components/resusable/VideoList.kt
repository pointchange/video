package com.pointchange.samplevideo.ui.components.resusable

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.player.Core
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.DataContainer
import com.pointchange.samplevideo.utils.resolver.MediaResolver
import com.pointchange.samplevideo.utils.util.shareOneFile
import com.pointchange.samplevideo.utils.util.toFormatTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoList(
    modifier: Modifier = Modifier,
    list: List<VideoEntity>,
) {
    val context = LocalContext.current
    var showModalBottomSheet by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<VideoEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

//    LazyColumn(modifier = modifier) {
//        item {
//            ListItem(
//                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
//                headlineContent = {
//                    Text(text = "${list.size} 个视频")
//                })
//        }
//        items(count = list.size) { index ->
//            val item = list[index]
//
//            Row(
//                modifier = Modifier
//                    .clickable {
////                        Player.setFullscreen(true)
//                        Player.prepare(item)
//                        Navigation3Manager.navigate(Route.PlayerScreen)
//                    }
//                    .fillMaxWidth()
//                    .height(100.dp)
//                    .padding(
//                        vertical = MaterialTheme.ext.spacing.small,
//                        horizontal = MaterialTheme.ext.spacing.medium
//                    ),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Box(modifier = Modifier.size(100.dp)) {
//                    Cover(item.coverUri)
//                }
//                TitleSubTitle(
//                    modifier = Modifier
//                        .weight(1f)
//                        .fillMaxHeight()
//                        .padding(start = MaterialTheme.ext.spacing.medium),
//                    title = item.name,
//                    subTitle = item.duration.toFormatTime()
//
//                )
//                MoreButton {
//                    selected = item
//                    showModalBottomSheet = true
//                }
//            }
//        }
//    }

    LeaderTrailList(
        modifier = modifier,
        list = list,
        itemsOnClick = { item, index ->
            Player.prepare(item, index)
            PlayList.clearAndAddAll(list)
            Navigation3Manager.navigate(Route.PlayerScreen)
        },
        trailing = {
            MoreButton {
                selected = it
                showModalBottomSheet = true
            }
        }
    )
    if (showModalBottomSheet) {
        val list = listOf(
            DataContainer(R.string.information, R.drawable.outline_info_24) {
                selected?.let { videoEntity ->
                    Navigation3Manager.navigate(Route.Info(videoEntity.path, videoEntity.coverUri))
                }
                showModalBottomSheet = false
            },
            DataContainer(R.string.share, R.drawable.baseline_share_24) {
                selected?.let { videoEntity ->
                    shareOneFile(context, videoEntity.path)
                }
                showModalBottomSheet = false
            },
            DataContainer(R.string.delete, R.drawable.baseline_delete_24) {
                showDeleteDialog = true
                showModalBottomSheet = false
            },
        )
        ModalBottomSheet(
            onDismissRequest = { showModalBottomSheet = false }
        ) {
            ModalBottomSheetItems(
                list,
                selected?.name ?: "未知名",
                R.drawable.baseline_movie_24
            )
        }
    }
    if (showDeleteDialog) {
        DeleteItemDialog(
            title = R.string.delete_item_title,
            text = R.string.delete_item_text,
            onConfirm = { isDelete ->
                selected?.let { videoEntity ->
                    Player.deleteItemById(videoEntity.id, videoEntity.path, isDelete)
                }
                Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
            },
            onBack = { showDeleteDialog = false }
        )
    }
}