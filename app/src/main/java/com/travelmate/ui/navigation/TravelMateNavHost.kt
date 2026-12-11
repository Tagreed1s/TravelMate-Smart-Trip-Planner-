package com.travelmate.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.travelmate.di.AppContainer
import com.travelmate.ui.screens.auth.ForgotPasswordRoute
import com.travelmate.ui.screens.auth.LoginRoute
import com.travelmate.ui.screens.auth.SignUpRoute
import com.travelmate.ui.screens.cost.TripCostSummaryRoute
import com.travelmate.ui.screens.createtrips.CreateTripRoute
import com.travelmate.ui.screens.destination.DestinationDetailsRoute
import com.travelmate.ui.screens.explore.ExploreRoute
import com.travelmate.ui.screens.itinerary.DailyItineraryRoute
import com.travelmate.ui.screens.map.MapRoute
import com.travelmate.ui.screens.profile.ProfileRoute
import com.travelmate.ui.screens.saved.SavedRoute
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * The navigation graph: one composable() per screen route from [Screen].
 *
 * Auth gate: the app starts at Explore when a user is signed in, otherwise at Login.
 * When the user becomes null (log out), the back stack is cleared and Login is shown.
 */
@Composable
fun TravelMateNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val authRepository = container.authRepository
    val startDestination = remember {
        if (authRepository.currentUser.value != null) Screen.Explore.route else Screen.Login.route
    }

    LaunchedEffect(navController) {
        authRepository.currentUser.map { it != null }.distinctUntilChanged().collect { signedIn ->
            val currentRoute = navController.currentDestination?.route ?: return@collect
            val onAuthScreen = currentRoute in setOf(Screen.Login.route, Screen.SignUp.route, Screen.ForgotPassword.route)
            if (!signedIn && !onAuthScreen) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }
    }

    // After log in or sign up: Explore becomes the only screen in the back stack.
    val goToExplore = {
        navController.navigate(Screen.Explore.route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    MainScaffold(navController) { bottomBarPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn(tween(250)) },
            exitTransition = { fadeOut(tween(250)) },
        ) {
            composable(Screen.Login.route) {
                LoginRoute(
                    onSignedIn = goToExplore,
                    onSignUp = { navController.navigate(Screen.SignUp.route) { launchSingleTop = true } },
                    onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) { launchSingleTop = true } },
                )
            }
            composable(Screen.SignUp.route) {
                SignUpRoute(
                    onSignedUp = goToExplore,
                    onLogIn = {
                        // Back to the Login screen when it is under Sign Up, otherwise open it.
                        if (!navController.popBackStack(Screen.Login.route, inclusive = false)) {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    },
                )
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordRoute(onBack = { navController.popBackStack() })
            }
            composable(Screen.Explore.route) {
                ExploreRoute(
                    contentPadding = bottomBarPadding,
                    onOpenDestination = { navController.navigate(Screen.DestinationDetails.createRoute(it)) },
                    onPlanTrip = { navController.navigate(Screen.CreateTrip.createRoute(it)) },
                    onOpenProfile = { navController.navigateToTab(TopLevelTab.PROFILE) },
                )
            }
            composable(
                route = Screen.DestinationDetails.route,
                arguments = listOf(navArgument(NavArgs.DESTINATION_ID) { type = NavType.StringType }),
            ) {
                DestinationDetailsRoute(
                    onBack = { navController.popBackStack() },
                    onPlanTrip = { navController.navigate(Screen.CreateTrip.createRoute(it)) },
                )
            }
            composable(
                route = Screen.CreateTrip.route,
                arguments = listOf(navArgument(NavArgs.DESTINATION_ID) { type = NavType.StringType }),
            ) {
                CreateTripRoute(
                    onBack = { navController.popBackStack() },
                    onTripCreated = { tripId ->
                        // Back from the new plan returns to where planning started, not to the form.
                        navController.navigate(Screen.DailyItinerary.createRoute(tripId)) {
                            popUpTo(Screen.CreateTrip.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(
                route = Screen.DailyItinerary.route,
                arguments = listOf(navArgument(NavArgs.TRIP_ID) { type = NavType.StringType }),
            ) {
                DailyItineraryRoute(
                    onBack = { navController.popBackStack() },
                    onOpenMap = { tripId, day -> navController.navigate(Screen.TripMap.createRoute(tripId, day)) },
                    onOpenCostSummary = { navController.navigate(Screen.TripCostSummary.createRoute(it)) },
                )
            }
            composable(
                route = Screen.TripMap.route,
                arguments = listOf(
                    navArgument(NavArgs.TRIP_ID) { type = NavType.StringType },
                    navArgument(NavArgs.DAY) {
                        type = NavType.IntType
                        defaultValue = 1
                    },
                ),
            ) {
                MapRoute(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.TripCostSummary.route,
                arguments = listOf(navArgument(NavArgs.TRIP_ID) { type = NavType.StringType }),
            ) {
                TripCostSummaryRoute(onBack = { navController.popBackStack() })
            }
            composable(Screen.Saved.route) {
                SavedRoute(
                    contentPadding = bottomBarPadding,
                    onOpenTrip = { navController.navigate(Screen.DailyItinerary.createRoute(it)) },
                    onOpenDestination = { navController.navigate(Screen.DestinationDetails.createRoute(it)) },
                    onExplore = { navController.navigateToTab(TopLevelTab.EXPLORE) },
                )
            }
            composable(Screen.Profile.route) {
                ProfileRoute(contentPadding = bottomBarPadding)
            }
        }
    }
}

