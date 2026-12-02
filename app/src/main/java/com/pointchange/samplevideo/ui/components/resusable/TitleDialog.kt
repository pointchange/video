package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pointchange.samplevideo.R

@Composable
fun TitleDialog(
    title: String,
    onConfirm: () -> Unit,
    onBack: () -> Unit
){
    AlertDialog(
        onDismissRequest = onBack,
        title = {
            Text(text = title)
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm()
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