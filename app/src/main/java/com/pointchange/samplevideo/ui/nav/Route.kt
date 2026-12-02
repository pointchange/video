package com.pointchange.samplevideo.ui.nav

import com.pointchange.samplevideo.database.VideoEntity
import com.pointchange.samplevideo.database.queue.OperatePlaylistItem
import com.pointchange.samplevideo.database.queue.PlaylistMediaRow
import com.pointchange.samplevideo.database.queue.PlaylistUI
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {
    @Serializable
    object Home : Route

    @Serializable
    data class FolderItem(val folderItem: com.pointchange.samplevideo.database.FolderItem) : Route

    @Serializable
    object AddPlaylist : Route

    @Serializable
    data class PlaylistDetail(val playlistUI: PlaylistUI) : Route

    @Serializable
    data class OperatePlaylist(
        val playlistId: Long,
        val playlistName: String,
        val list: List<PlaylistMediaRow>
    ) : Route

    @Serializable
    object PlayerScreen: Route

    @Serializable
    data class Info(
        val path: String, val coverUri: String?
    ) : Route
    @Serializable
    object SCAN: Route


}