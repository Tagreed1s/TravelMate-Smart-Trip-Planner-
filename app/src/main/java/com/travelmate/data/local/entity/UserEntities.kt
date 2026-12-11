package com.travelmate.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** The signed-in traveller (M3-A table User). The password stays in Firebase Authentication. */
@Entity(tableName = "User", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    /** Firebase Auth uid. */
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val createdAt: Long,
)

/** A destination the user saved (junction of User and Destination). */
@Entity(
    tableName = "FavoriteDestination",
    primaryKeys = ["userId", "destinationId"],
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = DestinationEntity::class, parentColumns = ["id"], childColumns = ["destinationId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("destinationId")],
)
data class FavoriteDestinationEntity(
    val userId: String,
    val destinationId: String,
    val addedAt: Long,
)

/** A place the user saved (junction of User and Place). */
@Entity(
    tableName = "FavoritePlace",
    primaryKeys = ["userId", "placeId"],
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PlaceEntity::class, parentColumns = ["id"], childColumns = ["placeId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("placeId")],
)
data class FavoritePlaceEntity(
    val userId: String,
    val placeId: String,
    val addedAt: Long,
)
