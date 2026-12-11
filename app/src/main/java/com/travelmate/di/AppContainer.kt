package com.travelmate.di

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import com.travelmate.TravelMateApp
import com.travelmate.data.local.TravelMateDatabase
import com.travelmate.data.repository.AuthRepository
import com.travelmate.data.repository.CatalogRepository
import com.travelmate.data.repository.FavoriteRepository
import com.travelmate.data.repository.FirebaseAuthRepository
import com.travelmate.data.repository.RoomCatalogRepository
import com.travelmate.data.repository.RoomFavoriteRepository
import com.travelmate.data.repository.RoomTripRepository
import com.travelmate.data.repository.TripRepository
import com.travelmate.data.sync.FirebaseSync
import com.travelmate.domain.usecase.CalculateTripCostUseCase
import com.travelmate.domain.usecase.EditItineraryUseCase
import com.travelmate.domain.usecase.GenerateItineraryUseCase
import com.travelmate.domain.usecase.ScheduleDayUseCase
import com.travelmate.domain.usecase.SuggestBudgetUseCase
import com.travelmate.domain.usecase.ValidateTripInputUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Manual dependency injection: one instance per app, built in [TravelMateApp]. */
class AppContainer(application: Application) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Use cases (plain Kotlin, unit tested).
    val validateTripInput = ValidateTripInputUseCase()
    val scheduleDay = ScheduleDayUseCase()
    val calculateTripCost = CalculateTripCostUseCase()
    val suggestBudget = SuggestBudgetUseCase(calculateTripCost)
    val generateItinerary = GenerateItineraryUseCase(scheduleDay, calculateTripCost)
    val editItinerary = EditItineraryUseCase(scheduleDay, calculateTripCost)

    // Data: Room is what the screens read, Firebase is the online copy, FirebaseSync keeps them in step.
    val database: TravelMateDatabase = TravelMateDatabase.build(application)
    val authRepository: AuthRepository = FirebaseAuthRepository(Firebase.auth, Firebase.database)
    val firebaseSync = FirebaseSync(database, Firebase.database, authRepository, appScope)
    val catalogRepository: CatalogRepository = RoomCatalogRepository(database, firebaseSync)
    val tripRepository: TripRepository =
        RoomTripRepository(database, Firebase.database, authRepository, calculateTripCost)
    val favoriteRepository: FavoriteRepository = RoomFavoriteRepository(database, Firebase.database, authRepository)
}

/** Gives ViewModel initializers access to the container: `initializer { XViewModel(appContainer().repo) }`. */
fun CreationExtras.appContainer(): AppContainer = (this[APPLICATION_KEY] as TravelMateApp).container
