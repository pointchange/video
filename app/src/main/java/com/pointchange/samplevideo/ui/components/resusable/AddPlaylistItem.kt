package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.clickable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R

@Composable
fun AddPlaylistItem(text: String, onClick: (selected: Boolean) -> Unit = {}): Unit {
    var allChecked by remember { mutableStateOf(false) }
    ListItem(
        modifier = Modifier.clickable {
            allChecked = !allChecked
            onClick(allChecked)
        },
        headlineContent = {
            Text(text = text)
        },
        trailingContent = {
            Checkbox(
                checked = allChecked,
                onCheckedChange = null
            )
        }
    )
}