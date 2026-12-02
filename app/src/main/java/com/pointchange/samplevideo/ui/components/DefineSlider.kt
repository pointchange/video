package com.pointchange.samplevideo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.util.toFormatTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefineSlider(modifier: Modifier = Modifier) {
    val positionMs by Player.positionMs.collectAsStateWithLifecycle()
    val interactionSource = remember { MutableInteractionSource() }
    val isDragging by interactionSource.collectIsDraggedAsState()
    var uiPositionMs: Float by remember { mutableFloatStateOf(0f) }
    val labelColor = Color.White
    val currentState by Player.currentState.collectAsStateWithLifecycle()

    Box(modifier=modifier){
        AnimatedVisibility(
            visible = isDragging,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    translationY = -120f
                }
        ) {
            Text(
                text = uiPositionMs.toLong().toFormatTime(),
                style = MaterialTheme.typography.titleLarge,
                color = labelColor,
                modifier = Modifier
                    .background(
                        color = Color.DarkGray,
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(
                        MaterialTheme.ext.spacing.small,
                    )
            )
        }
        Slider(
            value = if (isDragging) uiPositionMs else positionMs.toFloat(),
            onValueChange = {
                uiPositionMs = it
            },
            onValueChangeFinished = {
                Player.seekTo(uiPositionMs.toLong())
            },
            valueRange = 0f..(currentState.duration.toFloat()),
            modifier = Modifier
                .height(32.dp),
            interactionSource = interactionSource,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .offset(y = (-2).dp)
                        .background(
                            color = labelColor,
                            shape = CircleShape
                        )
                )
            },
            track = { state ->
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                ) {
                    val centerY = size.height / 2
                    val r = size.height / 2
                    val fraction = state.coercedValueAsFraction
                    drawRoundRect(
                        color = labelColor.copy(alpha = 0.42f),
                        topLeft = Offset(0f, -centerY),
                        size = size,
                        cornerRadius = CornerRadius(r)
                    )
                    drawRoundRect(
                        color = labelColor.copy(alpha = 0.8f),
                        topLeft = Offset(0f, -centerY),
                        size = Size(
                            width = size.width * fraction,
                            height = size.height
                        ),
                        cornerRadius = CornerRadius(r)
                    )
                }
            }
        )

    }
}

/**
 *    Row(
 *                                 modifier = Modifier.fillMaxWidth(),
 *                                 verticalAlignment = Alignment.CenterVertically,
 *                             ) {
 *                                 Text(
 *                                     text = positionMs.toFormatTime(),
 *                                     modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
 *                                 )
 *                                 Slider(
 *                                     value = if (isDragging) uiPositionMs else positionMs.toFloat(),
 *                                     onValueChange = {
 *                                         uiPositionMs = it
 *                                     },
 *                                     onValueChangeFinished = {
 *                                         Player.seekTo(uiPositionMs.toLong())
 *                                     },
 *                                     valueRange = 0f..(currentState.duration.toFloat()),
 *                                     modifier = Modifier
 *                                         .height(32.dp)
 *                                         .weight(1f),
 *                                     interactionSource = interactionSource,
 *                                     thumb = {
 *                                         Box(
 *                                             modifier = Modifier
 *                                                 .size(16.dp)
 *                                                 .offset(y = (-2).dp)
 *                                                 .background(
 *                                                     color = labelColor,
 *                                                     shape = CircleShape
 *                                                 )
 *                                         )
 *                                     },
 *                                     track = { state ->
 *                                         Canvas(
 *                                             modifier = Modifier
 *                                                 .fillMaxWidth()
 *                                                 .height(4.dp)
 *                                         ) {
 *                                             val centerY = size.height / 2
 *                                             val r = size.height / 2
 *                                             val fraction = state.coercedValueAsFraction
 *                                             drawRoundRect(
 *                                                 color = labelColor.copy(alpha = 0.42f),
 *                                                 topLeft = Offset(0f, -centerY),
 *                                                 size = size,
 *                                                 cornerRadius = CornerRadius(r)
 *                                             )
 *                                             drawRoundRect(
 *                                                 color = labelColor.copy(alpha = 0.8f),
 *                                                 topLeft = Offset(0f, -centerY),
 *                                                 size = Size(
 *                                                     width = size.width * fraction,
 *                                                     height = size.height
 *                                                 ),
 *                                                 cornerRadius = CornerRadius(r)
 *                                             )
 *                                         }
 *                                     }
 *                                 )
 *
 *                                 Text(
 *                                     text = currentState.duration.toFormatTime(),
 *                                     modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
 *                                 )
 *                             }
 *
 *
 */


/**
 * ////with(density) { currentState.subTitleStyle.fontSize.sp.toDp().value } +
 * //                        var fontSize by remember { mutableStateOf(currentState.subTitleStyle.fontSize.toFloat()) }
 * //                        var position by remember { mutableStateOf(currentState.subTitleStyle.position.toFloat()) }
 * //                        CenterSpaceBetweenRow {
 * //                            Row(
 * //                                modifier = Modifier.clickable(onClick = {}),
 * //                                verticalAlignment = Alignment.CenterVertically
 * //                            ) {
 * //                                IconButton(onClick = {}) {
 * //                                    Icon(
 * //                                        painter = painterResource(R.drawable.baseline_arrow_back_24),
 * //                                        contentDescription = null,
 * //                                        tint = labelColor
 * //                                    )
 * //                                }
 * //                                Text(
 * //                                    text = stringResource(R.string.define_subtitle),
 * //                                    color = labelColor,
 * //                                    modifier = Modifier.padding(start = MaterialTheme.ext.spacing.medium)
 * //                                )
 * //                            }
 * //                        }
 * //                        Box(
 * //                            contentAlignment = Alignment.BottomCenter,
 * //                            modifier = Modifier
 * //                                .background(
 * //                                    color = Color.White.copy(alpha = 0.12f),
 * //                                    shape = MaterialTheme.shapes.medium
 * //                                )
 * //                                .fillMaxWidth()
 * //                                .height(200.dp)
 * //                                .padding(MaterialTheme.ext.spacing.medium)
 * //                        ) {
 * //                            Text(
 * //                                text = stringResource(R.string.define_subtitle),
 * //                                fontSize = fontSize.sp,
 * //                                modifier = Modifier.offset(y = -position.dp),
 * //                                color = labelColor
 * //                            )
 * //                        }
 * //                        Column(modifier = Modifier.padding(MaterialTheme.ext.spacing.medium)) {
 * //                            Text(text = "字体大小", color = labelColor)
 * //                            Slider(value = fontSize, valueRange = 12f..48f, onValueChange = {
 * //                                fontSize = it
 * //                            })
 * //                            Text(text = "字体垂直位置", color = labelColor)
 * //                            Slider(value = position, valueRange = 50f..200f, onValueChange = {
 * //                                position = it
 * //                            })
 * //                        }
 * //                        Button(onClick = {
 * //                            Player.setSubtitleStyle(
 * //                                subTitleStyle = SubTitleStyle(
 * //                                    fontSize = fontSize.toInt(),
 * //                                    position = position.toInt()
 * //                                )
 * //                            )
 * //                        }) {
 * //                            Text(text = "确认")
 * //                        }
 *
 *
 */



//    if (!isLandscape) {
//        if (sheetState != SheetState.NULL) {
//            fun close() {
//                sheetState = SheetState.NULL
//            }
//            PlayerBottomSheet(onDismissRequest = { close() }) {
//                when (sheetState) {
//                    SheetState.SCALE -> {
//                        ColumnSheet {
//                            TitleTrailing(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(horizontal = MaterialTheme.ext.spacing.small)
//                            ) {
//                                Text(text = stringResource(R.string.scale), color = Color.White)
//                                IconButton(onClick = { sheetState = SheetState.NULL }) {
//                                    Icon(
//                                        painterResource(R.drawable.baseline_close_24),
//                                        contentDescription = stringResource(R.string.close),
//                                        tint = Color.White
//                                    )
//                                }
//                            }
//                            val spacing = MaterialTheme.ext.spacing.small
//                            FlexBox(
//                                modifier = Modifier.padding(MaterialTheme.ext.spacing.small),
//                                config = {
//                                    wrap(FlexWrap.Wrap)
//                                    gap(spacing)
//                                }
//                            ) {
//                                VideoAspectMode.entries.forEach { videoAspectMode ->
//                                    Text(
//                                        text = stringResource(videoAspectMode.title),
//                                        color = Color.White,
//                                        modifier = Modifier
//                                            .clickable {
//                                                Player.setSpectMode(videoAspectMode)
//                                            }
//                                            .background(
//                                                color = if (currentUIState.videoAspectMode == videoAspectMode) Color.Gray else Color.White.copy(
//                                                    0.12f
//                                                ),
//                                                shape = MaterialTheme.shapes.medium
//                                            )
//                                            .padding(
//                                                horizontal = MaterialTheme.ext.spacing.medium,
//                                                vertical = MaterialTheme.ext.spacing.small
//                                            )
//
//                                    )
//                                }
//                            }
//                        }
//                    }
//
//                    SheetState.AUDIO_TRACK -> {
//                        ColumnSheet {
//                            TrackSelection(
//                                trackTitle = stringResource(R.string.select_audio),
//                                trackDisabled = stringResource(R.string.muted),
//                                defaultDescription = { "轨道：${it + 1}" },
//                                currentTrackId = currentState.audioTrackId,
//                                tracks = Player.getAudioTrackList(),
//                                onBack = { close() },
//                                onClick = { id -> Player.setAudioTrack(id) }
//                            )
//                        }
//                    }
//
//                    SheetState.SUBTITLE_TRACK -> {
//                        Column {
//                            if (Player.getSubTitleTrackList().isNotEmpty()) {
//                                ListItem(
//                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
//                                    modifier = Modifier.clickable {
//                                        secondSheetState = SecondSheetState.ASYNC_SUBTITLE
//                                        close()
//                                    },
//                                    headlineContent = {
//                                        Text(
//                                            text = stringResource(R.string.delay_subtitle),
//                                        )
//                                    },
//                                    trailingContent = {
//                                        Icon(
//                                            painter = painterResource(R.drawable.round_navigate_next_24),
//                                            contentDescription = null
//                                        )
//                                    }
//                                )
//                            }
//                            HorizontalDivider(color = labelColor)
//                            TrackSelection(
//                                titleEndContent = {
//                                    OutlinedButton(onClick = {
//                                        secondSheetState = SecondSheetState.FINE_SUBTITLE
//                                        sheetState = SheetState.NULL
//                                    }) {
//                                        Text(
//                                            text = stringResource(R.string.external_subtitle),
//                                        )
//                                    }
////                                    Row(
////                                        modifier = Modifier.clickable {
////                                            secondSheetState = SecondSheetState.DEFINE_SUBTITLE
////                                            sheetState = SheetState.NULL
////                                        },
////                                        verticalAlignment = Alignment.CenterVertically
////                                    ) {
////                                        Text(
////                                            text = stringResource(R.string.define_subtitle),
////                                            modifier = Modifier.padding(end = MaterialTheme.ext.spacing.medium),
////                                            color = labelColor
////                                        )
////                                        IconButton(onClick = {
////                                            secondSheetState = SecondSheetState.DEFINE_SUBTITLE
////                                            sheetState = SheetState.NULL
////                                        }) {
////                                            Icon(
////                                                painter = painterResource(R.drawable.round_format_color_text_24),
////                                                contentDescription = null,
////                                                tint = labelColor
////                                            )
////                                        }
////                                    }
//                                },
//                                trackTitle = stringResource(R.string.select_subtitle),
//                                trackDisabled = stringResource(R.string.disabled_subtitle),
//                                defaultDescription = { "字幕：${it + 1}" },
//                                currentTrackId = currentState.subTitleId,
//                                tracks = Player.getSubTitleTrackList(),
//                                onBack = { close() },
//                            ) { id -> Player.setSubtitleTrack(id) }
//                        }
//                    }
//
//                    SheetState.MORE -> {
//                        val list = listOf(
//                            DataContainer(
//                                R.string.speed,
//                                R.drawable.round_1x_mobiledata_24
//                            ) {
//                                close()
//                                secondSheetState = SecondSheetState.SPEED
//                            },
//                            DataContainer(
//                                R.string.timer,
//                                R.drawable.baseline_access_alarm_24
//                            ) {
//                                close()
//                                secondSheetState = SecondSheetState.TIMER
//                            },
//                        )
//                        VideoMore(list = list)
//                    }
//
//                    SheetState.PLAYLIST -> {
//                        LeaderTrailList(
//                            list = PlayList.list,
//                            trailing = {
//                                IconButton(onClick = {
//                                    if (it.path == currentState.path) {
//                                        if (PlayList.list.size == 1) {
//                                            Player.stop()
//                                            Navigation3Manager.pop()
//                                        } else {
//                                            Player.next()
//                                        }
//                                    }
//                                    PlayList.remove(it)
//                                }) {
//                                    Icon(
//                                        painterResource(R.drawable.baseline_close_24),
//                                        contentDescription = stringResource(R.string.close),
//                                    )
//                                }
//                            }
//                        )
//                    }
//
//                    else -> {}
//                }
//            }
//        }
//        if (secondSheetState != SecondSheetState.NULL) {
//            val close: () -> Unit = {
//                secondSheetState = SecondSheetState.NULL
//            }
//            PlayerBottomSheet(onDismissRequest = close) {
//                when (secondSheetState) {
//                    SecondSheetState.DEFINE_SUBTITLE -> {
//////with(density) { currentState.subTitleStyle.fontSize.sp.toDp().value } +
////                        var fontSize by remember { mutableStateOf(currentState.subTitleStyle.fontSize.toFloat()) }
////                        var position by remember { mutableStateOf(currentState.subTitleStyle.position.toFloat()) }
////                        CenterSpaceBetweenRow {
////                            Row(
////                                modifier = Modifier.clickable(onClick = {}),
////                                verticalAlignment = Alignment.CenterVertically
////                            ) {
////                                IconButton(onClick = {}) {
////                                    Icon(
////                                        painter = painterResource(R.drawable.baseline_arrow_back_24),
////                                        contentDescription = null,
////                                        tint = labelColor
////                                    )
////                                }
////                                Text(
////                                    text = stringResource(R.string.define_subtitle),
////                                    color = labelColor,
////                                    modifier = Modifier.padding(start = MaterialTheme.ext.spacing.medium)
////                                )
////                            }
////                        }
////                        Box(
////                            contentAlignment = Alignment.BottomCenter,
////                            modifier = Modifier
////                                .background(
////                                    color = Color.White.copy(alpha = 0.12f),
////                                    shape = MaterialTheme.shapes.medium
////                                )
////                                .fillMaxWidth()
////                                .height(200.dp)
////                                .padding(MaterialTheme.ext.spacing.medium)
////                        ) {
////                            Text(
////                                text = stringResource(R.string.define_subtitle),
////                                fontSize = fontSize.sp,
////                                modifier = Modifier.offset(y = -position.dp),
////                                color = labelColor
////                            )
////                        }
////                        Column(modifier = Modifier.padding(MaterialTheme.ext.spacing.medium)) {
////                            Text(text = "字体大小", color = labelColor)
////                            Slider(value = fontSize, valueRange = 12f..48f, onValueChange = {
////                                fontSize = it
////                            })
////                            Text(text = "字体垂直位置", color = labelColor)
////                            Slider(value = position, valueRange = 50f..200f, onValueChange = {
////                                position = it
////                            })
////                        }
////                        Button(onClick = {
////                            Player.setSubtitleStyle(
////                                subTitleStyle = SubTitleStyle(
////                                    fontSize = fontSize.toInt(),
////                                    position = position.toInt()
////                                )
////                            )
////                        }) {
////                            Text(text = "确认")
////                        }
//                    }
//
//                    SecondSheetState.FINE_SUBTITLE -> {
//                        if (currentState.isPlaying) {
//                            Player.pause()
//                        }
//                        OpenFolder(
//                            onSelected = {
//                                Player.handleAddSlave(it)
//                            },
//                            onClose = close
//                        )
//                    }
//
//                    SecondSheetState.ASYNC_SUBTITLE -> {
//
//                        ListItem(
//                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
//                            headlineContent = {},
//                            trailingContent = {
//                                IconButton(onClick = close) {
//                                    Icon(
//                                        painterResource(R.drawable.baseline_close_24),
//                                        contentDescription = stringResource(R.string.close),
//                                    )
//                                }
//                            })
//                        Row(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(MaterialTheme.ext.spacing.medium),
//                            horizontalArrangement = Arrangement.SpaceEvenly,
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
////                            var value by remember { mutableStateOf("0.0") }
//                            val value = currentState.syncSubtitle
//                            IconButton(onClick = {
//                                Player.setCurrentSyncSubtitle(
//                                    "${
//                                        BigDecimal(value).minus(
//                                            BigDecimal(
//                                                "0.1"
//                                            )
//                                        )
//                                    }"
//                                )
//                            }) {
//                                Icon(
//                                    painter = painterResource(R.drawable.round_remove_24),
//                                    contentDescription = stringResource(R.string.crease),
//                                )
//                            }
//
//                            TextField(
//                                value = value,
//                                onValueChange = { text ->
//                                    val regex = Regex("^-?(\\d+(\\.\\d*)?|\\.\\d+)$")
//                                    val cleaned =
//                                        text.filter { it.isDigit() || it == '.' || it == '-' }
//                                    if (regex.matches(cleaned)) {
//                                        Player.setCurrentSyncSubtitle(cleaned)
//                                        val ms = (cleaned.toFloat() * 1_000_000.0).seconds.toLong(
//                                            DurationUnit.MICROSECONDS
//                                        )
//                                        Player.syncSubTitle(ms)
//                                    }
//                                },
//                                suffix = {
//                                    Text(text = "秒（ s ）")
//                                },
//                                colors = TextFieldDefaults.colors(
//                                    focusedContainerColor = labelColor.copy(alpha = 0.24f),
//                                    unfocusedContainerColor = labelColor.copy(alpha = 0.12f),
//                                    focusedTextColor = labelColor,
//                                    unfocusedTextColor = labelColor
//                                ),
//                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                                singleLine = true
//                            )
//                            IconButton(onClick = {
//                                Player.setCurrentSyncSubtitle("${BigDecimal(value).add(BigDecimal("0.1"))}")
//                            }) {
//                                Icon(
//                                    painter = painterResource(R.drawable.round_add_24),
//                                    contentDescription = stringResource(R.string.crease),
//                                )
//                            }
//                        }
//
//                    }
//
//                    SecondSheetState.SPEED -> {
//                        Speed(onClose = close)
//
//                    }
//
//                    SecondSheetState.TIMER -> {
//                        Timer(onClose = close)
//                    }
//
//
//                    else -> {}
//                }
//            }
//        }
//    }