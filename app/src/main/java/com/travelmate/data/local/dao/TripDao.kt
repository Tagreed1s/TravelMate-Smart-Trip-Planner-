package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.travelmate.data.local.entity.TripEntity
import com.travelmate.data.local.entity.TripInterestEntity
import com.travelmate.data.local.entity.TripWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    /** Saved screen and Profile: the user's trips, last changed first, with everything joined. */
    @Transaction
    @Query("SELECT * FROM Trip WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeTrips(userId: String): Flow<List<TripWithDetails>>

    /** Daily Itinerary, Add Activity, Map and Trip Cost Summary. */
    @Transaction
    @Query("SELECT * FROM Trip WHERE id = :tripId AND userId = :userId")
    fun observeTrip(userId: String, tripId: String): Flow<TripWithDetails?>

    @Query("SELECT id FROM Trip WHERE userId = :userId")
    suspend fun tripIds(userId: String): List<String>

    /** Create Trip and the sync. Upsert so a trip that the sync already wrote is updated, not duplicated. */
    @Upsert
    suspend fun upsert(trip: TripEntity)

    @Query("UPDATE Trip SET name = :name, updatedAt = :updatedAt WHERE id = :tripId")
    suspend fun rename(tripId: String, name: String, updatedAt: Long)

    @Query("UPDATE Trip SET updatedAt = :updatedAt WHERE id = :tripId")
    suspend fun touch(tripId: String, updatedAt: Long)

    /** Delete trip: interests, items and expenses go with it (CASCADE). */
    @Query("DELETE FROM Trip WHERE id = :tripId")
    suspend fun deleteById(tripId: String)

    @Query("DELETE FROM TripInterest WHERE tripId = :tripId")
    suspend fun deleteInterests(tripId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInterests(interests: List<TripInterestEntity>)
}
