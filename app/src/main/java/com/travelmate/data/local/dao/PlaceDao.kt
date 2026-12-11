package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.travelmate.data.local.entity.PlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    /** Highlights on Destination Details, the trip generator, Add Activity and the Map. */
    @Query("SELECT * FROM Place WHERE destinationId = :destinationId ORDER BY name")
    fun observeByDestination(destinationId: String): Flow<List<PlaceEntity>>

    @Query("SELECT id FROM Place")
    suspend fun allIds(): List<String>

    /** Catalog sync. Upsert keeps itinerary items that point to the place. */
    @Upsert
    suspend fun upsertAll(places: List<PlaceEntity>)
}
