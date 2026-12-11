package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.travelmate.data.local.entity.ItineraryItemEntity

@Dao
interface ItineraryItemDao {
    @Insert
    suspend fun insertAll(items: List<ItineraryItemEntity>)

    /** Used before writing a re-scheduled plan (remove in Daily Itinerary, add in Add Activity). */
    @Query("DELETE FROM ItineraryItem WHERE tripId = :tripId")
    suspend fun deleteForTrip(tripId: String)
}
