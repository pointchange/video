package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R

@Composable
fun MoreButton(onClick:()-> Unit={}) {
    IconButton(onClick = onClick) {
        Icon(
            painterResource(R.drawable.baseline_more_vert_24),
            contentDescription = stringResource(R.string.more),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
        )
    }
}