package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pointchange.samplevideo.ui.theme.ext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartTextSliderEndText(
    startText:String,
    endText:String,
    value: Float,
    onValueChange:(value: Float)->Unit,
    onValueChangeFinished:()->Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    interactionSource: MutableInteractionSource,
    thumbColor: Color,
    trackBackgroundColor:Color,
    trackContentColor:Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text =startText,
            modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished =onValueChangeFinished,
            valueRange = valueRange,
            modifier = Modifier
                .height(32.dp)
                .weight(1f),
            interactionSource = interactionSource,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .offset(y = (-2).dp)
                        .background(
                            color = thumbColor,
                            shape = CircleShape
                        )
                )
            },
            track = { state ->
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                ) {
                    val centerY = size.height / 2
                    val r = size.height / 2
                    val fraction = state.coercedValueAsFraction
                    drawRoundRect(
                        color = trackBackgroundColor,
                        topLeft = Offset(0f, -centerY),
                        size = size,
                        cornerRadius = CornerRadius(r)
                    )
                    drawRoundRect(
                        color = trackContentColor,
                        topLeft = Offset(0f, -centerY),
                        size = Size(
                            width = size.width * fraction,
                            height = size.height
                        ),
                        cornerRadius = CornerRadius(r)
                    )
                }
            }
        )

        Text(
            text =endText,
            modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
        )
    }
}