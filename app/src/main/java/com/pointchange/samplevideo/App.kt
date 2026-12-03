package com.pointchange.samplevideo

import android.app.Application
import androidx.room.Room
import com.pointchange.samplevideo.database.VideoDatabase
import com.pointchange.samplevideo.database.VideoRepository
import com.pointchange.samplevideo.database.queue.PlaylistItemRepository
import com.pointchange.samplevideo.database.queue.PlaylistRepository
import com.pointchange.samplevideo.database.subTitle.SubTitleRepository
import com.pointchange.samplevideo.datastore.DataStoreProvider
import com.pointchange.samplevideo.player.Core
import com.pointchange.samplevideo.player.Player
import com.pointchange.samplevideo.ui.theme.ThemeManager
import com.pointchange.samplevideo.utils.san.Scanner
import com.pointchange.samplevideo.utils.util.AppData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class App : Application() {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        DataStoreProvider.init(this)
        val database =
            Room.databaseBuilder(this.applicationContext, VideoDatabase::class.java, "videos.db")
                .build()

        Core.init(this)
        AppData.init(this)
        VideoRepository.init(database.videoDao())
        PlaylistRepository.init(database.playlistDao())
        PlaylistItemRepository.init(database.playlistItemDao())
        SubTitleRepository.init(database.subTitleDao())
        scope.launch {
            val formats = DataStoreProvider.INSTANCE.getVideoFormats().first()
            Scanner.setScanExtensions(formats)
            val themeMode = DataStoreProvider.INSTANCE.getThemeMode().first()
            ThemeManager.init(themeMode)
            val firstPlay = DataStoreProvider.INSTANCE.getFirstPlay().first()
            Player.setFirstPlay(firstPlay)
        }
    }
}