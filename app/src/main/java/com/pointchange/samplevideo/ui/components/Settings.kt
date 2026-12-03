package com.pointchange.samplevideo.ui.components

import android.util.Log
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.datastore.DataStoreProvider
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.TitleDialog
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.nav.Route
import com.pointchange.samplevideo.ui.theme.ThemeManager
import com.pointchange.samplevideo.ui.theme.ThemeMode
import com.pointchange.samplevideo.utils.util.CopyFile
import kotlinx.coroutines.launch

private enum class SettingsList(@param:StringRes val text: Int, val onClick: () -> Unit) {
    SCAN(R.string.local_scan, { Navigation3Manager.navigate(Route.SCAN) })
}

@Composable
fun Settings(onClose: () -> Unit) {
    var clearDatabaseDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firstPlay by Player.firstPlay.collectAsStateWithLifecycle()
    Column {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(text = stringResource(R.string.settings)) },
            trailingContent = {
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_close_24),
                        contentDescription = stringResource(R.string.close)
                    )
                }
            }
        )
        val themeMode by ThemeManager.themeMode.collectAsStateWithLifecycle()
        val text = when (themeMode) {
            ThemeMode.FOLLOW_SYSTEM -> R.string.follow_system
            ThemeMode.DARK -> R.string.dark
            ThemeMode.LIGHT -> R.string.light
        }
        ListItem(
            modifier = Modifier.clickable {
                ThemeManager.change()
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(text = stringResource(text)) },
        )

        SettingsList.entries.forEach {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(text = stringResource(it.text)) },
                modifier = Modifier.clickable(onClick = it.onClick),
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.round_navigate_next_24),
                        contentDescription = null
                    )
                }
            )
        }
        if(firstPlay){
            ListItem(
                modifier = Modifier.clickable {
                    scope.launch {
                        Player.stop()
                        DataStoreProvider.INSTANCE.setFirstPlay(false)
                        Player.setFirstPlay(false)
                        CopyFile.clear(Player.getPublicMovie())
                        Toast.makeText(context, "执行成功", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(text = stringResource(R.string.confirm_play)) },
                supportingContent = {
                    Text(text = stringResource(R.string.confirm_play_support_text))
                }
            )
        }
        ListItem(
            modifier = Modifier.clickable {
                onClose()
                clearDatabaseDialog = true
            },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.errorContainer),
            headlineContent = {
                Text(
                    text = stringResource(R.string.clear_database),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            },
        )
    }
    if (clearDatabaseDialog) {
        TitleDialog(
            title = stringResource(R.string.clear_database_title),
            onConfirm = {
                VideoRepository.deleteAll()
                Toast.makeText(context, "清除成功", Toast.LENGTH_SHORT).show()
                clearDatabaseDialog = false
            }
        ) { clearDatabaseDialog = false }
    }
}