package com.travelmate.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.google.android.gms.tasks.Task
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.travelmate.data.dto.distinctPlaceCount
import com.travelmate.data.dto.toWriteMap
import com.travelmate.data.firebase.FirebasePaths
import com.travelmate.data.local.TravelMateDatabase
import com.travelmate.data.local.toDomain
import com.travelmate.data.local.toEntity
import com.travelmate.data.local.toInterestEntities
import com.travelmate.data.local.toItemEntities
import com.travelmate.domain.model.Expense
import com.travelmate.domain.model.ItineraryItem
import com.travelmate.domain.model.Trip
import com.travelmate.domain.model.TripCost
import com.travelmate.domain.usecase.CalculateTripCostUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

interface TripRepository {
    /** The signed-in user's trips, newest updatedAt first. */
    fun trips(): Flow<List<Trip>>
    fun trip(tripId: String): Flow<Trip?>

    /** Saves a new trip and returns its id. */
    suspend fun createTrip(trip: Trip): Result<String>

    /** Replaces all items of a trip (Daily Itinerary remove, Add Activity). */
    suspend fun replaceItems(tripId: String, items: List<ItineraryItem>, cost: TripCost): Result<Unit>

    /** Adds or updates one expense. Returns the expense id. */
    suspend fun saveExpense(tripId: String, expense: Expense, totalCostSar: Int): Result<String>

    /** Removes one expense. */
    suspend fun deleteExpense(tripId: String, expenseId: String, totalCostSar: Int): Result<Unit>

    suspend fun renameTrip(tripId: String, name: String): Result<Unit>

    suspend fun deleteTrip(tripId: String): Result<Unit>
}

/**
 * Trips are read from Room (Trip, TripInterest, ItineraryItem, Expense joined in TripWithDetails), so they
 * open after a restart and without internet.
 *
 * Every change is written in three steps:
 * 1. Firebase /users/{uid}/trips/{tripId}: the local Firebase cache takes it at once and sends it when online.
 * 2. Room: the screens that observe the trip redraw immediately.
 * 3. A short wait for the server, so fast errors (for example permission denied) are reported. Offline the
 *    wait just ends and the write stays queued.
 * FirebaseSync later copies the server version back into Room, which also brings in changes from other phones.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomTripRepository(
    private val db: TravelMateDatabase,
    private val firebase: FirebaseDatabase,
    private val authRepository: AuthRepository,
    private val calculateTripCost: CalculateTripCostUseCase,
) : TripRepository {

    private val uidFlow = authRepository.currentUser.map { it?.uid }.distinctUntilChanged()

    override fun trips(): Flow<List<Trip>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            db.tripDao().observeTrips(uid).map { rows -> rows.mapNotNull { it.toDomain(calculateTripCost) } }
        }
    }

    override fun trip(tripId: String): Flow<Trip?> = uidFlow.flatMapLatest { uid ->
        if (uid == null) flowOf(null) else db.tripDao().observeTrip(uid, tripId).map { it?.toDomain(calculateTripCost) }
    }

    override suspend fun createTrip(trip: Trip): Result<String> = runCatching {
        val uid = requireUid()
        val ref = firebase.getReference(FirebasePaths.trips(uid)).push()
        val tripId = requireNotNull(ref.key)
        val items = trip.items.map { it.copy(id = requireNotNull(ref.child("items").push().key)) }
        val saved = trip.copy(id = tripId, items = items)
        val task = ref.setValue(saved.toWriteMap())
        localWrite("create trip") {
            val now = System.currentTimeMillis()
            db.tripDao().upsert(saved.toEntity(uid, now))
            db.tripDao().insertInterests(saved.interests.toInterestEntities(tripId))
            db.itineraryItemDao().insertAll(items.toItemEntities(tripId))
        }
        task.awaitBriefly()
        tripId
    }

    override suspend fun replaceItems(
        tripId: String,
        items: List<ItineraryItem>,
        cost: TripCost,
    ): Result<Unit> = runCatching {
        val task = tripRef(tripId).updateChildren(
            mapOf(
                "items" to items.toWriteMap(),
                "totalCostSar" to cost.totalSar,
                "placesCount" to items.distinctPlaceCount(),
                "updatedAt" to ServerValue.TIMESTAMP,
            ),
        )
        localWrite("replace items") {
            db.itineraryItemDao().deleteForTrip(tripId)
            db.itineraryItemDao().insertAll(items.toItemEntities(tripId))
            db.tripDao().touch(tripId, System.currentTimeMillis())
        }
        task.awaitBriefly()
    }

    override suspend fun saveExpense(tripId: String, expense: Expense, totalCostSar: Int): Result<String> = runCatching {
        val ref = tripRef(tripId)
        val expenseId = expense.id.ifBlank { requireNotNull(ref.child("expenses").push().key) }
        val saved = expense.copy(id = expenseId)
        val task = ref.updateChildren(
            mapOf(
                "expenses/$expenseId" to saved.toWriteMap(),
                "totalCostSar" to totalCostSar,
                "updatedAt" to ServerValue.TIMESTAMP,
            ),
        )
        localWrite("save expense") {
            val now = System.currentTimeMillis()
            db.expenseDao().upsert(saved.toEntity(tripId, now))
            db.tripDao().touch(tripId, now)
        }
        task.awaitBriefly()
        expenseId
    }

    override suspend fun deleteExpense(tripId: String, expenseId: String, totalCostSar: Int): Result<Unit> = runCatching {
        // A null value in a multi-path update deletes that child.
        val update = hashMapOf<String, Any?>(
            "expenses/$expenseId" to null,
            "totalCostSar" to totalCostSar,
            "updatedAt" to ServerValue.TIMESTAMP,
        )
        val task = tripRef(tripId).updateChildren(update)
        localWrite("delete expense") {
            db.expenseDao().deleteById(expenseId)
            db.tripDao().touch(tripId, System.currentTimeMillis())
        }
        task.awaitBriefly()
    }

    override suspend fun renameTrip(tripId: String, name: String): Result<Unit> = runCatching {
        val clean = name.trim().take(MAX_NAME)
        require(clean.isNotEmpty()) { "Enter a name" }
        val task = tripRef(tripId).updateChildren(mapOf("name" to clean, "updatedAt" to ServerValue.TIMESTAMP))
        localWrite("rename trip") { db.tripDao().rename(tripId, clean, System.currentTimeMillis()) }
        task.awaitBriefly()
    }

    override suspend fun deleteTrip(tripId: String): Result<Unit> = runCatching {
        val task = tripRef(tripId).removeValue()
        localWrite("delete trip") { db.tripDao().deleteById(tripId) }
        task.awaitBriefly()
    }

    /**
     * Writes to Room in one transaction. A failure here is logged, not shown: the change is already in
     * Firebase, and FirebaseSync will copy it into Room.
     */
    private suspend fun localWrite(what: String, block: suspend () -> Unit) {
        runCatching { db.withTransaction { block() } }.onFailure { Log.w(TAG, "Room write failed: $what", it) }
    }

    private fun tripRef(tripId: String) = firebase.getReference(FirebasePaths.trip(requireUid(), tripId))

    private fun requireUid(): String =
        authRepository.currentUser.value?.uid ?: throw IllegalStateException("Not signed in")

    /** Reports fast server errors; gives up waiting (the write stays queued) when offline. */
    private suspend fun Task<Void>.awaitBriefly() {
        withTimeoutOrNull(WRITE_CONFIRM_TIMEOUT_MS) { await() }
    }

    private companion object {
        const val TAG = "TripRepository"
        const val WRITE_CONFIRM_TIMEOUT_MS = 2_000L
        const val MAX_NAME = 60
    }
}
