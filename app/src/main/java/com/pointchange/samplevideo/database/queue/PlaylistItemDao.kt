package com.pointchange.samplevideo.database.queue

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistItemDao {
    @Query(
        """
        SELECT pi.id AS itemId,
        v.id AS mediaId,
        v.name AS name,
        v.path AS path,
        v.duration AS duration,
        pi.position AS position
        FROM playlist_items pi 
        INNER JOIN videos v ON pi.mediaId = v.id
        WHERE pi.playlistId = :playlistId
        ORDER BY pi.position ASC, pi.id ASC
    """
    )
    fun observePlaylist(playlistId: Long): Flow<List<PlaylistMediaRow>>

    @Query(
        """
        SELECT pi.id AS itemId,
        v.id AS mediaId,
        v.name AS name,
        v.path AS path,
        v.duration AS duration,
        pi.position AS position
        FROM playlist_items pi 
        INNER JOIN videos v ON pi.mediaId = v.id
        WHERE pi.playlistId = :playlistId
        ORDER BY pi.position ASC, pi.id ASC
    """
    )
    suspend fun getPlaylistItemsRow(playlistId: Long): List<PlaylistMediaRow>

    @Query(
        """
        SELECT v.coverUri FROM  playlist_items pi
        INNER JOIN videos v ON pi.mediaId = v.id
        WHERE pi.playlistId = :playlistId AND pi.position = 0
        LIMIT 1
    """
    )
    fun getFirstPlayListItemId(playlistId: Long): String

    @Query(
        """
        SELECT * FROM playlist_items 
        WHERE playlistId = :playlistId
    """
    )
    suspend fun getPlaylistItemById(playlistId: Long): List<PlaylistItemEntity>
    @Insert
    suspend fun insertPlaylistItem(playlistItemEntity: PlaylistItemEntity): Long

    @Insert
    suspend fun insertAllPlaylistItem(playlistItemEntity: List<PlaylistItemEntity>)

    @Upsert
    suspend fun upsertAllPlaylistItem(playlistItemEntity: List<PlaylistItemEntity>)

    @Query("DELETE FROM playlist_items WHERE id = :playlistItemId")
    suspend fun deletePlaylistItem(playlistItemId: Long): Int

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId")
    suspend fun deletePlaylistItemByPlaylistId(playlistId: Long): Int

    @Query("DELETE FROM playlist_items WHERE id IN (:ids)")
    suspend fun deletePlaylistItemByIds(ids:List <Long>): Int

    @Query("""UPDATE playlist_items SET position = :position WHERE id = :playlistItemId""")
    suspend fun updatePlaylistPosition(playlistItemId: Long, position: Int): Int

    @Query("""SELECT MAX(position) From playlist_items  WHERE playlistId = :playlistId""")
    suspend fun getPlaylistPosition(playlistId: Long): Int

    @Query(
        """
        SELECT v.coverUri FROM playlist_items pi
        INNER JOIN videos v ON pi.mediaId = v.id
        WHERE pi.playlistId = :playlistId"""
    )
    fun getFirstPlaylistItemCoverPath(playlistId: Long): Flow<String?>

    @Query(
        """
        SELECT COUNT(*) FROM playlist_items WHERE id = :playlistId"""
    )
    fun getPlaylistItemCount(playlistId: Long): Flow<Int>



    @Upsert
    suspend fun upsert(list:List<PlaylistItemEntity>)

}