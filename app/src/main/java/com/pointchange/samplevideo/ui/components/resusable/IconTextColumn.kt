package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import com.pointchange.samplevideo.R

@Composable
fun IconTextColumn(painter: Painter, text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = {}) {
            Icon(
                painter = painter,
                contentDescription = null
            )
        }
        Text(text = text, fontSize = 14.sp)
    }
}

@Composable
fun IconTextColumn(text: String, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        content()
        Text(text = text, fontSize = 14.sp)
    }
}