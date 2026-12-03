package com.pointchange.samplevideo.player

import android.content.Context
import android.net.Uri
import android.util.Log
import com.pointchange.samplevideo.R
import com.pointchange.samplevideo.database.CurrentState
import com.pointchange.samplevideo.database.ScreenState
import com.pointchange.samplevideo.database.SettingState
import com.pointchange.samplevideo.database.SubTitleStyle
import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.database.queue.PlayList
import com.pointchange.samplevideo.database.subTitle.SubTitleEntity
import com.pointchange.samplevideo.database.subTitle.SubTitleRepository
import com.pointchange.samplevideo.datastore.DataStoreProvider
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.utils.resolver.MediaResolver
import com.pointchange.samplevideo.utils.san.Scanner
import com.pointchange.samplevideo.utils.util.CopyFile
import com.pointchange.samplevideo.utils.util.shareMultipleFiles
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IMedia
import org.videolan.libvlc.interfaces.IVLCVout
import org.videolan.libvlc.util.VLCVideoLayout
import java.nio.file.Paths
import kotlin.collections.isNotEmpty
import kotlin.io.path.absolutePathString
import kotlin.io.path.deleteIfExists
import kotlin.io.path.fileSize
import kotlin.time.Duration.Companion.milliseconds

object Player {
    lateinit var libVLC: LibVLC
    lateinit var player: MediaPlayer
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var playingSaveJob: Job? = null
    private var timerJob: Job? = null
    private val _currentState = MutableStateFlow(CurrentState())
    val currentState = _currentState.asStateFlow()

    private val _currentUIState = MutableStateFlow(CurrentUIState())
    val currentUIState = _currentUIState.asStateFlow()
    private val _settingState = MutableStateFlow(SettingState())
    val settingState = _settingState.asStateFlow()
    private val _positionMs = MutableStateFlow(0L)
    val positionMs = _positionMs.asStateFlow()

    private var updateSubTitleStyle = false
    private var playingPositionMs = 0L
    private var lastVideoEntity: VideoEntity? = null
    private var isSetAddSlave = false
    private val _timer = MutableStateFlow(DefaultValue.TIMER)
    val timer = _timer.asStateFlow()
    private var currentLayout: VLCVideoLayout? = null
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()
    private var isSurface = false
    private var isMedia = false
    private var isRequestPlay = false

    private val _firstPlay = MutableStateFlow(DefaultValue.FIRST_PLAY)
    val firstPlay = _firstPlay.asStateFlow()
    private var publicMovie = ""
    fun getPublicMovie():String=publicMovie
    private val voutVLCEvent = object : IVLCVout.Callback {
        override fun onSurfacesCreated(p0: IVLCVout?) {
            isSurface = true
            tryPlay()
        }

        override fun onSurfacesDestroyed(p0: IVLCVout?) {
            isSurface = false
        }

    }

    private fun tryPlay() {
        if (!isSurface) return
        if (!isMedia) return
        if (isRequestPlay) return
        isRequestPlay = true
        play()
    }

    fun init(libVLC: LibVLC, player: MediaPlayer) {
        this.libVLC = libVLC
        this.player = player
        this.player.setEventListener { vlcEvent(it) }
    }


    private fun vlcEvent(event: MediaPlayer.Event) {
        when (event.type) {
            MediaPlayer.Event.Opening -> {
                _currentState.update {
                    it.copy(
                        ended = false
                    )
                }
            }

            MediaPlayer.Event.Buffering -> {

            }

            MediaPlayer.Event.Playing -> {
                if (_firstPlay.value) {
                    scope.launch {
                        DataStoreProvider.INSTANCE.setFirstPlay(false)
                        CopyFile.clear(publicMovie)
                    }
                    setFirstPlay(false)
                    pause()
                    stop()
                    return
                }

//                if (updateSubTitleStyle) {
//                    player.time = playingPositionMs
//                    player.spuTrack = _currentState.value.subTitleId
//                    updateSubTitleStyle = false
//                }


                lastVideoEntity?.let { videoEntity ->
                    if (_currentState.value.id == videoEntity.id) {
                        player.time = videoEntity.lastPosition
                    }
                    if (isSetAddSlave) return@let
                    player.audioTrack = videoEntity.audioTrackId
                    player.spuTrack = videoEntity.subTitleId
                }
                _currentState.update {
                    it.copy(
                        isPlaying = true,
                        audioTrackId = player.audioTrack,
                        subTitleId = player.spuTrack,
                        duration = player.length,
                    )
                }


                startPlayingSave()
            }

            MediaPlayer.Event.Paused -> {
                _currentState.update {
                    it.copy(
                        isPlaying = false
                    )
                }
                stopPlayingSave()
            }

            MediaPlayer.Event.EndReached -> {
                _currentState.update {
                    it.copy(
                        ended = true
                    )
                }
            }

            MediaPlayer.Event.Stopped -> {

            }

            MediaPlayer.Event.EncounteredError -> {
                _currentState.update {
                    it.copy(
                        error = "发生意外错误"
                    )
                }
            }

            MediaPlayer.Event.TimeChanged -> {
                _positionMs.value = player.time
            }
        }
    }

    fun getFirstPositionMs() = _positionMs.value

    private fun startPlayingSave() {
        playingSaveJob?.cancel()
        playingSaveJob = scope.launch {
            while (isActive) {
                delay(2000.milliseconds)
                lastVideoEntity = lastVideoEntity?.copy(lastPosition = _positionMs.value)
                VideoRepository.videoDao.setLastPosition(_positionMs.value, _currentState.value.id)
                PlayList.setPositionMs(_currentState.value.index, _positionMs.value)
            }
        }
    }

    private fun stopPlayingSave() {
        playingSaveJob?.cancel()
        playingSaveJob = null
    }

    fun getScreenState(): ScreenState = _currentState.value.screenState

    fun attachViews(viewContext: Context): VLCVideoLayout {
        val videoLayout = VLCVideoLayout(viewContext)
        isSurface = false
        currentLayout = videoLayout
        player.vlcVout.addCallback(voutVLCEvent)
        player.attachViews(videoLayout, null, false, false)
        return videoLayout
    }

    fun reattachViews(layout: VLCVideoLayout) {
        if (currentLayout != layout) return
        player.detachViews()
        player.attachViews(layout, null, false, false)
    }

    fun justDetachViews() {
        player.detachViews()
    }

    fun detachViews() {
        //暂时
        pause()
        stop()
        player.vlcVout.removeCallback(voutVLCEvent)
        player.detachViews()
        currentLayout = null
    }

    fun playTest(path: String) {
        player.play(path)
        player.volume = 0
    }

    fun playTest(path: Uri) {
        player.play(path)
        player.volume = 0
    }

    fun playTest(context: Context) {
        scope.launch {
            CopyFile.write(context, R.raw.tiny_placeholder, "tiny_placeholder.mp4")?.let {
                publicMovie = it
                withContext(Dispatchers.Main) {
                    player.play(it)
                    player.volume = 0
                }
            }

        }
    }

    fun prepare(videoEntity: VideoEntity, index: Int) {
        isMedia = false
        isRequestPlay = false
        val media = Media(libVLC, videoEntity.path)
        try {
            player.media = media
            isMedia = true
        } finally {
            media.release()
        }
        _currentState.value = CurrentState(
            id = videoEntity.id,
            path = videoEntity.path,
            name = videoEntity.name,
            duration = videoEntity.duration,
            subTitleId = videoEntity.subTitleId,
            audioTrackId = videoEntity.audioTrackId,
            index = index
        )
        lastVideoEntity = videoEntity

        if (videoEntity.externalSubTitle) {
            scope.launch {
                SubTitleRepository.subTitleDao.get(_currentState.value.id)
                    .forEach { subTitleEntity ->
                        withContext(Dispatchers.Main) {
                            addSlave(subTitleEntity.path, subTitleEntity.selected)
                        }
                    }
            }

        }
        tryPlay()

//        getInfo(videoEntity.path)
    }

    fun playtest(path: String) {
        player.play(path)
    }

    fun justPlay(path: String) {
        isMedia = false
        isRequestPlay = false
        val media = Media(libVLC, path)
        media.setHWDecoderEnabled(true, false)
        try {
            player.media = media
            isMedia = true

        } finally {
            media.release()
        }
        val file = Paths.get(path)

        _currentState.value = CurrentState(
            id = -1L,
            path = path,
            name = file.fileName.toString(),
            index = 0
        )

        lastVideoEntity = VideoEntity(
            path = path,
            name = file.fileName.toString(),
            folderName = file.parent.fileName.toString(),
            parentPath = file.parent.absolutePathString(),
            size = file.fileSize(),
            dateModified = Long.MAX_VALUE,
            duration = Long.MAX_VALUE,
            coverUri = null,
            audioTrackId = -1,
            subTitleId = -1
        )
        tryPlay()
    }

    fun playMusic(path: String) {

    }

    fun play() {
        player.play()
    }

    fun pause() {
        player.pause()
        stopPlayingSave()
    }

    fun seekTo(positionMs: Long) {
        player.time = positionMs
        _positionMs.value = positionMs
    }

    fun stop() {
        player.stop()
        player.media?.release()
        stopPlayingSave()
    }

    fun scanAndSaveInDatabase(isRefreshing: Boolean = false) {
        if (isRefreshing) {
            _isRefreshing.value = true
        }
        scope.launch {
            val res = Scanner.scanAllFile(isObserver = true)
            save(res)
        }
    }

    fun save(list: List<String>, isRefreshing: Boolean = false) {
        scope.launch {
            if (list.isNotEmpty()) {
                val data = VideoRepository.videoDao.getAllItems()
                val map = data.associateBy { it.path }
                val res = list.filter { map[it] == null }
                if (res.isNotEmpty()) {
                    val mediaResolver = MediaResolver()
                    val list = mediaResolver.parseVideo(res)
                    if (list.isNotEmpty()) {
                        VideoRepository.videoDao.insertAll(list)
                    }
                    val items = VideoRepository.videoDao.getAllItems()
                    val newList = items.map { entity ->
                        ensureActive()
                        if (entity.coverUri == null) {
                            entity.copy(
                                coverUri = mediaResolver.handleCover(entity.path, entity.duration)
                            )
                        } else {
                            entity
                        }
                    }
                    VideoRepository.videoDao.update(newList)
                }
            }
            Scanner.clear()
            if (isRefreshing) {
                _isRefreshing.value = false
            }
        }

    }

    fun setScreenState(screenState: ScreenState) {
        _currentState.update { it.copy(screenState = screenState) }
    }

    fun deleteItemByParentPath(parentPath: String, realDelete: Boolean = false) {
        scope.launch {
            if (realDelete) {
                val result = VideoRepository.videoDao.getVideosInFolder(parentPath)

                if (result.isNotEmpty()) {
                    result.forEach {
                        Paths.get(it.path).deleteIfExists()
                    }
                }
            }
            VideoRepository.videoDao.deleteByParentPath(parentPath)
        }
    }

    fun deleteItemById(id: Long, path: String, realDelete: Boolean = false) {
        scope.launch {
            if (realDelete) {
                Paths.get(path).deleteIfExists()
            }
            VideoRepository.videoDao.deleteById(id)
        }
    }

    fun handleShareItem(parentPath: String, context: Context) {
        scope.launch {
            val result = VideoRepository.videoDao.getVideosInFolder(parentPath).map { it.path }
            shareMultipleFiles(context, result)
        }
    }

    fun switchIsVideoItemDisplay() {
        val oldState = _settingState.value.isVideoItemDisplay
        _settingState.update { it.copy(isVideoItemDisplay = !oldState) }
    }

    fun setSpectMode(videoAspectMode: VideoAspectMode) {
        _currentUIState.update { it.copy(videoAspectMode = videoAspectMode) }
        player.videoScale = videoAspectMode.scaleType
    }

    fun setTimer(timer: Long) {
        _timer.value = timer
        timerJob?.cancel()
        timerJob = scope.launch {
            while (_timer.value > DefaultValue.TIMER) {
                delay(1000.milliseconds)
                _timer.value -= 1000L
            }
            timerJob?.cancel()
            Navigation3Manager.pop()
        }
    }

    fun cancelTimer() {
        _timer.value = DefaultValue.TIMER
        timerJob?.cancel()
        timerJob = null
    }

    fun setSpeed(speed: Float) {
        _currentUIState.update { it.copy(speed = speed) }
        player.rate = speed
    }

    fun resetSpeed() {
        setSpeed(DefaultValue.SPEED)
    }


    fun setAudioTrack(trackId: Int) {
        player.audioTrack = trackId
        scope.launch {
            VideoRepository.videoDao.setAudioTrackId(trackId, _currentState.value.id)
        }
        _currentState.update {
            it.copy(
                audioTrackId = player.audioTrack
            )
        }
    }

    fun setSubtitleTrack(trackId: Int) {
        player.spuTrack = trackId
        scope.launch {
            VideoRepository.videoDao.setSubTitleId(trackId, _currentState.value.id)
        }
        _currentState.update {
            it.copy(
                subTitleId = player.spuTrack
            )
        }
    }

    fun setSubtitleStyle(subTitleStyle: SubTitleStyle) {
        updateSubTitleStyle = true
        playingPositionMs = player.time
        player.stop()
        val media = Media(libVLC, _currentState.value.path).apply {
//            addOption(":freetype-rel-fontsize=${subTitleStyle.fontSize}")
//            addOption(":sub-margin=${subTitleStyle.position}")
        }
        player.media = media
        media.release()
        player.play()
        _currentState.update {
            it.copy(
                subTitleStyle = subTitleStyle,
            )
        }
    }

    fun getAudioTrackList(): Map<Int, String> = getTrack(player.audioTracks)
    fun getSubTitleTrackList(): Map<Int, String> = getTrack(player.spuTracks)
    private fun getTrack(track: Array<MediaPlayer.TrackDescription>?): Map<Int, String> {
        return when {
            track.isNullOrEmpty() -> emptyMap()
            else -> track.associate { it.id to it.name }
        }
    }

    fun handleAddSlave(path: String) {
        addSlave(path, true)
        if (!_currentState.value.isPlaying) {
            play()
        }
        scope.launch {
            val id = _currentState.value.id
            VideoRepository.videoDao.setExternalSubtitle(true, id)
            SubTitleRepository.subTitleDao.update(id)
            SubTitleRepository.subTitleDao.insert(
                subTitleEntity = SubTitleEntity(
                    mediaId = id,
                    path = path,
                    selected = true
                )
            )
        }
    }

    private fun addSlave(path: String, selected: Boolean) {
        isSetAddSlave = true
        player.addSlave(IMedia.Slave.Type.Subtitle, path, selected)
    }

    /**
     * 参数 微秒 1s = 1000000ms
     *
     * 单位为微秒 (1秒 = 1,000,000微秒)
     */
    fun syncSubTitle(delayInMicroseconds: Long) {
        player.spuDelay += delayInMicroseconds
    }

    fun setCurrentSyncSubtitle(delay: String) {
        _currentState.update { it.copy(syncSubtitle = delay) }
    }

    fun previous() {
        val (videoEntity, index) = PlayList.previous(_currentState.value.index - 1)
        videoEntity?.let {
            stop()
            prepare(it, index)
            play()
        }
    }

    fun next() {
        val (videoEntity, index) = PlayList.next(_currentState.value.index + 1)
        videoEntity?.let {
            stop()
            prepare(it, index)
            play()
        }
    }

    fun setLocked(bool: Boolean) {
        _currentUIState.update { it.copy(locked = bool) }
    }

    fun setBrightness(brightness: Float) {
        _currentUIState.update { it.copy(brightness = brightness) }
    }

    fun setVolume(volume: Int) {
        _currentUIState.update { it.copy(volume = volume) }
        player.volume = volume
    }

    fun getVlcVout(): IVLCVout = player.vlcVout

    fun setFirstPlay(firstPlay: Boolean) {
        _firstPlay.value = firstPlay
    }
}
