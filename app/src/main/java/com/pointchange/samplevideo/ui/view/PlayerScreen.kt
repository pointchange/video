package com.pointchange.samplevideo.ui.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.provider.Settings
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil3.request.Disposable
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.ScreenState
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.player.ConfigManager
import com.pointchange.samplevideo.player.DefaultValue
import com.pointchange.samplevideo.player.EnabledState
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.components.HorizontalOperationLayout
import com.pointchange.samplevideo.ui.components.SecondSheetStateOperation
import com.pointchange.samplevideo.ui.components.SheetStateOperation
import com.pointchange.samplevideo.ui.components.VerticalOperationLayout
import com.pointchange.samplevideo.ui.components.resusable.BackButton
import com.pointchange.samplevideo.ui.components.resusable.BoxText
import com.pointchange.samplevideo.ui.components.resusable.IconTextColumn
import com.pointchange.samplevideo.ui.components.resusable.StartTextSliderEndText
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.theme.ext
import com.pointchange.samplevideo.utils.DataContainer
import com.pointchange.samplevideo.utils.util.toFormatTime
import kotlinx.coroutines.delay
import org.videolan.libvlc.interfaces.IVLCVout
import org.videolan.libvlc.util.VLCVideoLayout
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

enum class SheetState {
    NULL,
    SCALE,
    AUDIO_TRACK,
    SUBTITLE_TRACK,
    MORE,
    PLAYLIST
}

enum class SecondSheetState {
    NULL,
    DEFINE_SUBTITLE,
    FINE_SUBTITLE,
    ASYNC_SUBTITLE,
    TIMER,
    SPEED,
}

enum class CenterTextState {
    NULL,
    BRIGHTNESS,
    VOLUME,
    SEEK,
}

data class Position(
    val x: Float,
    val y: Float
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen() {
    val labelColor = LocalTextStyle.current.color
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val currentState by Player.currentState.collectAsStateWithLifecycle()
    val interactionSource = remember { MutableInteractionSource() }
    val isDragging by interactionSource.collectIsDraggedAsState()
    var uiPositionMs: Float by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(currentState.isPlaying) {
        if (currentState.isPlaying && uiPositionMs == 0f) {
            uiPositionMs = Player.getFirstPositionMs().toFloat()
        }
    }
//    val isFullscreen by Player.isFullscreen.collectAsStateWithLifecycle()
    val uiStates = remember {
        object {
            var showScreen by mutableStateOf(true)
            var isOperate by mutableStateOf(false)
            var isLeftSide by mutableStateOf(false)
        }
    }
    LaunchedEffect(Unit) {
        init(activity, Player.getScreenState())
        switchStateBars(activity, !uiStates.showScreen)
        val currentBrightness = activity?.window?.attributes?.screenBrightness
        val startBrightness =
            if (currentBrightness != null && currentBrightness >= 0) {
                currentBrightness
            } else {
                // 如果是自动亮度，尝试读取系统亮度作为基准
                try {
                    Settings.System.getInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS
                    ) / 255f
                } catch (e: Exception) {
                    0.5f
                }
            }
        Player.setBrightness(startBrightness)
    }
    LaunchedEffect(uiStates.showScreen) {
        switchStateBars(activity, !uiStates.showScreen)
    }
    LaunchedEffect(uiStates.showScreen, uiStates.isOperate) {
        if (uiStates.showScreen && !uiStates.isOperate) {
            delay(5000.milliseconds)
            uiStates.showScreen = false
        }
    }
    var sheetState by remember { mutableStateOf(SheetState.NULL) }
    val onCloseSheetState: () -> Unit = {
        sheetState = SheetState.NULL
    }
    var secondSheetState by remember { mutableStateOf(SecondSheetState.NULL) }
    val onChangeSecondSheetState: (secondSheetState: SecondSheetState) -> Unit =
        { secondSheetState = it }
    val onCloseSecondSheetState: () -> Unit = { onChangeSecondSheetState(SecondSheetState.NULL) }
    val currentUIState by Player.currentUIState.collectAsStateWithLifecycle()
    BackHandler {
        close(activity)
        Navigation3Manager.pop()
    }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var centerTextState by remember { mutableStateOf(CenterTextState.NULL) }
    val onChangeCenterText: (centerTextState: CenterTextState) -> Unit = { centerTextState = it }
    var startPosition by remember { mutableStateOf(Position(0f, 0f)) }
    val onCloseCenterText: () -> Unit = {
        onChangeCenterText(CenterTextState.NULL)
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    var isFirst by remember { mutableStateOf(true) }
    var videoLayout by remember { mutableStateOf<VLCVideoLayout?>(null) }
    LaunchedEffect(activity, currentState.screenState) {
        val requestedOrientation = getActivityOrientation(currentState.screenState)
        activity.requestedOrientation = requestedOrientation
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    Player.justDetachViews()
                }

                Lifecycle.Event.ON_RESUME -> {
                    if (isFirst) {
                        isFirst = false
                    } else {
                        videoLayout?.let { layout ->
                            layout.post {
                                if (!layout.isAttachedToWindow) return@post
                                if (layout.width <= 0 || layout.height <= 0) return@post
                                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                                    Player.reattachViews(layout)
                                }
                            }

                        }
                    }
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        uiStates.showScreen = !uiStates.showScreen
                    },
                    onDoubleTap = {
                        if (currentState.isPlaying) {
                            Player.pause()
                        } else {
                            Player.play()
                        }
                    })
            }
            .pointerInput(Unit) {
                var isSeekMode = false // 标记当前手势是否为 Seek
                var isVerticalMode = false // 标记当前手势是否为亮度/音量
                val threshold = size.width * 0.05f    // 定义阈值：只有当水平或垂直位移超过屏幕宽度的 5% 时，才锁定模式
                detectDragGestures(
                    onDragStart = { offset ->
                        if (currentUIState.locked) return@detectDragGestures
                        isVerticalMode = false
                        isSeekMode = false
                        startPosition = Position(offset.x, offset.y)
                        uiStates.isLeftSide = offset.x < size.width / 2
                    },

                    onDragEnd = {
                        if (isSeekMode) {
                            Player.seekTo(uiPositionMs.toLong())
                        }
                        onCloseCenterText()
                    },
                    onDragCancel = onCloseCenterText

                ) { change, dragAmount ->
                    if (currentUIState.locked) {
                        change.consume()
                        return@detectDragGestures
                    }

                    if (!isSeekMode && !isVerticalMode) {

                        // 注意：dragAmount 是增量，实际开发中通常累积 totalDeltaX/Y 或与 startPos 比较
                        // 这里简化演示逻辑：假设我们有一个累积的 deltaX 和 deltaY

                        val deltaX = change.position.x - startPosition.x // 需自行记录 startPosition
                        val deltaY = change.position.y - startPosition.y

                        if (abs(deltaX) > threshold && abs(deltaX) > abs(deltaY)) {
                            isSeekMode = true // 锁定为水平 Seek
                            onChangeCenterText(CenterTextState.SEEK)
                        } else if (abs(deltaY) > threshold && abs(deltaY) > abs(deltaX)) {
                            isVerticalMode = true // 锁定为垂直调节
                            if (uiStates.isLeftSide) {
                                onChangeCenterText(CenterTextState.BRIGHTNESS)
                            } else {
                                onChangeCenterText(CenterTextState.VOLUME)
                            }
                        }

                        // 注意：detectDragGestures 的 dragAmount 是增量。
                        // 为了准确判断意图，通常需要累积位移或判断单次大幅移动。
                        // 这里简化处理：如果单次拖动的水平分量明显大于垂直分量

//                        if (abs(dragAmount.x) > abs(dragAmount.y)) {
//                            if (abs(dragAmount.x) > 5f) { // 最小启动阈值
//                                isSeekMode = true
//                                onChangeCenterText(CenterTextState.SEEK)
//                            }
//                        } else {
//                            if (abs(dragAmount.y) > 5f) {
//                                isVerticalMode = true
//                                // 在这里判断左右区域，决定是亮度还是音量
//                                uiStates.isLeftSide = change.position.x < size.width / 2
//                                if (uiStates.isLeftSide) {
//                                    onChangeCenterText(CenterTextState.BRIGHTNESS)
//                                } else {
//                                    onChangeCenterText(CenterTextState.VOLUME)
//                                }
//                            }
//                        }
                    }
                    if (isSeekMode) {
                        val deltaX = dragAmount.x
                        val screenWidth = size.width.toFloat()

                        // 【关键设计】灵敏度控制
                        // 直接映射：滑动整个屏幕宽度 = 跳过整个视频时长
                        // 优化映射：滑动整个屏幕宽度 = 跳过视频时长的 20% (更精细控制)
                        val sensitivityFactor = 0.2f
                        val deltaProgressRatio = (deltaX / screenWidth) * sensitivityFactor

                        val deltaMs = (deltaProgressRatio * currentState.duration).toLong()
                        var newPos = uiPositionMs.toLong() + deltaMs

                        // 边界限制
                        newPos = newPos.coerceIn(0L, currentState.duration)

                        uiPositionMs = newPos.toFloat()

                    } else if (isVerticalMode) {
                        val deltaY = -dragAmount.y // 向上滑为正
                        if (uiStates.isLeftSide) {
                            // --- 调节亮度 ---
                            val screenHeight = size.height.toFloat()
                            // 计算亮度变化比例 (假设整个屏幕高度对应 0-1 的亮度变化)
                            val deltaBrightness = deltaY / screenHeight

                            var newBrightness = currentUIState.brightness + deltaBrightness
                            newBrightness = newBrightness.coerceIn(0.0f, 1.0f)

                            // 应用亮度
                            activity?.window?.let { window ->
                                val lp = window.attributes
                                lp.screenBrightness = newBrightness
                                window.attributes = lp
                            }
                            Player.setBrightness(newBrightness)

                        } else {
                            // --- 调节音量 ---
                            val maxVolume = 200
                            val screenHeight = size.height.toFloat()

                            // 计算音量变化步数
                            val deltaVolume = (deltaY / screenHeight * maxVolume).toInt()
                            var newVolume = currentUIState.volume + deltaVolume
                            newVolume = newVolume.coerceIn(0, maxVolume)

                            // 应用音量
                            Player.setVolume(newVolume)
                        }
                    }


                    change.consume()
                }
            }
//            .clickable { uiStates.showScreen = !uiStates.showScreen }
            .background(Color.Black)
            .fillMaxSize()
            .then(if (currentState.isPlaying) Modifier.keepScreenOn() else Modifier)) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                Player.attachViews(it).also { layout -> videoLayout = layout }

            },
            onRelease = {
                Player.detachViews()
            },
        )

        AnimatedVisibility(
            visible = uiStates.showScreen, enter = fadeIn(),
            exit = fadeOut(), modifier = Modifier.fillMaxSize()
        ) {
            Scaffold(
                modifier = Modifier.pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                PointerEventType.Press -> uiStates.isOperate = true
                                PointerEventType.Release -> uiStates.isOperate = false
                            }
                        }
                    }
                },
                containerColor = Color.Transparent,
                topBar = {
                    if (currentUIState.locked) return@Scaffold
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = labelColor,
                            actionIconContentColor = labelColor,
                            navigationIconContentColor = labelColor
                        ),
                        navigationIcon = {
                            BackButton {
                                activity?.let { close(it) }
                                Navigation3Manager.pop()
                            }
                        },
                        title = {
                            Text(
                                text = currentState.name,
                                modifier = Modifier.basicMarquee(),
                                maxLines = 1,
                                style = MaterialTheme.typography.titleMedium
                            )

                        },
                        actions = {
                            val list = listOf(
                                DataContainer(
                                    R.string.audio_tracks,
                                    R.drawable.round_music_note_24
                                ) {
                                    sheetState = SheetState.AUDIO_TRACK
                                },
                                DataContainer(
                                    R.string.subtitle_tracks,
                                    R.drawable.round_closed_caption_24
                                ) {
                                    sheetState = SheetState.SUBTITLE_TRACK
                                },
                                DataContainer(
                                    R.string.playlist,
                                    R.drawable.round_playlist_play_24
                                ) {
                                    sheetState = SheetState.PLAYLIST
                                },
                                DataContainer(
                                    R.string.more,
                                    R.drawable.baseline_more_vert_24
                                ) {
                                    sheetState = SheetState.MORE
                                }
                            )
                            list.forEach { (text, icon, onClick) ->
                                IconButton(onClick = {
                                    onClick()
                                    uiStates.showScreen = false
                                }) {
                                    Icon(
                                        painter = painterResource(icon),
                                        contentDescription = stringResource(text),
                                    )
                                }
                            }
                        }
                    )

                },
                bottomBar = {
                    BottomAppBar(containerColor = Color.Transparent) {
                        if (currentUIState.locked) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                repeat(2) {
                                    IconButton(
                                        onClick = {
                                            Player.setScreenState(DefaultValue.SCREENSTATE)
                                            Player.setLocked(false)
                                        },
                                        modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.round_lock_24),
                                            contentDescription = stringResource(R.string.unlock),
                                        )
                                    }

                                }
                            }
                            return@BottomAppBar
                        }
                        Column {
                            val positionMs by Player.positionMs.collectAsStateWithLifecycle()
                            StartTextSliderEndText(
                                startText = positionMs.toFormatTime(),
                                endText = currentState.duration.toFormatTime(),
                                value = if (isDragging) uiPositionMs else positionMs.toFloat(),
                                onValueChange = {
                                    uiPositionMs = it
                                },
                                onValueChangeFinished = {
                                    Player.seekTo(uiPositionMs.toLong())
                                },
                                valueRange = 0f..(currentState.duration.toFloat()),
                                interactionSource = interactionSource,
                                thumbColor = labelColor,
                                trackBackgroundColor = labelColor.copy(alpha = 0.42f),
                                trackContentColor = labelColor.copy(alpha = 0.8f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(onClick = {
                                    val screenState = if (isLandscape) {
                                        ScreenState.LANDSCAPE
                                    } else {
                                        ScreenState.PORTRAIT
                                    }

                                    Player.setScreenState(screenState)
                                    Player.setLocked(true)
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.round_lock_open_24),
                                        contentDescription = stringResource(R.string.lock),
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val canNext = PlayList.list.size >= 2
                                    IconButton(
                                        enabled = canNext,
                                        onClick = { Player.previous() },
                                        modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.round_skip_previous_24),
                                            contentDescription = stringResource(R.string.previous),
                                        )
                                    }

                                    val isPlayingState = if (currentState.isPlaying) {
                                        DataContainer(
                                            R.string.pause,
                                            R.drawable.round_pause_24
                                        ) { Player.pause() }
                                    } else {
                                        DataContainer(
                                            R.string.play,
                                            R.drawable.round_play_arrow_24
                                        ) { Player.play() }
                                    }
                                    IconButton(
                                        modifier = Modifier.size(64.dp),
                                        onClick = { isPlayingState.handle() }) {
                                        Icon(
                                            painter = painterResource(isPlayingState.icon),
                                            contentDescription = stringResource(isPlayingState.text),
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }

                                    IconButton(
                                        enabled = canNext,
                                        onClick = { Player.next() },
                                        modifier = Modifier.padding(horizontal = MaterialTheme.ext.spacing.medium)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.round_skip_next_24),
                                            contentDescription = stringResource(R.string.next),

                                            )
                                    }
                                }
                                IconButton(onClick = {
                                    sheetState = SheetState.SCALE
                                    uiStates.showScreen = false
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.round_aspect_ratio_24),
                                        contentDescription = stringResource(R.string.ratio)
                                    )
                                }
                            }
                        }
                    }

                },
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                ) {
                    if (ConfigManager.enabledList.isNotEmpty()) {
                        FlexBox(
                            modifier = Modifier.padding(MaterialTheme.ext.spacing.small),
                            config = {
                                wrap(FlexWrap.Wrap)
                                gap(8.dp)
                            }
                        ) {
                            ConfigManager.enabledList.forEachIndexed { index, enabledState ->
                                when (enabledState) {
                                    EnabledState.TIMER -> {
                                        IconTextColumn(text = stringResource(R.string.timer)) {
                                            val timer by Player.timer.collectAsStateWithLifecycle()
                                            BoxText(timer.toFormatTime()) {
                                                ConfigManager.removeAt(index)
                                                Player.cancelTimer()
                                            }
                                        }
                                    }

                                    EnabledState.SPEED -> {
                                        IconTextColumn(text = stringResource(R.string.speed)) {
                                            BoxText(currentUIState.speed.toString()) {
                                                ConfigManager.removeAt(index)
                                                Player.resetSpeed()
                                            }
                                        }

                                    }

                                    else -> {

                                    }
                                }
                            }
                        }

                    }

                    AnimatedVisibility(
                        visible = isDragging,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Text(
                            text = uiPositionMs.toLong().toFormatTime(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .background(
                                    color = Color.DarkGray.copy(0.6f),
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(
                                    MaterialTheme.ext.spacing.small,
                                )
                        )
                    }
                }
            }
        }
        if (isLandscape) {
            HorizontalOperationLayout(
                sheetState = sheetState,
                onCloseSheetState = onCloseSheetState,
                sheetContent = {
                    SheetStateOperation(
                        sheetState = sheetState,
                        onCloseSheetState = onCloseSheetState,
                        currentUIState = currentUIState,
                        currentState = currentState,
                        onChangeSecondSheetState = onChangeSecondSheetState
                    )
                },
                secondSheetState = secondSheetState,
                sheetSecondContent = {
                    SecondSheetStateOperation(
                        currentState = currentState,
                        secondSheetState = secondSheetState,
                        onCloseSecondSheetState = onCloseSecondSheetState
                    )
                },
                onCloseSecondSheetState = onCloseSecondSheetState
            )
        }

        AnimatedVisibility(
            visible = centerTextState != CenterTextState.NULL,
            modifier = Modifier.align(Alignment.Center)
        ) {
            val text = when (centerTextState) {
                CenterTextState.NULL -> ""
                CenterTextState.BRIGHTNESS -> "亮度: ${(currentUIState.brightness * 100).toInt()}%"
                CenterTextState.VOLUME -> "音量: ${currentUIState.volume}%"
                CenterTextState.SEEK -> uiPositionMs.toLong().toFormatTime()
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .background(
                        color = Color.DarkGray.copy(0.6f),
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(
                        horizontal = MaterialTheme.ext.spacing.large,
                        vertical = MaterialTheme.ext.spacing.medium
                    )
            )
        }
    }

    if (!isLandscape) {
        VerticalOperationLayout(
            onCloseSheetState = onCloseSheetState,
            sheetState = sheetState,
            sheetContent = {
                SheetStateOperation(
                    sheetState = sheetState,
                    onCloseSheetState = onCloseSheetState,
                    currentUIState = currentUIState,
                    currentState = currentState,
                    onChangeSecondSheetState = onChangeSecondSheetState
                )


            },
            secondSheetState = secondSheetState,
            onCloseSecondSheetState = onCloseSecondSheetState,
            secondSheetContent = {
                SecondSheetStateOperation(
                    currentState = currentState,
                    secondSheetState = secondSheetState,
                    onCloseSecondSheetState = onCloseSecondSheetState
                )
            }
        )
    }
}

tailrec fun Context.findActivity(): Activity {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> error("Activity not found")
    }
}

private fun init(activity: Activity, screenState: ScreenState) {
    val window = activity.window
    WindowCompat.setDecorFitsSystemWindows(window, false)
    activity.requestedOrientation = getActivityOrientation(screenState)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
}

private fun getActivityOrientation(screenState: ScreenState): Int = when (screenState) {
    ScreenState.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_USER
    ScreenState.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    ScreenState.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
}


private fun close(activity: Activity) {
    val window = activity.window
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    WindowCompat.setDecorFitsSystemWindows(window, true)
    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    controller.isAppearanceLightStatusBars = true
}

private fun switchStateBars(activity: Activity, showScreen: Boolean) {
    val window = activity.window
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    controller.isAppearanceLightStatusBars = showScreen
}