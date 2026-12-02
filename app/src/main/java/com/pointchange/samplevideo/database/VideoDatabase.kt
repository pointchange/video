package com.pointchange.samplevideo.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pointchange.samplevideo.database.queue.PlaylistDao
import com.pointchange.samplevideo.database.queue.PlaylistEntity
import com.pointchange.samplevideo.database.queue.PlaylistItemDao
import com.pointchange.samplevideo.database.queue.PlaylistItemEntity
import com.pointchange.samplevideo.database.subTitle.SubTitleEntity
import com.pointchange.samplevideo.database.subTitle.SubTitleDao

@Database(
    entities = [VideoEntity::class, PlaylistEntity::class, PlaylistItemEntity::class, SubTitleEntity::class],
    version = 1,
    exportSchema = true
)
abstract class VideoDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistItemDao(): PlaylistItemDao
    abstract fun subTitleDao(): SubTitleDao
}