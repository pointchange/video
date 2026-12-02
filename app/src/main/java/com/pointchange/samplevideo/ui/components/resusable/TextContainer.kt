package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pointchange.samplevideo.ui.theme.ext

@Composable
fun TextContainer(text:String,onClick:()->Unit,selectedColor: Color): Unit {
    Text(
        text = text,
        color = Color.White,
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                color = selectedColor,
                shape = MaterialTheme.shapes.medium
            )
            .padding(
                horizontal = MaterialTheme.ext.spacing.medium,
                vertical = MaterialTheme.ext.spacing.small
            )
    )
}