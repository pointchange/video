package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pointchange.samplevideo.database.queue.PlaylistUI
import com.pointchange.samplevideo.ui.theme.ext

@Composable
fun LeaderContentTailItem(
    item: PlaylistUI,
    coverType: CoverType = CoverType.VIDEO,
    tailing: @Composable () -> Unit = {},
    onClick: () -> Unit = {}
): Unit {
    Row(
        modifier = Modifier
            .clickable { onClick() }
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.ext.spacing.medium,
                vertical = MaterialTheme.ext.spacing.small
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(60.dp)) {
            Cover(path = item.coverUri, coverType)
        }

        TitleSubTitle(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = MaterialTheme.ext.spacing.small),
            title = item.name,
            subTitle ="${item.count} " + "个视频" ,
        )
        tailing()
    }
}