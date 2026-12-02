package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R

@Composable
fun TitleDetailTextFieldDialog(
    title: String,
    detail:String,
    onConfirm: (newValue: String) -> Unit,
    onBack: () -> Unit

): Unit {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onBack,
        title = {
            Text(text = title)
        },
        text = {
            Column() {
                Text(text = detail)
            TextField(value = value, onValueChange = { value = it })
            }
        },
        confirmButton = {
            TextButton(
                enabled = value.isNotEmpty(),
                onClick = {
                    onConfirm(value)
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