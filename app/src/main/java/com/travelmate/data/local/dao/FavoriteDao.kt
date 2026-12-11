package com.travelmate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.travelmate.data.local.entity.FavoriteDestinationEntity
import com.travelmate.data.local.entity.FavoritePlaceEntity
import kotlinx.coroutines.flow.Flow

/** A saved place with the destination it belongs to (joined from Place). */
data class SavedPlaceRow(val placeId: String, val destinationId: String, val addedAt: Long)

@Dao
interface FavoriteDao {
    /** Hearts on Explore and Destination Details, Saved > Destinations, Profile count. */
    @Query("SELECT * FROM FavoriteDestination WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeDestinations(userId: String): Flow<List<FavoriteDestinationEntity>>

    @Query(
        """
        SELECT fp.placeId AS placeId, p.destinationId AS destinationId, fp.addedAt AS addedAt
        FROM FavoritePlace fp JOIN Place p ON p.id = fp.placeId
        WHERE fp.userId = :userId
        ORDER BY fp.addedAt DESC
        """,
    )
    fun observePlaces(userId: String): Flow<List<SavedPlaceRow>>

    @Upsert
    suspend fun upsertDestination(favorite: FavoriteDestinationEntity)

    @Query("DELETE FROM FavoriteDestination WHERE userId = :userId AND destinationId = :destinationId")
    suspend fun deleteDestination(userId: String, destinationId: String)

    @Upsert
    suspend fun upsertPlace(favorite: FavoritePlaceEntity)

    @Query("DELETE FROM FavoritePlace WHERE userId = :userId AND placeId = :placeId")
    suspend fun deletePlace(userId: String, placeId: String)

    // Sync: replace all saved items of the user with the copy from Firebase.
    @Query("DELETE FROM FavoriteDestination WHERE userId = :userId")
    suspend fun deleteAllDestinations(userId: String)

    @Query("DELETE FROM FavoritePlace WHERE userId = :userId")
    suspend fun deleteAllPlaces(userId: String)

    @Insert
    suspend fun insertDestinations(favorites: List<FavoriteDestinationEntity>)

    @Insert
    suspend fun insertPlaces(favorites: List<FavoritePlaceEntity>)
}
