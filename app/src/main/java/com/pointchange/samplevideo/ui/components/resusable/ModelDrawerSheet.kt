package com.pointchange.samplevideo.ui.components.resusable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DrawerPosition {
    Start, // 从左到右
    End    // 从右到左
}

@Composable
fun ModelDrawerSheet(
    isOpen: Boolean,
    onDismissRequest: () -> Unit,
    drawerWidth: Dp = 300.dp,
    position: DrawerPosition = DrawerPosition.Start,
    content: @Composable ColumnScope.() -> Unit,
): Unit {

    val slideInSpec = slideInHorizontally(
        initialOffsetX = { fullWidth ->
            if (position == DrawerPosition.Start) -fullWidth else fullWidth
        },
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
    )

    val slideOutSpec = slideOutHorizontally(
        targetOffsetX = { fullWidth ->
            if (position == DrawerPosition.Start) -fullWidth else fullWidth
        },
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
    )
    Box(modifier = Modifier.fillMaxSize()) {
        if (isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
//                    .background(Color.Black.copy(alpha = 0.5f)) // 半透明遮罩
                    .pointerInput(Unit) {
                        detectTapGestures {
                            // 点击遮罩任意位置触发关闭
                            onDismissRequest()
                        }
                    }
            )
        }
        AnimatedVisibility(
            visible = isOpen,
            enter = slideInSpec + fadeIn(),
            exit = slideOutSpec + fadeOut(),
            modifier = Modifier
                .width(drawerWidth)
                .align(if (position == DrawerPosition.Start) Alignment.CenterStart else Alignment.CenterEnd)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            if (position == DrawerPosition.Start) {
                                listOf(
                                    Color.Black,
                                    Color.Black.copy(alpha = 0.12f)
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.12f),
                                    Color.Black
                                )
                            }

                        )
                    )
                    .clipToBounds() // 确保内容不溢出
            ) {
                content()
            }
        }
    }
}