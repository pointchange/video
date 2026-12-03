package com.pointchange.samplevideo.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoDisplayState
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.ColumnMaxSizeCenter
import com.pointchange.samplevideo.ui.components.resusable.DeleteItemDialog
import com.pointchange.samplevideo.ui.components.resusable.ModalBottomSheetItems
import com.pointchange.samplevideo.ui.components.resusable.TitleDialog
import com.pointchange.samplevideo.ui.components.resusable.VideoList
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.ui.view.SelectedItem
import com.pointchange.samplevideo.utils.DataContainer
import com.pointchange.samplevideo.utils.san.Scanner
import java.nio.file.Paths
import kotlin.io.path.absolutePathString
import kotlin.io.path.fileSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoView(): Unit {
    val context = LocalContext.current
    val scanProgress by Scanner.scanProgress.collectAsStateWithLifecycle()

    val firstFolders by
    VideoRepository.repository.firstFolders.collectAsStateWithLifecycle()
    val folders by
    VideoRepository.repository.folders.collectAsStateWithLifecycle(firstFolders)

    val videos = VideoRepository.allVideos.collectAsLazyPagingItems()
    val videoDisplayState by VideoRepository.repository.videoDisplayState.collectAsStateWithLifecycle()
    var showModalBottomSheet by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(SelectedItem()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isRefreshing by Player.isRefreshing.collectAsStateWithLifecycle()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            Player.scanAndSaveInDatabase(isRefreshing = true)
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)) {
                val list = listOf(
                    DataContainer(
                        R.string.all_folder,
                        R.drawable.baseline_folder_24
                    ) { VideoRepository.repository.setVideoDisplayState(VideoDisplayState.VIDEO) },
                    DataContainer(
                        R.string.all_video,
                        R.drawable.baseline_local_movies_24
                    ) { VideoRepository.repository.setVideoDisplayState(VideoDisplayState.FOLDER) },
                )
                val item = if (videoDisplayState == VideoDisplayState.VIDEO) {
                    list.last()
                } else {
                    list.first()
                }
                AssistChip(
                    leadingIcon = {
                        Icon(
                            painterResource(item.icon),
                            contentDescription = null
                        )
                    },
                    onClick = {
                        item.handle()
                        Player.switchIsVideoItemDisplay()
                    },
                    label = {
                        Text(text = stringResource(item.text))
                    }
                )
            }
            when (videoDisplayState) {
                VideoDisplayState.FOLDER -> {
                    LazyColumn() {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(MaterialTheme.ext.spacing.medium),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "${folders.size} 个文件夹")
                            }
                        }
                        items(count = folders.size) { index ->
                            val item = folders[index]
                            Row(
                                modifier = Modifier
                                    .clickable {
                                        VideoRepository.setParentPath(item.parentPath)
                                        Navigation3Manager.navigate(Route.FolderItem(item))
                                    }
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = MaterialTheme.ext.spacing.medium,
                                        vertical = MaterialTheme.ext.spacing.small
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.baseline_folder_24),
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = MaterialTheme.ext.spacing.medium)
                                ) {
                                    Text(
                                        text = item.folderName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = item.parentPath,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = item.videoCount.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                IconButton(onClick = {
                                    selected = SelectedItem(item.folderName, item.parentPath)
                                    showModalBottomSheet = true
                                }) {
                                    Icon(
                                        painterResource(R.drawable.baseline_more_vert_24),
                                        contentDescription = stringResource(R.string.more),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
                                    )
                                }

                            }
                        }
                    }
                }

                VideoDisplayState.VIDEO -> {
                    val firstVideos by
                    VideoRepository.repository.firstVideos.collectAsStateWithLifecycle()

                    when (videos.loadState.refresh) {
                        is LoadState.Error -> {
                            var isShow by remember { mutableStateOf(false) }
                            if (isShow) {
                                TitleDialog("LoadState.Error", onConfirm = {

                                }) { isShow = false }
                            }
                        }

                        LoadState.Loading -> {
                            VideoList(list = firstVideos)
                        }

                        is LoadState.NotLoading -> {
                            VideoList(list = videos.itemSnapshotList.items)
                        }
                    }

                }

                else -> {
                    ColumnMaxSizeCenter {
                        val firstPlay by Player.firstPlay.collectAsStateWithLifecycle()

                        if (scanProgress.isOpen) {
                            ListItem(
                                headlineContent = {
                                    Text(text = "找到了：" + scanProgress.count)
                                },
                                supportingContent = {
                                    Text(text = scanProgress.progressText)
                                }
                            )
                        }
                        Button(onClick = {
                            Player.scanAndSaveInDatabase()
                            if(firstPlay){
                                Player.playTest(context)
                            }
                        }) {
                            Text(text = stringResource(R.string.local_scan))
                        }
                    }
                }
            }
        }

    }

    if (showModalBottomSheet) {
        val list = listOf(
            DataContainer(R.string.share, R.drawable.baseline_share_24) {
                selected.parentPath?.let {
                    Player.handleShareItem(it, context)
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
                selected.folderName ?: "未知名",
                R.drawable.twotone_folder_open_24
            )
        }
    }
    if (showDeleteDialog) {
        val item = selected
        DeleteItemDialog(
            title = R.string.delete_title,
            text = R.string.delete_text,
            onConfirm = { realDelete ->
                item.parentPath?.let {
                    Player.deleteItemByParentPath(it, realDelete)
                }
                Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
            },
            onBack = { showDeleteDialog = false }
        )

    }
}


private fun requestAllFileAccessPermission(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        return
    }
    if (Environment.isExternalStorageManager()) {
        return
    }
    try {
        val intent = Intent(
            Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION,
            "package:${context.packageName}".toUri()
        )
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        context.startActivity(intent)
    }
}