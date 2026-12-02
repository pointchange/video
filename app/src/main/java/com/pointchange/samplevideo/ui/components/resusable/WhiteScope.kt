package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

@Composable
fun WhiteScope(content: @Composable () -> Unit): Unit {
    val whiteStyle = TextStyle(color = Color.White)
    CompositionLocalProvider(
        LocalTextStyle provides whiteStyle,
        LocalContentColor provides Color.White
    ) {
        content()
    }
}