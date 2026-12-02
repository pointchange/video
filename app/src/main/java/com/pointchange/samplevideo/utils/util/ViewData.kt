package com.pointchange.samplevideo.utils.util

import androidx.compose.ui.graphics.Color

data class ButtonContainer(
    val text: Int,
    val containerColor: Color,
    val onContainerColor: Color,
    val onClick: () -> Unit
)