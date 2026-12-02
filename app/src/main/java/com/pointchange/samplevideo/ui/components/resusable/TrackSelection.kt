package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.resolver.TrackInfo

@Composable
fun TrackSelection(
    trackTitle: String,
    titleEndContent: @Composable () -> Unit = {},
    trackDisabled: String,
    defaultDescription: (index: Int) -> String,
    currentTrackId: Int,
//    trackInfos: List<TrackInfo>,
    tracks: Map<Int, String>,
    onBack: () -> Unit,
    onClick: (trackId: Int) -> Unit
) {
    val labelColor = Color.White
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            CenterSpaceBetweenRow {
                Row(
                    modifier = Modifier.clickable(onClick = onBack),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_arrow_back_24),
                            contentDescription = null,
                            tint = labelColor
                        )
                    }
                    Text(
                        text = trackTitle,
                        color = labelColor,
                        modifier = Modifier.padding(start = MaterialTheme.ext.spacing.medium)
                    )
                }
                titleEndContent()
            }
        }
        if (tracks.isEmpty()) {
            item {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onClick(-1) },
                    leadingContent = {
                        RadioButton(
                            selected = currentTrackId == -1,
                            onClick = null
                        )
                    },
                    headlineContent = {
                        Text(
                            text = trackDisabled,
                            color = labelColor
                        )
                    })
            }
            return@LazyColumn
        }
        items(items = tracks.entries.toList(), key = {it.key}) { (id, text) ->
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { onClick(id) },
                leadingContent = {
                    RadioButton(
                        selected = currentTrackId == id,
                        onClick = null
                    )
                },
                headlineContent = {
                    Text(
                        text = text,
                        color = labelColor
                    )
                }
            )
        }

//    ListItem(
//        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
//        modifier = Modifier.clickable { onClick(-1) },
//        leadingContent = {
//            RadioButton(
//                selected = currentTrackId == -1,
//                onClick = null
//            )
//        },
//        headlineContent = {
//            Text(
//                text = trackDisabled,
//                color = labelColor
//            )
//        })

//        tracks.forEach { (id, text) ->
////        val label = formatAudioTrackText(
////            track.description,
////            track.language
////        ) ?: defaultDescription(index)
//
//            ListItem(
//                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
//                modifier = Modifier.clickable { onClick(id) },
//                leadingContent = {
//                    RadioButton(
//                        selected = currentTrackId == id,
//                        onClick = null
//                    )
//                },
//                headlineContent = {
//                    Text(
//                        text = text,
//                        color = labelColor
//                    )
//                })
//        }
    }
}

private fun formatAudioTrackText(
    description: String?,
    language: String?,
): String? {
    return when {
        description != null && language != null -> "%s - %s".format(description, language)
        description == null && language != null -> "%s - %s".format("未知", language)
        description != null && language == null -> "%s - %s".format(description, "未知")
        else -> null
    }
}