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
import com.pointchange.samplevideo.utils.util.toFormatTime
import kotlin.math.roundToLong

@Composable
fun Timer(onClose: () -> Unit) {
    val timerList = listOf(
        "关闭定时" to 0L,
        "15min" to 15 * 60 * 1000L,
        "30min" to 30 * 60 * 1000L,
        "45min" to 45 * 60 * 1000L,
        "60min" to 60 * 60 * 1000L,
        "90min" to 90 * 60 * 1000L,
        "120min" to 120 * 60 * 1000L
    )
    val timerListFloat = timerList.map { it.first to it.second.toFloat() }
    val timer by Player.timer.collectAsStateWithLifecycle()
    val labelColor = LocalTextStyle.current.color
    val interactionSource = remember { MutableInteractionSource() }
    val timerFloat = timer.toFloat()
    var timerUi by remember(timer) { mutableFloatStateOf(timerFloat) }
    var changing by remember { mutableStateOf(false) }
    val minValue = timerListFloat.first().second
    val maxValue = timerListFloat.last().second
    fun onEnabled(value: Float){
        if(value==DefaultValue.TIMER.toFloat()){
            ConfigManager.remove(EnabledState.TIMER)
        }else{
            ConfigManager.add(EnabledState.TIMER)
        }
    }
    TitleSliderFlexColumn(
        title = stringResource(R.string.timer),
        onClose = onClose,
        sliderTitle = if (timerFloat == 0f) {
            "等待设定..."
        } else {
            "${timerUi.roundToLong().toFormatTime()} 分钟后关闭"
        },
        flexList = timerListFloat,
        sliderColor = labelColor,
        value = if (changing) timerUi else timerFloat,
        onValueChange = {
            changing = true
            timerUi = it
        },
        onValueChangeFinished = {
            Player.setTimer(timerUi.roundToLong())
            changing = false
            onEnabled(timerUi)
        },
        interactionSource = interactionSource,
        onFlexClick = {
            if (it <= 0f) {
                Player.cancelTimer()
            }
            Player.setTimer(it.roundToLong())
            onEnabled(it)

        },
        startText = "${timerList.first().second}",
        endText = timerList.last().second.toFormatTime(),
        valueRange = minValue..maxValue
    ) {
        if (timer == it.roundToLong()) {
            Color.Gray
        } else {
            Color.White.copy(0.12f)
        }
    }
}