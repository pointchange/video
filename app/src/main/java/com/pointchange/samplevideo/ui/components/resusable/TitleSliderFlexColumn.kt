package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.theme.ext
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun TitleSliderFlexColumn(
    title: String,
    onClose: () -> Unit,
    sliderTitle: String,
    flexList: List<Pair<String, Float>>,
    sliderColor: Color,
    startText:String,
    endText:String,
    value: Float,
    onValueChange: (value: Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    interactionSource: MutableInteractionSource,
    onFlexClick:(value:Float)-> Unit,
    onSelected: (value: Float)->Color
): Unit {
    Column(
        modifier = Modifier.padding(MaterialTheme.ext.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.ext.spacing.small)
    ) {
        BottomSheetClose(
            text = title,
            onClose = onClose
        )
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Text(text = sliderTitle)
        }
        StartTextSliderEndText(
            startText = startText,
            endText = endText,
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            interactionSource = interactionSource,
            thumbColor = sliderColor,
            trackBackgroundColor = sliderColor.copy(alpha = 0.42f),
            trackContentColor = sliderColor.copy(alpha = 0.8f)
        )
        FlexBox(
            config = {
                gap(8.dp)
                wrap(FlexWrap.Wrap)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            flexList.forEach { (text, value) ->
                TextContainer(
                    text = text,
                    onClick = { onFlexClick(value) },
                    selectedColor = onSelected(value)
                )
            }
        }
    }
}