package com.pointchange.samplevideo.player

import android.content.Context
import android.util.Log
import com.pointchange.samplevideo.database.VideoDao
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer

object Core {
    val args = arrayListOf(
//        "--no-drop-late-frames",
        "--avcodec-hw=any",
        "--file-caching=1000",
        "--no-video-title-show",
        "--no-stats",
        "-v",
        "0"
    )
    lateinit var libVLC: LibVLC
    lateinit var vlcPlayer: MediaPlayer

    var volume: Int = 100
        private set

    fun init(context: Context) {
        libVLC = LibVLC(context.applicationContext,args)
        vlcPlayer = MediaPlayer(libVLC)
        Player.init(libVLC, vlcPlayer)
    }

    fun setUserVolume(userVolume: Int) {
        val player = vlcPlayer ?: return
        volume = userVolume
        player.volume = userVolume
    }

    fun release() {
        libVLC.release()
    }

}