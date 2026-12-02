package com.pointchange.samplevideo.database.queue

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

//    @Query("""SELECT * FROM playlists ORDER BY createAt DESC""")
//    fun observePlaylists(): Flow<List<PlaylistEntity>>


    @Query("""
        SELECT p.id AS id,
        p.name AS name,
        p.createAt AS createAt,
        v.coverUri AS coverUri,
        (SELECT COUNT(*) FROM playlist_items WHERE playlistId = p.id) AS count
        FROM playlists p
        LEFT JOIN playlist_items pi ON  p.id = pi.playlistId AND pi.position = 0
        LEFT JOIN videos v ON pi.mediaId  = v.id 
        ORDER BY p.createAt ASC""")
    fun observePlaylists(): Flow<List<PlaylistUI>>

    @Query("""SELECT COUNT(*) FROM playlists""")
    suspend fun getCount(): Int

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("""UPDATE playlists SET name = :newName WHERE id = :playlistId""")
    suspend fun renamePlaylist(playlistId: Long, newName: String): Int

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long): Int
}