package com.pointchange.samplevideo.ui.view

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.datastore.DataStoreProvider
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.FilterFolder
import com.pointchange.samplevideo.ui.components.FormatOperation
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.VIDEO_EXTENSIONS
import com.pointchange.samplevideo.utils.resolver.MediaResolver
import com.pointchange.samplevideo.utils.san.Scanner
import com.pointchange.samplevideo.utils.san.ScanningState
import com.pointchange.samplevideo.utils.util.ButtonContainer
import kotlinx.coroutines.flow.first


private enum class ScanBottomSheetState {
    NULL,
    FORMAT,
    FILTER_FOLDER
}

private enum class ScanBottomSheetStateSecond {
    NULL,
    FILTER_FOLDER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanPage() {
    val scanState by Scanner.scanState.collectAsStateWithLifecycle()
    val scanProgress by Scanner.scanProgress.collectAsStateWithLifecycle()
    val formatList = remember { scanState.extensions.toMutableStateList() }
    LaunchedEffect(Unit) {
        val formats = DataStoreProvider.INSTANCE.getVideoFormats().first()
        Scanner.setScanExtensions(formats)
    }
    var scanBottomSheetState by remember { mutableStateOf(ScanBottomSheetState.NULL) }
    var scanBottomSheetStateSecond by remember { mutableStateOf(ScanBottomSheetStateSecond.NULL) }
    val sheets = listOf(
        Triple(R.string.support_format, R.string.format_tip) {
            scanBottomSheetState = ScanBottomSheetState.FORMAT
        },
        Triple(R.string.filter_folder, R.string.filter_folder_tip) {
            scanBottomSheetState = ScanBottomSheetState.FILTER_FOLDER
        },
    )
    val context = LocalContext.current
    val firstPlay by Player.firstPlay.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    BackButton {
                        Scanner.cancelScan()
                        Scanner.clear()
                        Navigation3Manager.pop()
                    }
                },
                title = {
                    val text = when (scanState.state) {
                        ScanningState.PREPARE -> "准备..."
                        ScanningState.SCANNING -> "扫描..."
                        ScanningState.END -> "扫描结束..."
                        ScanningState.PARSE -> "解析..."
                        ScanningState.FINISH -> "完成..."
                        ScanningState.ERROR -> "出错"
                    }
                    Text(text = text)
                }
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = Color.Transparent) {
                val buttonContainer = when (scanState.state) {
                    ScanningState.PREPARE -> ButtonContainer(
                        text = R.string.scan_start,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Scanner.startScan()
                        Scanner.save(formatList)
                    }

                    ScanningState.SCANNING,
                    ScanningState.END,
                    ScanningState.PARSE -> ButtonContainer(
                        text = R.string.cancel,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        onContainerColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        Scanner.cancelScan()
                        Scanner.clear()
                    }

                    ScanningState.FINISH -> ButtonContainer(
                        text = R.string.save_exit,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Player.save(scanState.result)
                        Scanner.clear()
                        Navigation3Manager.pop()
                    }

                    ScanningState.ERROR -> ButtonContainer(
                        text = R.string.cancel,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        onContainerColor = MaterialTheme.colorScheme.onErrorContainer
                    ) {
                        Scanner.cancelScan()
                        Scanner.clear()
                        Navigation3Manager.pop()
                    }
                }
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = buttonContainer.containerColor),
                    onClick = buttonContainer.onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.ext.spacing.medium)
                ) {
                    Text(
                        text = stringResource(buttonContainer.text),
                        color = buttonContainer.onContainerColor
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            sheets.forEach { (text, supportText, onClick) ->
                ListItem(
                    modifier = Modifier.clickable(onClick = onClick),
                    colors = ListItemDefaults.colors(Color.Transparent),
                    headlineContent = { Text(text = stringResource(text)) },
                    supportingContent = {
                        Text(
                            text = stringResource(supportText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.outline
                        )
                    },
                    trailingContent = {
                        Icon(
                            painter = painterResource(R.drawable.round_navigate_next_24),
                            contentDescription = null
                        )
                    })
            }
            if (scanState.state != ScanningState.PREPARE) {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "发现视频：")
                            AnimatedContent(
                                targetState = scanProgress.count,
                                label = "CounterAnimation",
                                // 自定义过渡动画：新数字从下方滑入+淡入，旧数字向上方滑出+淡出
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        // 数字变大：新值从下往上，旧值从上往下
                                        slideInVertically { height -> height } + fadeIn() togetherWith
                                                slideOutVertically { height -> -height } + fadeOut()
                                    } else {
                                        // 数字变小：新值从上往下，旧值从下往上
                                        slideInVertically { height -> -height } + fadeIn() togetherWith
                                                slideOutVertically { height -> height } + fadeOut()
                                    }.using(
                                        // 禁用大小变换动画，避免文字宽度变化导致布局抖动
                                        SizeTransform(clip = false)
                                    )
                                }
                            ) {
                                Text(text = "$it")
                            }
                        }
                    }
                )
                if (scanState.state != ScanningState.FINISH) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                LazyColumn {
                    if (scanState.state == ScanningState.END || scanState.state == ScanningState.SCANNING || scanState.state == ScanningState.PARSE) {
                        items(scanState.result, key = { item -> item }) { item ->
                            PathItem(item = item, modifier = Modifier.animateItem())
                        }
                    }

                    if (scanState.state == ScanningState.FINISH) {
                        items(
                            items = scanProgress.parsedResult,
                            key = { item -> item.path }) { item ->
                            PathItem(
                                item = item.path, modifier = Modifier
                                    .clickable {
                                        if (firstPlay) {
                                            Toast.makeText(context, "正在初始化，耐心等待...", Toast.LENGTH_SHORT)
                                                .show()
                                            return@clickable
                                        }
                                        Player.justPlay(item.path)
                                        PlayList.clearAndAddAll(scanProgress.parsedResult)
                                        Navigation3Manager.navigate(Route.PlayerScreen)
                                    }
                                    .animateItem())

                        }
                    }
                }
            }
        }
    }
    if (scanBottomSheetState != ScanBottomSheetState.NULL) {
        fun back() {
            scanBottomSheetState = ScanBottomSheetState.NULL
        }
        ModalBottomSheet(onDismissRequest = { back() }) {
            when (scanBottomSheetState) {
                ScanBottomSheetState.NULL -> {}
                ScanBottomSheetState.FORMAT -> FormatOperation(
                    list = formatList,
                    onAdd = { formatList.add(it) },
                    onRecover = {
                        formatList.clear()
                        formatList.addAll(VIDEO_EXTENSIONS)
                    },
                    onRemove = {
                        formatList.removeAt(it)
                    }
                )

                ScanBottomSheetState.FILTER_FOLDER -> {
                    if (scanState.excludeFolderList.isEmpty()) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                scanBottomSheetState = ScanBottomSheetState.NULL
                                scanBottomSheetStateSecond =
                                    ScanBottomSheetStateSecond.FILTER_FOLDER
                            },
                            headlineContent = {
                                Text(
                                    text = stringResource(R.string.empty),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                )
                            },
                            trailingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.round_navigate_next_24),
                                    contentDescription = null
                                )
                            }
                        )
                        return@ModalBottomSheet
                    }
                    scanState.excludeFolderList.forEach { path ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = MaterialTheme.ext.spacing.medium,
                                    vertical = MaterialTheme.ext.spacing.small
                                )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.baseline_folder_24),
                                contentDescription = stringResource(R.string.folder),
                            )
                            Text(
                                text = path,
                                modifier = Modifier.padding(start = MaterialTheme.ext.spacing.medium),
                            )
                        }
                    }
                }
            }
        }
    }

    if (scanBottomSheetStateSecond != ScanBottomSheetStateSecond.NULL) {
        fun back() {
            scanBottomSheetStateSecond = ScanBottomSheetStateSecond.NULL
        }
        ModalBottomSheet(onDismissRequest = { back() }) {
            when (scanBottomSheetStateSecond) {
                ScanBottomSheetStateSecond.NULL -> {}
                ScanBottomSheetStateSecond.FILTER_FOLDER -> {
                    FilterFolder {
                        back()
                        scanBottomSheetState = ScanBottomSheetState.FILTER_FOLDER
                    }
                }
            }
        }
    }
}

@Composable
private fun PathItem(item: String, modifier: Modifier = Modifier) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = modifier,
        headlineContent = { Text(text = item) }
    )
}