package com.pointchange.samplevideo.ui.view

import android.graphics.pdf.models.ListItem
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.pointchange.samplevideo.MainActivity
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.database.queue.OperatePlaylistItem
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.database.queue.PlaylistItemRepository
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.database.queue.PlaylistUI
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.components.resusable.ColumnMaxSizeCenter
import com.pointchange.samplevideo.ui.components.resusable.Cover
import com.pointchange.samplevideo.ui.components.resusable.CoverType
import com.pointchange.samplevideo.ui.components.resusable.EmptyText
import com.pointchange.samplevideo.ui.components.resusable.MoreButton
import com.pointchange.samplevideo.ui.components.resusable.TitleSubTitle
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.DataContainer
import com.pointchange.samplevideo.utils.remember.rememberStatusBarHeight
import com.pointchange.samplevideo.utils.util.toFormatTime
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.round


//data class DetailContent(
//    val path: String,
//    val name: String,
//    val duration: Long,
//)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetail(playlistUI: PlaylistUI): Unit {
    val density = LocalDensity.current
    var topAppBarHeightPx by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val details by PlaylistItemRepository.playlistItemDao.observePlaylist(playlistId = playlistUI.id)
        .collectAsStateWithLifecycle(emptyList())
    var videos by remember { mutableStateOf<List<VideoEntity>>(emptyList()) }
    LaunchedEffect(details) {
        val ids = details.map { it.mediaId }
        val items = VideoRepository.videoDao.getAllItemsByIds(ids).associateBy { it.id }
        videos = ids.mapNotNull { id -> items[id] }
    }
    val coverPath by PlaylistItemRepository.playlistItemDao.getFirstPlaylistItemCoverPath(
        playlistId = playlistUI.id
    ).collectAsStateWithLifecycle(null)
    val isFavor =
        if (playlistUI.name == PlaylistRepository.FAVOR_NAME) CoverType.FAVOR else CoverType.VIDEO
    val actions = listOf(
        DataContainer(R.string.operate_playlist, R.drawable.round_edit_note_24) {
            if (details.isEmpty()) return@DataContainer
            Navigation3Manager.navigate(
                Route.OperatePlaylist(
                    playlistUI.id,
                    playlistUI.name,
                    details
                )
            )
        }
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.background)
    ) {
        val viewportHeight = maxHeight
        val collapsed by remember {
            derivedStateOf {
                listState.firstVisibleItemScrollOffset >= (with(density) { (viewportHeight / 2).toPx() } - topAppBarHeightPx)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (details.isEmpty()) {
                EmptyText()
            } else {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    item(key = "header") {
                        Box(modifier = Modifier.height(viewportHeight / 2)) {
                            Cover(path = coverPath, coverType = isFavor)
                            Box(
                                modifier = Modifier
                                    .background(
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.12f),
                                                MaterialTheme.colorScheme.surface
                                            ),
                                        )
                                    )
                                    .fillMaxSize()
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = MaterialTheme.ext.spacing.medium),
                            ) {
                                Text(
                                    text = playlistUI.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${details.size} 个视频",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        }
                    }
                    items(count = details.size, key = { details[it].path }) { index ->
                        val item = details[index]
                        Row(
                            modifier = Modifier
                                .clickable {
                                    if (videos.isNotEmpty()) {
                                        videos.getOrNull(index)?.let { videoEntity ->
                                            Player.prepare(videoEntity, index)
                                            PlayList.clearAndAddAll(videos)
                                            Navigation3Manager.navigate(Route.PlayerScreen)
                                        }
                                    }
//                                    Player.prepare()
                                }
                                .fillMaxWidth()
                                .height(64.dp)
                                .background(color = MaterialTheme.colorScheme.background),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TitleSubTitle(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = MaterialTheme.ext.spacing.medium),
                                title = item.name,
                                subTitle = item.duration.toFormatTime()
                            )
                        }
                    }
                    item(key = "scroll") {
                        if (viewportHeight < 64.dp * details.size) return@item
                        Spacer(
                            modifier = Modifier.height(
                                viewportHeight - 64.dp * details.size - with(
                                    density
                                ) { topAppBarHeightPx.toDp() })
                        )
                    }
                }
            }
            TopAppBar(
                modifier = Modifier
                    .onSizeChanged {
                        topAppBarHeightPx = it.height
                    }
                    .align(Alignment.TopCenter)
                    .zIndex(1f),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (collapsed) Color.Unspecified else Color.Transparent
                ),
                navigationIcon = { BackButton() },
                title = {
                    if (collapsed)
                        Text(text = playlistUI.name)
                },
                actions = {
                    actions.forEach { (text, icon, onClick) ->
                        IconButton(onClick = onClick) {
                            Icon(
                                painter = painterResource(icon),
                                contentDescription = stringResource(text)
                            )
                        }
                    }
                }
            )
        }
    }
}

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun PlaylistDetail(playlistUI: PlaylistUI): Unit {
//
//    if (playlistUI.id == -1L) {
//        val favors = VideoRepository.favors.collectAsLazyPagingItems()
//        val items = favors.itemSnapshotList.items
//        val listEmpty = items.isEmpty()
//        val coverPath = if (listEmpty) null else items.first().coverUri
//        val list = listOf(
//            DataContainer(R.string.operate_playlist, R.drawable.round_edit_note_24) {
//                if (listEmpty) return@DataContainer
//                val map = items.map {
//                    OperatePlaylistItem(
//                        playlistId = playlistUI.id,
//                        mediaId = it.id,
//                        name = it.name,
//                        duration = it.duration
//                    )
//                }
//                Navigation3Manager.navigate(
//                    Route.OperatePlaylist(
//                        playlistUI.id,
//                        playlistUI.name,
//                        map
//                    )
//                )
//            }
//        )
//        val contents = if (listEmpty) emptyList() else items.map {
//            DetailContent(
//                path = it.path,
//                name = it.name,
//                duration = it.duration
//            )
//        }
//        DetailContainer(
//            coverPath = coverPath,
//            coverType = CoverType.FAVOR,
//            playlistUI = playlistUI,
//            contents = contents,
//            actionList = list
//        )
//    } else {
//        val coverPath by PlaylistItemRepository.playlistItemDao.getFirstPlaylistItemCoverPath(
//            playlistId = playlistUI.id
//        ).collectAsStateWithLifecycle(null)
//        val details by PlaylistItemRepository.playlistItemDao.observePlaylist(playlistId = playlistUI.id)
//            .collectAsStateWithLifecycle(emptyList())
//        val list = listOf(
//            DataContainer(R.string.operate_playlist, R.drawable.round_edit_note_24) {
//                if (details.isEmpty()) return@DataContainer
//                val map = details.map {
//                    OperatePlaylistItem(
//                        playlistItemId = it.itemId,
//                        playlistId = playlistUI.id,
//                        mediaId = it.mediaId,
//                        position = it.position,
//                        name = it.name,
//                        duration = it.duration
//                    )
//                }
//                Navigation3Manager.navigate(
//                    Route.OperatePlaylist(
//                        playlistUI.id,
//                        playlistUI.name,
//                        map
//                    )
//                )
//            }
//        )
//        val contents = details.map {
//            DetailContent(
//                path = it.path,
//                name = it.name,
//                duration = it.duration
//            )
//        }
//        DetailContainer(
//            coverPath = coverPath,
//            playlistUI = playlistUI,
//            contents = contents,
//            actionList = list
//        )
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DetailContainer(
//    coverPath: String?,
//    coverType: CoverType = CoverType.VIDEO,
//    playlistUI: PlaylistUI,
//    contents: List<DetailContent>,
//    actionList: List<DataContainer>,
//) {
//    val density = LocalDensity.current
//    var topAppBarHeightPx by remember { mutableIntStateOf(0) }
//    val listState = rememberLazyListState()
//    BoxWithConstraints(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.background)
//    ) {
//        val viewportHeight = maxHeight
//        val collapsed by remember {
//            derivedStateOf {
//                listState.firstVisibleItemScrollOffset >= (with(density) { (viewportHeight / 2).toPx() } - topAppBarHeightPx)
//            }
//        }
//
//        Box(modifier = Modifier.fillMaxSize()) {
//            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
//                item(key = "header") {
//                    Box(modifier = Modifier.size(viewportHeight / 2)) {
//                        Cover(path = coverPath, coverType = coverType)
//                        Box(
//                            modifier = Modifier
//                                .background(
//                                    brush = Brush.verticalGradient(
//                                        listOf(
//                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.12f),
//                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.48f),
//                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.60f),
//                                            MaterialTheme.colorScheme.surface
//                                        )
//                                    )
//                                )
//                                .fillMaxSize()
//                        )
//
//                        Column(
//                            modifier = Modifier
//                                .align(Alignment.BottomStart)
//                                .padding(horizontal = MaterialTheme.ext.spacing.medium),
//                        ) {
//                            Text(
//                                text = playlistUI.name,
//                                style = MaterialTheme.typography.titleLarge
//                            )
//                            Text(
//                                text = "${playlistUI.count} 个视频",
//                                style = MaterialTheme.typography.labelMedium,
//                                color = MaterialTheme.colorScheme.outline
//                            )
//                        }
//                    }
//                }
//                items(count = contents.size, key = { contents[it].path }) { index ->
//                    val item = contents[index]
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(64.dp),
//                        verticalAlignment = Alignment.CenterVertically,
//                    ) {
//                        Column(
//                            modifier = Modifier
//                                .weight(1f)
//                                .padding(start = MaterialTheme.ext.spacing.medium)
//                        ) {
//                            Text(text = item.name)
//                            Text(
//                                text = item.duration.toFormatTime(),
//                                style = MaterialTheme.typography.labelMedium,
//                                color = MaterialTheme.colorScheme.outline
//                            )
//                        }
//                    }
//                }
//                item(key = "scroll") {
//                    if (viewportHeight < 64.dp * contents.size) return@item
//                    Spacer(
//                        modifier = Modifier.height(
//                            viewportHeight - 64.dp * contents.size - with(
//                                density
//                            ) { topAppBarHeightPx.toDp() })
//                    )
//                }
//            }
//            TopAppBar(
//                modifier = Modifier
//                    .onSizeChanged {
//                        topAppBarHeightPx = it.height
//                    }
//                    .align(Alignment.TopCenter)
//                    .zIndex(1f),
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = if (collapsed) Color.Unspecified else Color.Transparent
//                ),
//                navigationIcon = { BackButton() },
//                title = {
//                    if (collapsed)
//                        Text(text = playlistUI.name)
//                },
//                actions = {
//                    actionList.forEach { (text, icon, onClick) ->
//                        IconButton(onClick = onClick) {
//                            Icon(
//                                painter = painterResource(icon),
//                                contentDescription = stringResource(text)
//                            )
//                        }
//                    }
//                }
//            )
//        }
//
//    }
//}