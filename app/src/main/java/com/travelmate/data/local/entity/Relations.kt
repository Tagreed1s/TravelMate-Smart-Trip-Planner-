package com.travelmate.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/** A destination with its gallery and tips, read in one query (Destination Details). */
data class DestinationWithDetails(
    @Embedded val destination: DestinationEntity,
    @Relation(parentColumn = "id", entityColumn = "destinationId")
    val images: List<DestinationImageEntity>,
    @Relation(parentColumn = "id", entityColumn = "destinationId")
    val tips: List<DestinationTipEntity>,
)

/** An itinerary item with its place (the place gives the type, name and photo). */
data class ItemWithPlace(
    @Embedded val item: ItineraryItemEntity,
    @Relation(parentColumn = "placeId", entityColumn = "id")
    val place: PlaceEntity?,
)

/** A trip with everything the trip screens need: destination, interests, items with places, expenses. */
data class TripWithDetails(
    @Embedded val trip: TripEntity,
    @Relation(parentColumn = "destinationId", entityColumn = "id")
    val destination: DestinationEntity?,
    @Relation(parentColumn = "id", entityColumn = "tripId")
    val interests: List<TripInterestEntity>,
    @Relation(entity = ItineraryItemEntity::class, parentColumn = "id", entityColumn = "tripId")
    val items: List<ItemWithPlace>,
    @Relation(parentColumn = "id", entityColumn = "tripId")
    val expenses: List<ExpenseEntity>,
)
