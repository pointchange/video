package com.pointchange.samplevideo.utils.remember

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.pointchange.samplevideo.MainActivity
import com.pointchange.samplevideo.player.Player

//
//@Composable
//fun rememberPlayer(): Player {
////    LocalActivity.current
////    return remember {  }
//}

@Composable
fun rememberStatusBarHeight(): Dp {
    val density = LocalDensity.current
    val topPx = WindowInsets.statusBars.getTop(density)
    return with(density) {
        topPx.toDp()
    }
}