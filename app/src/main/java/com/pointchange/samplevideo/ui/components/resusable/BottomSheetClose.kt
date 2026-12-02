package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.theme.ext

@Composable
fun BottomSheetClose(text: String,  onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.ext.spacing.medium,
                vertical = MaterialTheme.ext.spacing.small,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = text)
        IconButton(onClick = onClose) {
            Icon(
                painter = painterResource(R.drawable.baseline_close_24),
                contentDescription = stringResource(R.string.close)
            )
        }
    }
}