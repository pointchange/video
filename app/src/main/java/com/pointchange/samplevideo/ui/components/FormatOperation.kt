package com.pointchange.samplevideo.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.components.resusable.TitleDetailTextFieldDialog
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.util.ButtonContainer

@Composable
fun FormatOperation(
    list: List<String>,
    onAdd: (value: String) -> Unit,
    onRecover: () -> Unit,
    onRemove: (index: Int) -> Unit,
): Unit {

    var showDeleteFormatOperation by remember { mutableStateOf(false) }
    val textPadding = if (showDeleteFormatOperation) {
        Modifier.padding(
            start = MaterialTheme.ext.spacing.xs,
            top = MaterialTheme.ext.spacing.small,
            bottom = MaterialTheme.ext.spacing.small,
            end = MaterialTheme.ext.spacing.medium * 2 - MaterialTheme.ext.spacing.xs
        )
    } else {
        Modifier.padding(
            vertical = MaterialTheme.ext.spacing.small,
            horizontal = MaterialTheme.ext.spacing.medium
        )
    }
    var showAddDialog by remember { mutableStateOf(false) }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val items = listOf(
            ButtonContainer(
                text = R.string.add,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                showAddDialog = true
            },
            ButtonContainer(
                text = R.string.delete,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                onContainerColor = MaterialTheme.colorScheme.onErrorContainer
            ) {
                showDeleteFormatOperation = !showDeleteFormatOperation
            },
            ButtonContainer(
                text = R.string.recover,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                onContainerColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                onRecover()
            },
        )
//        val items = listOf(
//            R.string.add to { showAddDialog = true },
//            R.string.delete to {
//                showDeleteFormatOperation = !showDeleteFormatOperation
//            },
//            R.string.recover to { onRecover() },
//        )
        items.forEach { item ->
            FilledTonalButton(
                onClick = item.onClick,
                colors = ButtonDefaults.buttonColors(containerColor = item.containerColor)
            ) { Text(text = stringResource(item.text), color = item.onContainerColor) }
        }
    }
    FlowRow(
        modifier = Modifier
            .fillMaxSize()
            .padding(MaterialTheme.ext.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.ext.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.ext.spacing.small)
    ) {
        list.forEachIndexed { index, item ->
            Box(modifier = Modifier.clickable {
                if (showDeleteFormatOperation) {
                    onRemove(index)
                }
            }) {
                Text(
                    text = item,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        )
                        .then(textPadding)
                )
                if (showDeleteFormatOperation) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_delete_24),
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }
        }
    }
    if (showAddDialog) {
        TitleDetailTextFieldDialog(
            title = stringResource(R.string.add_format),
            detail = "例如：\n mp4 \n mp4 mkv rmvb",
            onConfirm = { value ->
                val valueTrim = value.trim()
                valueTrim.split(" ").forEach {
                    onAdd(it.lowercase())
                }
            },
        ) { showAddDialog = false }
    }

}