package com.pointchange.samplevideo.ui.test

import android.view.TextureView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer

@Composable
fun Test01() {
    //拖动缩略图
    Box(
        modifier = Modifier
            .size(160.dp, 90.dp)
//            .align(Alignment.Center)
            .border(2.dp, Color.Red)
    ) {
        val context = LocalContext.current
        val previewLibVlc = LibVLC(context)
        val previewPlayer = MediaPlayer(previewLibVlc)
        val media = Media(previewLibVlc, /*currentState.path*/ "")
        try {
            previewPlayer.media = media
            previewPlayer.play()
        } finally {
            media.release()
        }
        AndroidView(
            factory = { context ->
                TextureView(context).apply {
                    isClickable = false
                    isFocusable = false
                    val vout = previewPlayer.vlcVout
                    vout.setVideoView(this)
                    vout.attachViews()
                }

            },
            onRelease = {
                if (previewPlayer.vlcVout.areViewsAttached()) {
                    previewPlayer.detachViews()
                    previewPlayer.release()
                }
            }
        )
    }
}