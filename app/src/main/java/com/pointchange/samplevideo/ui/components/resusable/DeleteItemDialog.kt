package com.pointchange.samplevideo.ui.components.resusable

import android.icu.text.CaseMap
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.player.Player

@Composable
fun DeleteItemDialog(
    @StringRes title: Int,
    @StringRes text: Int,
    onConfirm: (realDelete: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var realDelete by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onBack,
        title = {
            Text(text = stringResource(title))
        },
        text = {
            Column {
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    headlineContent = {
                        Text(text = stringResource(text))
                    }
                )
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    leadingContent = {
                        Checkbox(checked = realDelete, onCheckedChange = { realDelete = it })
                    },
                    headlineContent = {
                        Text(text = stringResource(R.string.delete_real))
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(realDelete)
                onBack()
            }) { Text(text = stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = {
                onBack()
            }) { Text(text = stringResource(R.string.cancel)) }
        }
    )
}