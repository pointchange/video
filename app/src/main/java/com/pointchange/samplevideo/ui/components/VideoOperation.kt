package com.pointchange.samplevideo.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.CurrentState
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.player.CurrentUIState
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.player.VideoAspectMode
import com.pointchange.samplevideo.ui.components.resusable.ColumnSheet
import com.pointchange.samplevideo.ui.components.resusable.LeaderTrailList
import com.pointchange.samplevideo.ui.components.resusable.PlayerBottomSheet
import com.pointchange.samplevideo.ui.components.resusable.TitleTrailing
import com.pointchange.samplevideo.ui.components.resusable.TrackSelection
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.ui.view.SecondSheetState
import com.pointchange.samplevideo.ui.view.SheetState
import com.pointchange.samplevideo.utils.DataContainer
import java.math.BigDecimal
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit


@Composable
fun SheetStateOperation(
    sheetState: SheetState,
    onCloseSheetState: () -> Unit,
    currentUIState: CurrentUIState,
    currentState: CurrentState,
    onChangeSecondSheetState: SecondSheetState.() -> Unit
) {
    val labelColor = LocalTextStyle.current.color

    when (sheetState) {
        SheetState.SCALE -> {
            Column {
                TitleTrailing(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.ext.spacing.small)
                ) {
                    Text(text = stringResource(R.string.scale), color = Color.White)
                    IconButton(onClick = onCloseSheetState) {
                        Icon(
                            painterResource(R.drawable.baseline_close_24),
                            contentDescription = stringResource(R.string.close),
                            tint = Color.White
                        )
                    }
                }
                val spacing = MaterialTheme.ext.spacing.small
                FlexBox(
                    modifier = Modifier.padding(MaterialTheme.ext.spacing.small),
                    config = {
                        wrap(FlexWrap.Wrap)
                        gap(spacing)
                    }
                ) {
                    VideoAspectMode.entries.forEach { videoAspectMode ->
                        Text(
                            text = stringResource(videoAspectMode.title),
                            color = Color.White,
                            modifier = Modifier
                                .clickable {
                                    Player.setSpectMode(videoAspectMode)
                                }
                                .background(
                                    color = if (currentUIState.videoAspectMode == videoAspectMode) Color.Gray else Color.White.copy(
                                        0.12f
                                    ),
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(
                                    horizontal = MaterialTheme.ext.spacing.medium,
                                    vertical = MaterialTheme.ext.spacing.small
                                )

                        )
                    }
                }
            }
        }

        SheetState.AUDIO_TRACK -> {

            TrackSelection(
                trackTitle = stringResource(R.string.select_audio),
                trackDisabled = stringResource(R.string.muted),
                defaultDescription = { "轨道：${it + 1}" },
                currentTrackId = currentState.audioTrackId,
                tracks = Player.getAudioTrackList(),
                onBack = onCloseSheetState,
                onClick = { id -> Player.setAudioTrack(id) }
            )
        }

        SheetState.SUBTITLE_TRACK -> {
            Column {
                if (Player.getSubTitleTrackList().isNotEmpty()) {
                    ListItem(
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable {
                            SecondSheetState.ASYNC_SUBTITLE.onChangeSecondSheetState()
                            onCloseSheetState()
                        },
                        headlineContent = {
                            Text(
                                text = stringResource(R.string.delay_subtitle),
                            )
                        },
                        trailingContent = {
                            Icon(
                                painter = painterResource(R.drawable.round_navigate_next_24),
                                contentDescription = null
                            )
                        }
                    )
                }
                HorizontalDivider(color = labelColor)
                TrackSelection(
                    titleEndContent = {
                        OutlinedButton(onClick = {
                            SecondSheetState.FINE_SUBTITLE.onChangeSecondSheetState()
                            onCloseSheetState()
                        }) {
                            Text(
                                text = stringResource(R.string.external_subtitle),
                            )
                        }
                    },
                    trackTitle = stringResource(R.string.select_subtitle),
                    trackDisabled = stringResource(R.string.disabled_subtitle),
                    defaultDescription = { "字幕：${it + 1}" },
                    currentTrackId = currentState.subTitleId,
                    tracks = Player.getSubTitleTrackList(),
                    onBack = onCloseSheetState,
                ) { id -> Player.setSubtitleTrack(id) }
            }
        }

        SheetState.MORE -> {
            val list = listOf(
                DataContainer(
                    R.string.speed,
                    R.drawable.round_1x_mobiledata_24
                ) {
                    onCloseSheetState()
                    SecondSheetState.SPEED.onChangeSecondSheetState()

                },
                DataContainer(
                    R.string.timer,
                    R.drawable.baseline_access_alarm_24
                ) {
                    onCloseSheetState()
                    SecondSheetState.TIMER.onChangeSecondSheetState()
                },
            )
            VideoMore(list = list)
        }

        SheetState.PLAYLIST -> {
            LeaderTrailList(
                isActive = true,
                list = PlayList.list,
                itemsOnClick = { item, index ->
                    Player.stop()
                    Player.prepare(item, index)
                    Player.play()
//                    onCloseSheetState()
                },
                trailing = {
                    IconButton(onClick = {
                        if (it.path == currentState.path) {
                            if (PlayList.list.size == 1) {
                                Player.stop()
                                Navigation3Manager.pop()
                            } else {
                                Player.next()
                            }
                        }
                        PlayList.remove(it)
                    }) {
                        Icon(
                            painterResource(R.drawable.baseline_close_24),
                            contentDescription = stringResource(R.string.close),
                        )
                    }
                }
            )
        }

        else -> {}
    }
}

@Composable
fun SecondSheetStateOperation(
    currentState: CurrentState,
    secondSheetState: SecondSheetState,
    onCloseSecondSheetState: () -> Unit,
) {
    val labelColor = LocalTextStyle.current.color

    when (secondSheetState) {
        SecondSheetState.DEFINE_SUBTITLE -> {

        }

        SecondSheetState.FINE_SUBTITLE -> {
            if (currentState.isPlaying) {
                Player.pause()
            }
            OpenFolder(
                onSelected = {
                    Player.handleAddSlave(it)
                },
                onClose = onCloseSecondSheetState
            )
        }

        SecondSheetState.ASYNC_SUBTITLE -> {

            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = {},
                trailingContent = {
                    IconButton(onClick = onCloseSecondSheetState) {
                        Icon(
                            painterResource(R.drawable.baseline_close_24),
                            contentDescription = stringResource(R.string.close),
                        )
                    }
                })
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.ext.spacing.medium),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
//                            var value by remember { mutableStateOf("0.0") }
                val value = currentState.syncSubtitle
                IconButton(onClick = {
                    Player.setCurrentSyncSubtitle(
                        "${
                            BigDecimal(value).minus(
                                BigDecimal(
                                    "0.1"
                                )
                            )
                        }"
                    )
                }) {
                    Icon(
                        painter = painterResource(R.drawable.round_remove_24),
                        contentDescription = stringResource(R.string.crease),
                    )
                }

                TextField(
                    value = value,
                    onValueChange = { text ->
                        val regex = Regex("^-?(\\d+(\\.\\d*)?|\\.\\d+)$")
                        val cleaned =
                            text.filter { it.isDigit() || it == '.' || it == '-' }
                        if (regex.matches(cleaned)) {
                            Player.setCurrentSyncSubtitle(cleaned)
                            val ms = (cleaned.toFloat() * 1_000_000.0).seconds.toLong(
                                DurationUnit.MICROSECONDS
                            )
                            Player.syncSubTitle(ms)
                        }
                    },
                    suffix = {
                        Text(text = "秒（ s ）")
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = labelColor.copy(alpha = 0.24f),
                        unfocusedContainerColor = labelColor.copy(alpha = 0.12f),
                        focusedTextColor = labelColor,
                        unfocusedTextColor = labelColor
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                IconButton(onClick = {
                    Player.setCurrentSyncSubtitle("${BigDecimal(value).add(BigDecimal("0.1"))}")
                }) {
                    Icon(
                        painter = painterResource(R.drawable.round_add_24),
                        contentDescription = stringResource(R.string.crease),
                    )
                }
            }

        }

        SecondSheetState.SPEED -> {
            Speed(onClose = onCloseSecondSheetState)

        }

        SecondSheetState.TIMER -> {
            Timer(onClose = onCloseSecondSheetState)
        }


        else -> {}
    }
}

