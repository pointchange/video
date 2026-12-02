package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.util.toFormatTime

@Composable
fun TitleSubTitle(modifier: Modifier = Modifier, title: String, subTitle: String) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = MaterialTheme.colorScheme.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text(
            text = subTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TitleSubTitle(
    modifier: Modifier = Modifier,
    title: String,
    subTitle: String,
    textRow1Color: Color = MaterialTheme.colorScheme.onSurface,
    textRow2Color: Color =MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = textRow1Color)
        Text(
            text = subTitle,
            style = MaterialTheme.typography.labelMedium,
            color = textRow2Color
        )
    }
}