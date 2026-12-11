package com.travelmate.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.travelmate.data.firebase.FirebasePaths
import com.travelmate.data.local.TravelMateDatabase
import com.travelmate.data.local.entity.FavoriteDestinationEntity
import com.travelmate.data.local.entity.FavoritePlaceEntity
import com.travelmate.domain.model.FavoriteRef
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/** Saved destinations and places of the signed-in user (hearts and the Saved screen). */
interface FavoriteRepository {
    /** Saved destinations, newest first. */
    fun favoriteDestinations(): Flow<List<FavoriteRef>>

    /** Saved places, newest first. */
    fun favoritePlaces(): Flow<List<FavoriteRef>>

    suspend fun setDestinationFavorite(destinationId: String, favorite: Boolean): Result<Unit>

    suspend fun setPlaceFavorite(placeId: String, destinationId: String, favorite: Boolean): Result<Unit>
}

/**
 * Reads the FavoriteDestination and FavoritePlace tables in Room.
 * A change is written to Firebase first (its local cache, so it is queued when offline), then to Room so the
 * heart changes at once, and then the repository waits briefly for the server to confirm.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomFavoriteRepository(
    private val db: TravelMateDatabase,
    private val firebase: FirebaseDatabase,
    private val authRepository: AuthRepository,
) : FavoriteRepository {

    private val uidFlow = authRepository.currentUser.map { it?.uid }.distinctUntilChanged()

    override fun favoriteDestinations(): Flow<List<FavoriteRef>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            db.favoriteDao().observeDestinations(uid).map { rows ->
                rows.map { FavoriteRef(id = it.destinationId, destinationId = it.destinationId, addedAt = it.addedAt) }
            }
        }
    }

    override fun favoritePlaces(): Flow<List<FavoriteRef>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            db.favoriteDao().observePlaces(uid).map { rows ->
                rows.map { FavoriteRef(id = it.placeId, destinationId = it.destinationId, addedAt = it.addedAt) }
            }
        }
    }

    override suspend fun setDestinationFavorite(destinationId: String, favorite: Boolean): Result<Unit> = runCatching {
        val uid = requireUid()
        val task = writeFirebase(FirebasePaths.favoriteDestinations(uid) + "/" + destinationId, destinationId, favorite)
        if (favorite) {
            db.favoriteDao().upsertDestination(FavoriteDestinationEntity(uid, destinationId, System.currentTimeMillis()))
        } else {
            db.favoriteDao().deleteDestination(uid, destinationId)
        }
        task.awaitBriefly()
    }

    override suspend fun setPlaceFavorite(placeId: String, destinationId: String, favorite: Boolean): Result<Unit> = runCatching {
        val uid = requireUid()
        val task = writeFirebase(FirebasePaths.favoritePlaces(uid) + "/" + placeId, destinationId, favorite)
        if (favorite) {
            db.favoriteDao().upsertPlace(FavoritePlaceEntity(uid, placeId, System.currentTimeMillis()))
        } else {
            db.favoriteDao().deletePlace(uid, placeId)
        }
        task.awaitBriefly()
    }

    private fun writeFirebase(path: String, destinationId: String, favorite: Boolean): Task<Void> {
        val ref = firebase.getReference(path)
        return if (favorite) {
            ref.setValue(mapOf("destinationId" to destinationId, "addedAt" to ServerValue.TIMESTAMP))
        } else {
            ref.removeValue()
        }
    }

    private fun requireUid(): String =
        authRepository.currentUser.value?.uid ?: throw IllegalStateException("Not signed in")

    private suspend fun Task<Void>.awaitBriefly() {
        withTimeoutOrNull(WRITE_CONFIRM_TIMEOUT_MS) { await() }
    }

    private companion object {
        const val WRITE_CONFIRM_TIMEOUT_MS = 2_000L
    }
}
