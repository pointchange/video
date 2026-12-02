package com.pointchange.samplevideo.ui.view

import android.content.ClipData
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.components.resusable.Cover
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.resolver.FileInfo
import com.pointchange.samplevideo.utils.resolver.MediaInfo
import com.pointchange.samplevideo.utils.resolver.MediaInfoLists
import com.pointchange.samplevideo.utils.resolver.MediaResolver
import com.pointchange.samplevideo.utils.resolver.formatString
import com.pointchange.samplevideo.utils.resolver.info
import com.pointchange.samplevideo.utils.resolver.toInfoLists
import kotlinx.coroutines.launch
import java.nio.file.Paths
import kotlin.io.path.fileSize
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.pathString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Information(path: String, coverUri: String?): Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    var info by remember { mutableStateOf<MediaInfo?>(null) }
    LaunchedEffect(Unit) {
        info = MediaResolver().getInfo(path)
    }
    val file = Paths.get(path)
    val fileInfo = FileInfo(
        path = file.pathString,
        fileSize = file.fileSize(),
        lastModifier = file.getLastModifiedTime().toMillis()
    )
    Box {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            BoxWithConstraints() {
                Box(modifier = Modifier.size(maxWidth)) {
                    Cover(coverUri)
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.12f),
                                        MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                )
                            )
                            .fillMaxSize()
                    )
                }
            }
            info?.let { mediaInfo ->
                SelectionContainer {
                    Column {


                        Title(R.string.file_info)
                        fileInfo.info().forEach { item ->
                            InfoRow(item.label, item.value)
                        }

                        val lists = mediaInfo.toInfoLists()

                        Title(R.string.media_info)
                        lists.general.forEach { item ->
                            InfoRow(item.label, item.value)
                        }
                        Title(R.string.media_metadata)
                        lists.metadata.forEach { item ->
                            InfoRow(item.label, item.value)
                        }

                        lists.videos.forEachIndexed { index, items ->
                            Title(R.string.video_tracks)
                            items.forEach { item ->
                                InfoRow(item.label, item.value)
                            }
                        }

                        lists.audios.forEachIndexed { index, items ->
                            Title(R.string.audio_tracks)

                            items.forEach { item ->
                                InfoRow(item.label, item.value)
                            }
                        }

                        lists.subtitles.forEachIndexed { index, items ->
                            Title(R.string.subtitle_tracks)
                            items.forEach { item ->
                                InfoRow(item.label, item.value)
                            }
                        }
                    }

                }
            }
        }
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            navigationIcon = {
                FilledTonalIconButton(onClick = { Navigation3Manager.pop() }) {
                    Icon(
                        painter = painterResource(R.drawable.round_arrow_back_ios_24),
                        contentDescription = stringResource(R.string.back),
                    )
                }
            },
            title = {},
            actions = {
                FilledTonalIconButton(onClick = {
                    scope.launch {
                        info?.let { mediaInfo ->
                            val lists = mediaInfo.toInfoLists()
                            clipboard.setClipEntry(
                                ClipEntry(
                                    ClipData.newPlainText(
                                        path,
                                        """
                                            ${fileInfo.formatString()}
                                            ${lists.formatString()}
                                        """.trimIndent()
                                    )
                                )
                            )
                        }
                    }
                    Toast.makeText(context, "复制成功", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_copy_all_24),
                        contentDescription = stringResource(R.string.copy_all),
                    )
                }
            }
        )
    }
}

@Composable
private fun Title(text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.surfaceVariant)
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.ext.spacing.medium,
                vertical = MaterialTheme.ext.spacing.small
            )
    )
}

@Composable
private fun InfoRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.ext.spacing.medium,
                vertical = MaterialTheme.ext.spacing.small
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {

        Text(text = label, modifier = Modifier.weight(2F), fontSize = 12.sp)
        Text(
            text = value ?: stringResource(R.string.unknow),
            modifier = Modifier
                .weight(8F)
                .padding(start = MaterialTheme.ext.spacing.small)
        )

    }

}