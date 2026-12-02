package com.pointchange.samplevideo.ui.components

import android.os.Environment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.san.Scanner
import java.nio.file.Files
import java.nio.file.Paths
import java.util.stream.Collectors
import kotlin.io.path.absolutePathString
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.use

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterFolder(
    onBack: () -> Unit
): Unit {
    val scanState by Scanner.scanState.collectAsStateWithLifecycle()
    val selectedList = remember { scanState.excludeFolderList.toMutableStateList() }
    val rootPath = Environment.getExternalStorageDirectory().absolutePath
    var currentPath by remember { mutableStateOf(rootPath) }
    val isRoot by remember(currentPath) {
        derivedStateOf {
            currentPath == rootPath
        }
    }
    var files by remember { mutableStateOf(getSubFolders(rootPath)) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton { onBack() } },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.select_filter_folder) + ": ",
                            fontSize = 14.sp
                        )
                        Text(text = "${selectedList.size}")
                    }

                },
                actions = {
                    Button(
                        onClick = {
                            Scanner.setScanExcludeFolderList(selectedList.toSet())
                            onBack()
                        },
                    ) { Text(text = stringResource(R.string.save_exit)) }
                }
            )
        },
//        bottomBar = {
//            BottomAppBar(containerColor = Color.Transparent) {
//
//            }
//        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(MaterialTheme.ext.spacing.medium)
                .fillMaxSize()
        ) {
            ListItem(headlineContent = { Text(text = "当前路径：$currentPath", fontSize = 12.sp) })
            OutlinedButton(
                enabled = !isRoot,
                onClick = {
                    if (isRoot) return@OutlinedButton
                    currentPath = Paths.get(currentPath).parent.absolutePathString()
                    files = getSubFolders(currentPath)
                }) {
                Text(text = stringResource(R.string.back_previous))
            }

            LazyColumn() {
                items(files) { item ->
                    val checked = selectedList.contains(item.path)
                    Row(
                        modifier = Modifier
                            .clickable {
                                currentPath = item.path
                                files = getSubFolders(currentPath)
                            }
                            .fillMaxWidth()
                            .padding(
                                horizontal = MaterialTheme.ext.spacing.medium,
                                vertical = MaterialTheme.ext.spacing.small
                            ), verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = {
                            if (it) {
                                selectedList += item.path
                            } else {
                                selectedList.remove(item.path)
                            }
                        })
                        Icon(
                            painter = painterResource(R.drawable.baseline_folder_24),
                            contentDescription = stringResource(R.string.folder),
                            tint = Color(0xFFFBC02D),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = item.name,
                            modifier = Modifier.padding(start = MaterialTheme.ext.spacing.medium),
                        )
                    }
                }
            }
        }
    }

}

private data class FileContainer(
    val path: String,
    val name: String,
)

private fun getSubFolders(
    path: String,
    filterExtension: Set<String> = emptySet()
): List<FileContainer> {
    return try {
        Files.list(Paths.get(path)).use { stream ->
            stream.filter {
                if (it.isDirectory()) {
                    true
                } else {
                    it.extension.lowercase() in filterExtension
                }
            }.map {
                FileContainer(
                    path = it.absolutePathString(),
                    name = it.fileName.toString()
                )
            }.collect(Collectors.toList())
        }
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}