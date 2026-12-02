package com.pointchange.samplevideo.database.subTitle

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import com.pointchange.samplevideo.database.VideoEntity

@Entity(
    tableName = "subtitle",
    foreignKeys = [
        ForeignKey(
            entity = VideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        ),
    ],
    indices = [
        Index(value = ["mediaId"])
    ]
)
data class SubTitleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val mediaId: Long,
    val path: String,
    val selected: Boolean = false
)

@Dao
interface SubTitleDao {
    @Insert
    suspend fun insert(subTitleEntity: SubTitleEntity): Long

    @Query("""SELECT * FROM subtitle WHERE mediaId = :mediaId """)
    suspend fun get(mediaId: Long): List<SubTitleEntity>

    @Query("DELETE FROM subtitle WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query(
        """
        UPDATE subtitle 
        SET selected = 0
        WHERE mediaId = :mediaId
    """
    )
    suspend fun update(mediaId: Long)
}