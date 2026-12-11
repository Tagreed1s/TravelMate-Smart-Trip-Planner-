package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.travelmate.data.local.entity.DestinationEntity
import com.travelmate.data.local.entity.DestinationImageEntity
import com.travelmate.data.local.entity.DestinationTipEntity
import com.travelmate.data.local.entity.DestinationWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface DestinationDao {
    /** Explore list, in catalog order. */
    @Transaction
    @Query("SELECT * FROM Destination ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<DestinationWithDetails>>

    /** Destination Details, Create Trip and the trip screens. */
    @Transaction
    @Query("SELECT * FROM Destination WHERE id = :id")
    fun observeById(id: String): Flow<DestinationWithDetails?>

    @Query("SELECT COUNT(*) FROM Destination")
    suspend fun count(): Int

    @Query("SELECT id FROM Destination")
    suspend fun allIds(): List<String>

    // Catalog sync. Upsert updates rows in place, so trips that point to a destination are kept.
    @Upsert
    suspend fun upsertAll(destinations: List<DestinationEntity>)

    @Query("DELETE FROM DestinationImage WHERE destinationId = :destinationId")
    suspend fun deleteImages(destinationId: String)

    @Query("DELETE FROM DestinationTip WHERE destinationId = :destinationId")
    suspend fun deleteTips(destinationId: String)

    @Insert
    suspend fun insertImages(images: List<DestinationImageEntity>)

    @Insert
    suspend fun insertTips(tips: List<DestinationTipEntity>)
}
