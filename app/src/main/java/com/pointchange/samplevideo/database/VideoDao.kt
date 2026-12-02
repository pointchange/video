package com.pointchange.samplevideo.database

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(videos: List<VideoEntity>)

    @Query("DELETE FROM videos")
    suspend fun deleteAll()

    @Query("DELETE FROM videos WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM videos WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM videos WHERE parentPath = :parentPath")
    suspend fun deleteByParentPath(parentPath: String)

    @Query(
        """
        SELECT * FROM videos
        WHERE parentPath=:folderPath
        """
    )
    suspend fun getVideosInFolder(folderPath: String): List<VideoEntity>

    @Query(
        """
        SELECT * FROM videos 
        ORDER BY name COLLATE NOCASE, id ASC
    """
    )
    fun pagingAllVideos(): PagingSource<Int, VideoEntity>

    @Query(
        """
        SELECT id, path FROM videos 
        ORDER BY name COLLATE NOCASE, id ASC
    """
    )
    fun getAllVideos(): Flow<List<AddPlayListVideoItem>>

    @Query(
        """
        SELECT * FROM videos
        ORDER BY name COLLATE NOCASE, id ASC
        LIMIT :limit
    """
    )
    suspend fun getSomeVideos(limit: Int): List<VideoEntity>

    @Query(
        """
        SELECT parentPath, folderName, COUNT(*) AS videoCount FROM videos
        GROUP BY parentPath,folderName
        ORDER BY folderName COLLATE NOCASE
    """
    )
    fun observeFolders(): Flow<List<FolderItem>>

    @Query(
        """
        SELECT parentPath, folderName, COUNT(*) AS videoCount FROM videos
        GROUP BY parentPath,folderName
        ORDER BY folderName COLLATE NOCASE
        LIMIT :limit
    """
    )
    suspend fun getSomeFolders(limit: Int): List<FolderItem>


    @Query(
        """
        SELECT * FROM videos
        WHERE parentPath=:folderPath
        ORDER BY name COLLATE NOCASE, id ASC
    """
    )
    fun pagingVideosInFolder(folderPath: String): PagingSource<Int, VideoEntity>

//    @Query(
//        """
//        SELECT * FROM videos
//        WHERE isFavorite = 1
//        ORDER BY name COLLATE NOCASE, id ASC
//    """
//    )
//    fun getAllFavoriteVideo(): PagingSource<Int, VideoEntity>
//
//    @Query(
//        """
//        SELECT id FROM videos
//        WHERE isFavorite = 1
//    """
//    )
//    fun getAllFavoriteVideoFlow(): Flow<List<Long>>
//
//    @Query("SELECT COUNT(*) FROM videos WHERE isFavorite = 1")
//    fun getFavorCount(): Flow<Int>
//
//    @Query(
//        """
//        UPDATE videos
//        SET isFavorite = NOT isFavorite
//        WHERE id = :id
//    """
//    )
//    suspend fun toggleFavorite(id: Long)
//
//    @Query(" UPDATE videos SET isFavorite = 0")
//    suspend fun resetFavorite()
//
//    @Query(" UPDATE videos SET isFavorite = 1 WHERE id = :ids")
//    suspend fun setFavorites(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM videos")
    fun countFlow(): Flow<Int>

    @Query(
        """ 
        SELECT * FROM videos 
        WHERE name LIKE '%' || :query || '%'  
        COLLATE NOCASE
    """
    )
    fun searchVideos(query: String): PagingSource<Int, VideoEntity>

    @Query(
        """
        UPDATE videos
        SET coverUri = :coverUri
        WHERE path = :path
    """
    )
    suspend fun updateCoverPath(path: String, coverUri: String?)

    @Update
    suspend fun update(list: List<VideoEntity>)

    @Query("""SELECT * FROM videos""")
    suspend fun getAllItems(): List<VideoEntity>

    @Query("""SELECT * FROM videos WHERE id IN (:ids)""")
    suspend fun getAllItemsByIds(ids:List<Long>): List<VideoEntity>

    @Query("SELECT id, path FROM videos ORDER BY id ASC LIMIT :limit OFFSET :offset")
    suspend fun getItemsPage(limit: Int, offset: Int): List<AddPlayListVideoItem>

    @Query(
        """UPDATE videos 
        SET lastPosition = :lastPosition
        WHERE id = :id
    """
    )
    suspend fun setLastPosition(lastPosition: Long, id: Long)

    @Query(
        """UPDATE videos 
        SET audioTrackId = :audioTrackId
        WHERE id = :id
    """
    )
    suspend fun setAudioTrackId(audioTrackId: Int, id: Long)

    @Query(
        """UPDATE videos 
        SET subTitleId = :subTitleId
        WHERE id = :id
    """
    )
    suspend fun setSubTitleId(subTitleId: Int, id: Long)

    @Query(
        """UPDATE videos 
        SET externalSubtitle = :externalSubtitle
        WHERE id = :id
    """
    )
    suspend fun setExternalSubtitle(externalSubtitle: Boolean,  id: Long)

//
//    @Query(
//        """
//        SELECT coverUri FROM  videos
//        WHERE isFavorite = 1
//        LIMIT 1
//    """
//    )
//    fun getFavorFirstCoverPath():Flow<String?>

}