package com.pointchange.samplevideo.ui.components

import android.os.Environment
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.supportedSubtitleFormats
import com.pointchange.samplevideo.utils.util.getSubFolders
import java.nio.file.Files
import java.nio.file.Paths
import java.util.stream.Collectors
import kotlin.io.path.absolute
import kotlin.io.path.absolutePathString
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.streams.toList

data class FileType(
    val isFolder: Boolean,
    val name: String,
)

@Composable
fun OpenFolder(
    onSelected: (path: String) -> Unit,
    onClose: () -> Unit
): Unit {
    val rootPath = Environment.getExternalStorageDirectory().absolutePath
    val MAX_FILE_NAME_LENGTH = 50
    var currentPath by remember { mutableStateOf(rootPath) }
    val isRoot by remember(currentPath) {
        derivedStateOf {
            currentPath == rootPath
        }
    }
    var files by remember { mutableStateOf(getSubFolders(rootPath, supportedSubtitleFormats)) }
    val labelColor = Color.White
    Row(
        modifier = Modifier
        .fillMaxWidth()
        .padding(
            horizontal = MaterialTheme.ext.spacing.medium,
            vertical = MaterialTheme.ext.spacing.small
        ), verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = currentPath, fontSize = 12.sp, color = labelColor)
        IconButton(onClick = onClose) {
            Icon(
                painterResource(R.drawable.baseline_close_24),
                contentDescription = stringResource(R.string.close)
            )
        }
    }
    OutlinedButton(
        enabled = !isRoot,
        onClick = {
            if (isRoot) {
                onClose()
            }
            currentPath = Paths.get(currentPath).parent.absolutePathString()
            files = getSubFolders(currentPath,supportedSubtitleFormats)
        }) {
        Text(text = stringResource(R.string.back_previous), color = labelColor)
    }
    LazyColumn() {
        items(count = files.size) { index ->
            val item = files[index]
            Row(
                modifier = Modifier
                    .clickable {
                        if (item.isFolder) {
                            currentPath = Paths.get(currentPath, item.name).absolutePathString()
                            files = getSubFolders(currentPath,supportedSubtitleFormats)
                        } else {
                            onSelected(Paths.get(currentPath, item.name).absolutePathString())
                        }

                    }
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.ext.spacing.medium,
                        vertical = MaterialTheme.ext.spacing.small
                    ), verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(
                        if (item.isFolder) {
                            R.drawable.baseline_folder_24
                        } else {
                            R.drawable.round_insert_drive_file_24
                        }
                    ),
                    contentDescription = stringResource(R.string.folder),
                    tint = labelColor
                )
                Text(
                    text = item.name,
                    modifier = Modifier.padding(start = MaterialTheme.ext.spacing.medium),
                    color = labelColor
                )
            }
        }
    }

}



