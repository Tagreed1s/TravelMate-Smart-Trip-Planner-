package com.travelmate.data.repository

import com.travelmate.data.local.TravelMateDatabase
import com.travelmate.data.local.toDomain
import com.travelmate.data.sync.CatalogStatus
import com.travelmate.data.sync.FirebaseSync
import com.travelmate.domain.model.Destination
import com.travelmate.domain.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

interface CatalogRepository {
    /** Sorted by sortOrder, then name. */
    fun destinations(): Flow<List<Destination>>
    fun destination(id: String): Flow<Destination?>
    fun places(destinationId: String): Flow<List<Place>>
}

/**
 * Reads the travel catalog from Room (Destination, DestinationImage, DestinationTip, Place).
 * [FirebaseSync] fills those tables from Firebase. While the tables are still empty the flows wait for the
 * first download, and if that download fails they throw so the screen can show its error state and Retry.
 */
class RoomCatalogRepository(
    private val db: TravelMateDatabase,
    private val sync: FirebaseSync,
) : CatalogRepository {

    override fun destinations(): Flow<List<Destination>> =
        db.destinationDao().observeAll()
            .map { rows -> rows.map { it.toDomain() } }
            .waitForCatalog(isEmpty = { it.isEmpty() })

    override fun destination(id: String): Flow<Destination?> =
        db.destinationDao().observeById(id)
            .map { it?.toDomain() }
            .waitForCatalog(isEmpty = { it == null })
            .distinctUntilChanged()

    override fun places(destinationId: String): Flow<List<Place>> =
        db.placeDao().observeByDestination(destinationId)
            .map { rows -> rows.map { it.toDomain() } }
            .waitForCatalog(isEmpty = { it.isEmpty() })

    /**
     * Data in Room is shown at once (also offline). An empty result is held back until the catalog
     * download has finished, so screens keep their loading state instead of flashing "nothing here".
     */
    private fun <T> Flow<T>.waitForCatalog(isEmpty: (T) -> Boolean): Flow<T> =
        combine(this, sync.catalogStatus) { value, status ->
            when {
                !isEmpty(value) || status is CatalogStatus.Ready -> Shown(value)
                status is CatalogStatus.Failed -> throw status.error
                else -> null
            }
        }
            .filterNotNull()
            .map { it.value }
            .onStart { sync.retryCatalogIfFailed() }

    /** Wraps a value so that a real null (destination not found) is not mistaken for "still loading". */
    private class Shown<T>(val value: T)
}
