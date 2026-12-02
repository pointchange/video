package com.pointchange.samplevideo.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "videos", indices = [
        Index(value = ["path"], unique = true),
        Index(value = ["parentPath"]),
    ]
)
data class VideoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val path: String,

    val name: String,
    val folderName: String,
    val parentPath: String,

    val size: Long,
    val dateModified: Long,
    val duration: Long,
    val lastPosition: Long = 0L,
    @ColumnInfo(defaultValue = "0")
//    val isFavorite: Boolean = false,
    val coverUri: String?,
    val audioTrackId: Int,
    val subTitleId: Int,
    val externalSubTitle: Boolean = false
)

@Serializable
data class FolderItem(
    val folderName: String,
    val parentPath: String,
    val videoCount: Int,
)

data class SubTitleStyle(
    val fontSize: Int = 16,
    val position: Int = 50
)

data class CurrentState(
    val id: Long = 0L,
    val path: String = "",
    val name: String = "",
    val screenState: ScreenState = ScreenState.AUTO,
    val duration: Long = Long.MAX_VALUE,
    val error: String? = null,
    val isPlaying: Boolean = false,
    val ended: Boolean = false,
    val audioTrackId: Int = 1,
    val subTitleId: Int = -1,
    val subTitleStyle: SubTitleStyle = SubTitleStyle(),
    val index: Int = 0,
    val syncSubtitle: String = "0.0",

)


enum class ScreenState {
    AUTO,
    PORTRAIT,
    LANDSCAPE,
}

data class SettingState(
    val isVideoItemDisplay: Boolean = false
)

enum class VideoDisplayState {
    EMPTY,
    FOLDER,
    VIDEO
}

data class AddPlayListVideoItem(
    val id: Long = 0L,
    val path: String = "",
)