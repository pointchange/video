package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pointchange.samplevideo.ui.theme.ext

@Composable
fun IconTextRow(
    headlineContent: @Composable () -> Unit,
    leadingContent: @Composable (() -> Unit)? = null,
    onClick: () -> Unit
): Unit {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy( MaterialTheme.ext.spacing.medium),
        modifier = Modifier
            .clickable(onClick = onClick)
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.ext.spacing.medium,
                vertical = MaterialTheme.ext.spacing.small
            )
    ) {
        leadingContent?.let { it() }
        headlineContent()
    }
}