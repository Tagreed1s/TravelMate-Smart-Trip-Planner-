package com.travelmate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One trip a user planned (M3-A table Trip). Totals and the destination name are not stored: they are joined or calculated. */
@Entity(
    tableName = "Trip",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        // RESTRICT: a destination that is still used by a trip cannot be removed from the catalog.
        ForeignKey(entity = DestinationEntity::class, parentColumns = ["id"], childColumns = ["destinationId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("userId"), Index("destinationId")],
)
data class TripEntity(
    /** Firebase push key, created on the phone. */
    @PrimaryKey val id: String,
    val userId: String,
    val destinationId: String,
    val name: String,
    /** ISO date, for example 2026-11-26. */
    val startDate: String,
    val days: Int,
    val travelers: Int,
    val budgetSar: Int,
    val createdAt: Long,
    val updatedAt: Long,
)

/** One place type the user picked for a trip (M3-A table TripInterest). */
@Entity(
    tableName = "TripInterest",
    primaryKeys = ["tripId", "type"],
    foreignKeys = [
        ForeignKey(entity = TripEntity::class, parentColumns = ["id"], childColumns = ["tripId"], onDelete = ForeignKey.CASCADE),
    ],
)
data class TripInterestEntity(
    val tripId: String,
    val type: String,
)

/** One place on one day of a trip (junction of Trip and Place, M3-A table ItineraryItem). */
@Entity(
    tableName = "ItineraryItem",
    foreignKeys = [
        ForeignKey(entity = TripEntity::class, parentColumns = ["id"], childColumns = ["tripId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PlaceEntity::class, parentColumns = ["id"], childColumns = ["placeId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [
        Index("tripId"),
        Index("placeId"),
        Index(value = ["tripId", "day", "visitOrder"], unique = true),
    ],
)
data class ItineraryItemEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val placeId: String,
    /** 1-based day of the trip. */
    val day: Int,
    /** 0-based position within the day ("order" is an SQL keyword). */
    val visitOrder: Int,
    /** Minutes after midnight, 540 = 09:00. */
    val startMin: Int,
    val endMin: Int,
    /** Price per person when the place was added (snapshot). */
    val priceSar: Int,
)

/** A cost the user enters for a trip, such as flights (M3-A table Expense). [category] holds an ExpenseCategory name. */
@Entity(
    tableName = "Expense",
    foreignKeys = [
        ForeignKey(entity = TripEntity::class, parentColumns = ["id"], childColumns = ["tripId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("tripId")],
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val category: String,
    val title: String,
    /** Amount for the whole group, SAR. */
    val amountSar: Int,
    val createdAt: Long,
)
