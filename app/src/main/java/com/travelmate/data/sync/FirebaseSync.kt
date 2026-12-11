package com.travelmate.data.sync

import android.util.Log
import androidx.room.withTransaction
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.FirebaseDatabase
import com.travelmate.data.dto.DestinationDto
import com.travelmate.data.dto.FavoriteDto
import com.travelmate.data.dto.PlaceDto
import com.travelmate.data.dto.TripDto
import com.travelmate.data.dto.readOrNull
import com.travelmate.data.firebase.FirebasePaths
import com.travelmate.data.firebase.valueFlow
import com.travelmate.data.local.TravelMateDatabase
import com.travelmate.data.local.entity.FavoriteDestinationEntity
import com.travelmate.data.local.entity.FavoritePlaceEntity
import com.travelmate.data.local.entity.UserEntity
import com.travelmate.data.local.expenseEntities
import com.travelmate.data.local.imageEntities
import com.travelmate.data.local.interestEntities
import com.travelmate.data.local.itemEntities
import com.travelmate.data.local.tipEntities
import com.travelmate.data.local.toEntity
import com.travelmate.data.repository.AuthRepository
import com.travelmate.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

/** State of the first catalog download; the Explore screen shows a spinner or an error from it. */
sealed interface CatalogStatus {
    data object Loading : CatalogStatus
    data object Ready : CatalogStatus
    data class Failed(val error: Throwable) : CatalogStatus
}

/**
 * Keeps the Room database in step with Firebase while a user is signed in.
 *
 * Firebase is the online copy (shared between the user's phones); Room is what every screen reads.
 * 1. Catalog: /catalog/destinations and /catalog/places are copied into Destination, DestinationImage,
 *    DestinationTip and Place. Rows are upserted, never deleted, because trips point to them (RESTRICT).
 * 2. User data, after the catalog is in Room: /users/{uid}/trips and the two favorite lists are copied
 *    into Trip, TripInterest, ItineraryItem, Expense, FavoriteDestination and FavoritePlace.
 * Signing out removes the user's rows; the catalog stays so the next sign-in is fast.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseSync(
    private val db: TravelMateDatabase,
    private val firebase: FirebaseDatabase,
    private val authRepository: AuthRepository,
    private val scope: CoroutineScope,
) {
    private val _catalogStatus = MutableStateFlow<CatalogStatus>(CatalogStatus.Loading)
    val catalogStatus: StateFlow<CatalogStatus> = _catalogStatus.asStateFlow()

    /** Goes up by one after every catalog write, so user data that waited for a place is written again. */
    private val catalogVersion = MutableStateFlow(0)

    private val catalogRetry = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    fun start() {
        scope.launch {
            authRepository.currentUser
                .map { it?.uid }
                .distinctUntilChanged()
                .collectLatest { uid ->
                    if (uid == null) {
                        _catalogStatus.value = CatalogStatus.Loading
                        runCatching { db.userDao().deleteAll() }.onFailure { Log.w(TAG, "Clearing user data failed", it) }
                    } else {
                        syncSignedIn(uid)
                    }
                }
        }
    }

    /** Called by the Retry button of the Explore error state. */
    fun retryCatalogIfFailed() {
        if (_catalogStatus.value is CatalogStatus.Failed) {
            _catalogStatus.value = CatalogStatus.Loading
            catalogRetry.tryEmit(Unit)
        }
    }

    private suspend fun syncSignedIn(uid: String): Unit = coroutineScope {
        runCatching { db.userDao().deleteAllExcept(uid) }.onFailure { Log.w(TAG, "Clearing old users failed", it) }
        authRepository.currentUser.value?.takeIf { it.uid == uid }?.let { saveUser(it) }
        // The name arrives a moment after sign-up, so the user row is updated when it changes.
        launch {
            authRepository.currentUser.collect { user -> if (user?.uid == uid) saveUser(user) }
        }
        launch {
            catalogRetry.onStart { emit(Unit) }.collectLatest { syncCatalog() }
        }
        launch { syncTrips(uid) }
        launch { syncFavorites(uid) }
        Unit
    }

    private suspend fun saveUser(user: User) {
        runCatching {
            val createdAt = db.userDao().getById(user.uid)?.createdAt ?: System.currentTimeMillis()
            db.userDao().upsert(UserEntity(id = user.uid, name = user.name, email = user.email, createdAt = createdAt))
        }.onFailure { Log.w(TAG, "Saving the user failed", it) }
    }

    // ---------- Catalog ----------

    private suspend fun syncCatalog() {
        val destinations = firebase.getReference(FirebasePaths.DESTINATIONS).valueFlow()
        val places = firebase.getReference(FirebasePaths.PLACES).valueFlow()
        combine(destinations, places) { d, p -> d to p }
            .conflate()
            // Right after sign-in the connection can still be unauthenticated ("Permission denied"); try again.
            .retryWhen { cause, attempt ->
                val retry = cause is DatabaseException && attempt < MAX_RETRIES
                if (retry) delay(RETRY_DELAY_MS * (attempt + 1))
                retry
            }
            .catch { error ->
                Log.w(TAG, "Catalog sync failed", error)
                _catalogStatus.value = CatalogStatus.Failed(error)
            }
            .collect { (destinationSnapshot, placeSnapshot) ->
                runCatching { writeCatalog(destinationSnapshot, placeSnapshot) }
                    .onSuccess {
                        _catalogStatus.value = CatalogStatus.Ready
                        catalogVersion.value += 1
                    }
                    .onFailure { error ->
                        Log.w(TAG, "Writing the catalog failed", error)
                        _catalogStatus.value = CatalogStatus.Failed(error)
                    }
            }
    }

    private suspend fun writeCatalog(destinationSnapshot: DataSnapshot, placeSnapshot: DataSnapshot) {
        val destinations = destinationSnapshot.children.mapNotNull { child ->
            val key = child.key ?: return@mapNotNull null
            child.readOrNull<DestinationDto>()?.let { dto -> dto to dto.toEntity(key) }
        }
        val destinationIds = destinations.map { it.second.id }.toSet()
        val places = placeSnapshot.children.flatMap { group ->
            val destinationId = group.key.orEmpty()
            group.children.mapNotNull { child ->
                child.readOrNull<PlaceDto>()?.toEntity(child.key.orEmpty(), destinationId)
            }
        }.filter { it.destinationId in destinationIds }

        db.withTransaction {
            val destinationDao = db.destinationDao()
            destinationDao.upsertAll(destinations.map { it.second })
            destinations.forEach { (dto, entity) ->
                destinationDao.deleteImages(entity.id)
                destinationDao.deleteTips(entity.id)
                destinationDao.insertImages(dto.imageEntities(entity.id))
                destinationDao.insertTips(dto.tipEntities(entity.id))
            }
            db.placeDao().upsertAll(places)
        }
    }

    // ---------- Trips ----------

    private suspend fun syncTrips(uid: String) {
        val trips = firebase.getReference(FirebasePaths.trips(uid)).valueFlow()
        combine(trips, catalogVersion.filter { it > 0 || hasCatalog() }) { snapshot, _ -> snapshot }
            .conflate()
            .catch { Log.w(TAG, "Trip sync stopped", it) }
            .collect { snapshot -> runCatching { writeTrips(uid, snapshot) }.onFailure { Log.w(TAG, "Writing trips failed", it) } }
    }

    private suspend fun writeTrips(uid: String, snapshot: DataSnapshot) {
        val now = System.currentTimeMillis()
        val incoming = snapshot.children.mapNotNull { child ->
            val key = child.key ?: return@mapNotNull null
            child.readOrNull<TripDto>()?.let { key to it }
        }
        db.withTransaction {
            val knownDestinations = db.destinationDao().allIds().toSet()
            val knownPlaces = db.placeDao().allIds().toSet()
            val incomingIds = incoming.map { (key, dto) -> dto.id.ifBlank { key } }.toSet()
            // Trips deleted on another phone (or while offline) are removed here too.
            (db.tripDao().tripIds(uid).toSet() - incomingIds).forEach { db.tripDao().deleteById(it) }
            incoming.forEach { (key, dto) ->
                if (dto.destinationId !in knownDestinations) return@forEach
                val trip = dto.toEntity(key, uid, now)
                runCatching {
                    db.tripDao().upsert(trip)
                    db.tripDao().deleteInterests(trip.id)
                    db.tripDao().insertInterests(dto.interestEntities(trip.id))
                    db.itineraryItemDao().deleteForTrip(trip.id)
                    db.itineraryItemDao().insertAll(dto.itemEntities(trip.id, knownPlaces))
                    db.expenseDao().deleteForTrip(trip.id)
                    db.expenseDao().insertAll(dto.expenseEntities(trip.id, now))
                }.onFailure { Log.w(TAG, "Skipping trip ${trip.id}", it) }
            }
        }
    }

    // ---------- Favorites ----------

    private suspend fun syncFavorites(uid: String) {
        val destinations = firebase.getReference(FirebasePaths.favoriteDestinations(uid)).valueFlow()
        val places = firebase.getReference(FirebasePaths.favoritePlaces(uid)).valueFlow()
        combine(destinations, places, catalogVersion.filter { it > 0 || hasCatalog() }) { d, p, _ -> d to p }
            .conflate()
            .catch { Log.w(TAG, "Favorite sync stopped", it) }
            .collect { (d, p) -> runCatching { writeFavorites(uid, d, p) }.onFailure { Log.w(TAG, "Writing favorites failed", it) } }
    }

    private suspend fun writeFavorites(uid: String, destinationSnapshot: DataSnapshot, placeSnapshot: DataSnapshot) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            val knownDestinations = db.destinationDao().allIds().toSet()
            val knownPlaces = db.placeDao().allIds().toSet()
            val favoriteDestinations = destinationSnapshot.children.mapNotNull { child ->
                val id = child.key ?: return@mapNotNull null
                val dto = child.readOrNull<FavoriteDto>() ?: return@mapNotNull null
                FavoriteDestinationEntity(uid, id, dto.addedAt.takeIf { it > 0 } ?: now)
            }.filter { it.destinationId in knownDestinations }
            val favoritePlaces = placeSnapshot.children.mapNotNull { child ->
                val id = child.key ?: return@mapNotNull null
                val dto = child.readOrNull<FavoriteDto>() ?: return@mapNotNull null
                FavoritePlaceEntity(uid, id, dto.addedAt.takeIf { it > 0 } ?: now)
            }.filter { it.placeId in knownPlaces }
            val dao = db.favoriteDao()
            dao.deleteAllDestinations(uid)
            dao.deleteAllPlaces(uid)
            dao.insertDestinations(favoriteDestinations)
            dao.insertPlaces(favoritePlaces)
        }
    }

    private suspend fun hasCatalog(): Boolean = runCatching { db.destinationDao().count() > 0 }.getOrDefault(false)

    private companion object {
        const val TAG = "FirebaseSync"
        const val MAX_RETRIES = 3L
        const val RETRY_DELAY_MS = 500L
    }
}
