package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R

@Composable
fun EmptyText(modifier: Modifier = Modifier) {
    ColumnMaxSizeCenter(modifier = modifier) {
        Text(
            text = stringResource(R.string.empty),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.outline
        )
    }
}