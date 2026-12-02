package com.pointchange.samplevideo.database.queue

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pointchange.samplevideo.database.VideoEntity
import kotlinx.serialization.Serializable

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val createAt: Long = System.currentTimeMillis()
)

@Serializable
data class PlaylistUI(
    val id: Long = 0,
    val name: String,
    val createAt: Long,
    val coverUri: String?,
    val count: Int
)

@Entity(
    tableName = "playlist_items",
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
    ],
    indices = [
        Index(value = ["playlistId", "position"]),
        Index(value = ["mediaId"])
    ]
)
data class PlaylistItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playlistId: Long,
    val mediaId: Long,
    val position: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)

@Serializable
data class PlaylistMediaRow(
    val itemId: Long,
    val mediaId: Long,
    val position: Int,
    val name: String,
    val path: String,
    val duration: Long,
)

data class OperatePlaylistItem(
    val playlistItemId: Long=-1,
    val playlistId: Long=-1,
    val mediaId: Long=-1,
    val position: Int = 0,
    //ui display
    val name: String,
    val duration: Long,
)