package com.pointchange.samplevideo

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.database.ScreenState
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.view.PlayerScreen
import com.pointchange.samplevideo.ui.nav.Nav3
import com.pointchange.samplevideo.ui.theme.SampleVideoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
//            val isFullscreen by Player.isFullscreen.collectAsStateWithLifecycle()
//            val activity = this as? ComponentActivity
//            LaunchedEffect(isFullscreen) {
//                activity?.let {
//                    updateFullscreen(it, isFullscreen, Player.getScreenState())
//                }
//            }
            requestAllFileAccessPermission(this)
            SampleVideoTheme {
//                if (isFullscreen) {
//                    PlayerScreen { Player.setFullscreen(false) }
//                }
                Nav3()
            }
        }
    }
}

fun requestAllFileAccessPermission(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        return
    }
    if (Environment.isExternalStorageManager()) {
        return
    }
    try {
        val intent = Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            "package:${context.packageName}".toUri()
        )
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        context.startActivity(intent)
    }
}

