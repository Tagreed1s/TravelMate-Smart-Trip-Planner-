package com.travelmate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One city of the travel catalog (M3-A table Destination). Copied from Firebase /catalog by the sync. */
@Entity(
    tableName = "Destination",
    indices = [Index(value = ["name"], unique = true), Index("sortOrder")],
)
data class DestinationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val country: String,
    val summary: String,
    val description: String,
    val heroImageUrl: String,
    val rating: Double,
    val reviewCount: Int = 0,
    val bestTimeToVisit: String,
    val weatherRange: String,
    /** Per person per day, SAR. */
    val dailySpendMinSar: Int,
    val dailySpendMaxSar: Int,
    /** Mid-range room for 2 people per night, SAR. */
    val accommodationPerNightSar: Int,
    /** Local transport for the whole group per day, SAR. */
    val transportPerDaySar: Int,
    val lat: Double,
    val lng: Double,
    val sortOrder: Int,
)

/** One gallery photo of a destination (M3-A table DestinationImage). */
@Entity(
    tableName = "DestinationImage",
    primaryKeys = ["destinationId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["id"],
            childColumns = ["destinationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DestinationImageEntity(
    val destinationId: String,
    val position: Int,
    val url: String,
)

/** One travel tip of a destination (M3-A table DestinationTip). */
@Entity(
    tableName = "DestinationTip",
    primaryKeys = ["destinationId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["id"],
            childColumns = ["destinationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DestinationTipEntity(
    val destinationId: String,
    val position: Int,
    val text: String,
)

/** One attraction, restaurant, activity or event (M3-A table Place). [type] holds a PlaceType name. */
@Entity(
    tableName = "Place",
    foreignKeys = [
        ForeignKey(
            entity = DestinationEntity::class,
            parentColumns = ["id"],
            childColumns = ["destinationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("destinationId")],
)
data class PlaceEntity(
    @PrimaryKey val id: String,
    val destinationId: String,
    val type: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val rating: Double,
    /** Per person, SAR; 0 = free. */
    val priceSar: Int = 0,
    /** Typical visit length in minutes. */
    val durationMin: Int,
    val lat: Double,
    val lng: Double,
    val openingHours: String,
    /** Event dates as text; EVENT only. */
    val schedule: String?,
)
