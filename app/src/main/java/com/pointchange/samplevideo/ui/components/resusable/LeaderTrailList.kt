package com.pointchange.samplevideo.ui.components.resusable

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.util.toFormatTime

@Composable
fun LeaderTrailList(
    modifier: Modifier = Modifier,
    list: List<VideoEntity>,
    itemsOnClick: (item: VideoEntity, index: Int) -> Unit,
    trailing: @Composable (item: VideoEntity) -> Unit,
    isActive: Boolean = false
) {
    val currentState by Player.currentState.collectAsStateWithLifecycle()
    val textAndIconColor = LocalTextStyle.current.color
    val firstPlay by Player.firstPlay.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val itemModifier: (path: String) -> Modifier = {
        if (isActive) {
            if (currentState.path == it) {
                Modifier.background(color = textAndIconColor.copy(alpha = 0.12f))
            } else {
                Modifier
            }

        } else {
            Modifier
        }
    }
    LazyColumn(modifier = modifier) {
        item {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = {
                    Text(text = "${list.size} 个视频")
                })
        }
        items(count = list.size) { index ->
            val item = list[index]
            Row(
                modifier = Modifier
                    .then(itemModifier(item.path))
                    .clickable {
                        if (firstPlay) {
                            Toast.makeText(context, "正在初始化，耐心等待...", Toast.LENGTH_SHORT)
                                .show()
                            return@clickable
                        }
                        itemsOnClick(item, index)
                    }
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(
                        vertical = MaterialTheme.ext.spacing.small,
                        horizontal = MaterialTheme.ext.spacing.medium
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(100.dp)) {
                    Cover(item.coverUri)
                }
                if (Color.Unspecified == textAndIconColor) {
                    TitleSubTitle(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(start = MaterialTheme.ext.spacing.medium),
                        title = item.name,
                        subTitle = item.duration.toFormatTime(),
                    )
                } else {
                    TitleSubTitle(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(start = MaterialTheme.ext.spacing.medium),
                        title = item.name,
                        subTitle = item.duration.toFormatTime(),
                        textRow1Color = textAndIconColor,
                        textRow2Color = textAndIconColor
                    )
                }

                trailing(item)
            }
        }
    }
}