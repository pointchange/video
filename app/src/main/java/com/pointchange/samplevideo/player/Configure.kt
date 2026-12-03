package com.pointchange.samplevideo.player

import androidx.annotation.StringRes
import androidx.compose.runtime.mutableStateListOf
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.ScreenState
import org.videolan.libvlc.MediaPlayer

enum class VideoAspectMode(@param:StringRes val title: Int, val scaleType: MediaPlayer.ScaleType) {
    ORIGINAL(R.string.aspect_origin, MediaPlayer.ScaleType.SURFACE_ORIGINAL),
    FIT(R.string.aspect_fit, MediaPlayer.ScaleType.SURFACE_BEST_FIT),
    FILL(R.string.aspect_fill, MediaPlayer.ScaleType.SURFACE_FILL),
    STRETCH(R.string.aspect_stretch, MediaPlayer.ScaleType.SURFACE_FILL),
    RATIO_4_3(R.string.aspect_4_3, MediaPlayer.ScaleType.SURFACE_4_3),
    RATIO_16_9(R.string.aspect_16_9, MediaPlayer.ScaleType.SURFACE_16_9),
    RATIO_16_10(R.string.aspect_16_10, MediaPlayer.ScaleType.SURFACE_16_10),

    //    RATIO_21_9(R.string.aspect_21_9, MediaPlayer.ScaleType.SURFACE_16_10),
    RATIO_2_1(R.string.aspect_2_1, MediaPlayer.ScaleType.SURFACE_2_1),
    RATIO_221_1(R.string.aspect_221_1, MediaPlayer.ScaleType.SURFACE_221_1),
    RATIO_235_1(R.string.aspect_235_1, MediaPlayer.ScaleType.SURFACE_235_1),
    RATIO_239_1(R.string.aspect_239_1, MediaPlayer.ScaleType.SURFACE_239_1),
    RATIO_5_4(R.string.aspect_5_4, MediaPlayer.ScaleType.SURFACE_5_4),
}

object DefaultValue {
    const val SPEED = 1.0f
    const val TIMER = 0L
    val SCREEN_STATE: ScreenState = ScreenState.AUTO
    const val FIRST_PLAY = true
}

data class CurrentUIState(
    val videoAspectMode: VideoAspectMode = VideoAspectMode.FIT,
    val speed: Float = DefaultValue.SPEED,
    val locked: Boolean = false,
    val brightness: Float = 0f,
    val volume: Int = 100
)

enum class EnabledState {
    TIMER,
    SPEED,
}

object ConfigManager {
    val enabledList = mutableStateListOf<EnabledState>()
    fun add(enabledState: EnabledState) {
        enabledList.add(enabledState)
    }

    fun removeAt(index: Int) {
        enabledList.removeAt(index)
    }

    fun remove(enabledState: EnabledState) {
        enabledList.remove(enabledState)
    }


    fun clear() {
        enabledList.clear()
    }
}