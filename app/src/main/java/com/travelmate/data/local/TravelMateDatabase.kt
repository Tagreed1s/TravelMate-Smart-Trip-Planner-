package com.travelmate.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.travelmate.data.local.dao.DestinationDao
import com.travelmate.data.local.dao.ExpenseDao
import com.travelmate.data.local.dao.FavoriteDao
import com.travelmate.data.local.dao.ItineraryItemDao
import com.travelmate.data.local.dao.PlaceDao
import com.travelmate.data.local.dao.TripDao
import com.travelmate.data.local.dao.UserDao
import com.travelmate.data.local.entity.DestinationEntity
import com.travelmate.data.local.entity.DestinationImageEntity
import com.travelmate.data.local.entity.DestinationTipEntity
import com.travelmate.data.local.entity.ExpenseEntity
import com.travelmate.data.local.entity.FavoriteDestinationEntity
import com.travelmate.data.local.entity.FavoritePlaceEntity
import com.travelmate.data.local.entity.ItineraryItemEntity
import com.travelmate.data.local.entity.PlaceEntity
import com.travelmate.data.local.entity.TripEntity
import com.travelmate.data.local.entity.TripInterestEntity
import com.travelmate.data.local.entity.UserEntity

/**
 * The app's local database: the 11 tables of the Milestone 3-A design.
 * Every screen reads from here (through a repository and a ViewModel), so data is still there after the app
 * is closed and reopened, also without internet. FirebaseSync keeps it in step with Firebase.
 */
@Database(
    entities = [
        UserEntity::class,
        DestinationEntity::class,
        DestinationImageEntity::class,
        DestinationTipEntity::class,
        PlaceEntity::class,
        TripEntity::class,
        TripInterestEntity::class,
        ItineraryItemEntity::class,
        ExpenseEntity::class,
        FavoriteDestinationEntity::class,
        FavoritePlaceEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TravelMateDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun destinationDao(): DestinationDao
    abstract fun placeDao(): PlaceDao
    abstract fun tripDao(): TripDao
    abstract fun itineraryItemDao(): ItineraryItemDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        private const val NAME = "travelmate.db"

        fun build(context: Context): TravelMateDatabase =
            Room.databaseBuilder(context.applicationContext, TravelMateDatabase::class.java, NAME).build()
    }
}
