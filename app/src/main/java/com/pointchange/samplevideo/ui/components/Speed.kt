package com.pointchange.samplevideo.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.player.ConfigManager
import com.pointchange.samplevideo.player.DefaultValue
import com.pointchange.samplevideo.player.EnabledState
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.resusable.TitleSliderFlexColumn
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun Speed(onClose: () -> Unit) {
    // 常用播放速度取值列表
    val speedList = listOf(
        "0.25x" to 0.25f,   // 0.25倍速（四分之一慢放）
        "0.5x" to 0.5f,    // 0.5倍速（半速慢放）
        "0.75x" to 0.75f,   // 0.75倍速（慢速播放）
        "1.0x" to 1.0f,    // 正常播放速度（默认值）
        "1.25x" to 1.25f,   // 1.25倍速（轻微加速）
        "1.5x" to 1.5f,    // 1.5倍速（常用倍速）
        "2.0x" to 2.0f,    // 2倍速（双倍速快进）
        "3.0x" to 3.0f,    // 3倍速
        "4.0x" to 4.0f     // 4倍速（多数硬件/解码器支持的上限）
    )

    val currentUIState by Player.currentUIState.collectAsStateWithLifecycle()
    val labelColor = LocalTextStyle.current.color
    val interactionSource = remember { MutableInteractionSource() }
    var speedUi by remember(currentUIState.speed) { mutableFloatStateOf(currentUIState.speed) }
    var changing by remember { mutableStateOf(false) }
    val minValue = speedList.first().second
    val maxValue = speedList.last().second
    fun onEnabled(value: Float){
        if(value==DefaultValue.SPEED){
            ConfigManager.remove(EnabledState.SPEED)
        }else{
            ConfigManager.add(EnabledState.SPEED)
        }
    }
    TitleSliderFlexColumn(
        title = stringResource(R.string.speed),
        onClose = onClose,
        sliderTitle = "${speedUi}x",
        flexList = speedList,
        sliderColor = labelColor,

        value = if (changing) speedUi else currentUIState.speed,
        onValueChange = {
            changing = true
            speedUi = BigDecimal(it.toString()).setScale(2, RoundingMode.HALF_UP).toFloat()
        },
        onValueChangeFinished = {
            changing = false
            Player.setSpeed(speedUi)
            onEnabled(speedUi)
        },
        interactionSource = interactionSource,
        onFlexClick = {
            Player.setSpeed(it)
            onEnabled(it)
        },
        startText ="$minValue",
        endText = "$maxValue",
        valueRange = minValue..maxValue
    ) {
        if (currentUIState.speed == it) {
            Color.Gray
        } else {
            Color.White.copy(0.12f)
        }
    }

}