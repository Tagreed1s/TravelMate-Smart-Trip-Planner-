package com.travelmate.ui.screens.itinerary

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.travelmate.R
import com.travelmate.core.Formatters
import com.travelmate.core.asString
import com.travelmate.domain.model.Trip
import com.travelmate.ui.components.BudgetBar
import com.travelmate.ui.components.DayPills
import com.travelmate.ui.components.EmptyState
import com.travelmate.ui.components.TMPrimaryButton
import com.travelmate.ui.components.TMSecondaryButton
import com.travelmate.ui.components.TMTextField
import com.travelmate.ui.components.TMTopBar
import com.travelmate.ui.components.dotJoin
import com.travelmate.ui.components.readableWidth
import com.travelmate.ui.screens.addactivity.AddActivityRoute
import com.travelmate.ui.theme.AmbientBackground
import com.travelmate.ui.theme.NumberStyle
import com.travelmate.ui.theme.Spacing
import com.travelmate.ui.theme.TravelMateTheme

/**
 * Route: daily_itinerary/{tripId}. Day tabs, the day's timeline (remove with the delete icon or a swipe),
 * Add activity, the budget bar, and the View map and Cost summary buttons from the Milestone 2 design.
 */
@Composable
fun DailyItineraryRoute(
    onBack: () -> Unit,
    onOpenMap: (tripId: String, day: Int) -> Unit,
    onOpenCostSummary: (String) -> Unit,
    viewModel: DailyItineraryViewModel = viewModel(factory = DailyItineraryViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnBack by rememberUpdatedState(onBack)
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DailyItineraryEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text.asString(context))
                DailyItineraryEffect.TripDeleted -> currentOnBack()
            }
        }
    }

    DailyItineraryScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onOpenMap = onOpenMap,
        onOpenCostSummary = onOpenCostSummary,
        snackbarHostState = snackbarHostState,
        // Add Activity has its own ViewModel, so the Route creates it and the Screen only decides when to show it.
        addActivitySheet = { tripId, day ->
            AddActivityRoute(
                tripId = tripId,
                day = day,
                onDismiss = { viewModel.onEvent(DailyItineraryEvent.AddActivityDismissed) },
            )
        },
    )
}

/** Stateless: loading, error, not found, or the itinerary, plus its sheet and dialogs. */
@Composable
fun DailyItineraryScreen(
    state: DailyItineraryUiState,
    onEvent: (DailyItineraryEvent) -> Unit,
    onBack: () -> Unit,
    onOpenMap: (tripId: String, day: Int) -> Unit,
    onOpenCostSummary: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    addActivitySheet: @Composable (tripId: String, day: Int) -> Unit = { _, _ -> },
) {
    AmbientBackground {
        val trip = state.trip
        when {
            state.loading || state.deleting -> CircularProgressIndicator(
                color = TravelMateTheme.colors.primary,
                modifier = Modifier.align(Alignment.Center),
            )
            state.error != null -> MessageWithBack(onBack) {
                EmptyState(
                    icon = Icons.Rounded.CloudOff,
                    title = stringResource(R.string.could_not_load_trip),
                    message = state.error?.asString(),
                )
            }
            state.notFound || trip == null -> MessageWithBack(onBack) {
                EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = stringResource(R.string.trip_not_found),
                    message = stringResource(R.string.itinerary_not_found_message),
                    actionLabel = stringResource(R.string.action_go_back),
                    onAction = onBack,
                )
            }
            else -> DailyItineraryContent(
                state = state,
                trip = trip,
                onEvent = onEvent,
                onBack = onBack,
                onOpenMap = { onOpenMap(trip.id, state.selectedDay) },
                onOpenCostSummary = { onOpenCostSummary(trip.id) },
                snackbarHostState = snackbarHostState,
            )
        }
    }

    val trip = state.trip
    if (state.showAddActivity && trip != null) {
        addActivitySheet(trip.id, state.selectedDay)
    }
    if (state.showRenameDialog && trip != null) {
        RenameTripDialog(
            initialName = trip.name,
            onDismiss = { onEvent(DailyItineraryEvent.RenameDismissed) },
            onConfirm = { onEvent(DailyItineraryEvent.RenameConfirmed(it)) },
        )
    }
    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { onEvent(DailyItineraryEvent.DeleteDismissed) },
            containerColor = TravelMateTheme.colors.surface,
            title = { Text(stringResource(R.string.itinerary_delete_title), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.trip_delete_message)) },
            confirmButton = {
                TextButton(onClick = { onEvent(DailyItineraryEvent.DeleteConfirmed) }) {
                    Text(stringResource(R.string.action_delete), color = TravelMateTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(DailyItineraryEvent.DeleteDismissed) }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun DailyItineraryContent(
    state: DailyItineraryUiState,
    trip: Trip,
    onEvent: (DailyItineraryEvent) -> Unit,
    onBack: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenCostSummary: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    // In landscape on a phone the pinned budget bar and buttons left room for only one item, so on a short
    // screen they move to the end of the list instead of being pinned.
    val shortScreen = LocalConfiguration.current.screenHeightDp < SHORT_SCREEN_DP
    val actions: @Composable () -> Unit = {
        ItineraryActions(
            totalSar = state.cost?.totalSar ?: trip.totalCostSar,
            budgetSar = trip.budgetSar,
            onOpenMap = onOpenMap,
            onOpenCostSummary = onOpenCostSummary,
        )
    }
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TMTopBar(
                title = trip.name,
                subtitle = dotJoin(
                    Formatters.dateRange(trip.startDate, trip.endDate),
                    pluralStringResource(R.plurals.travelers_count, trip.travelers, trip.travelers),
                ),
                onBack = onBack,
                actions = {
                    TripMenu(
                        onRename = { onEvent(DailyItineraryEvent.RenameClicked) },
                        onDelete = { onEvent(DailyItineraryEvent.DeleteClicked) },
                    )
                },
            )
        },
        bottomBar = {
            if (!shortScreen) {
                Box(
                    Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = Spacing.gutter, vertical = Spacing.sm),
                ) { actions() }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).readableWidth()) {
            DayPills(
                days = trip.days,
                startDate = trip.startDate,
                selectedDay = state.selectedDay,
                onSelect = { onEvent(DailyItineraryEvent.DaySelected(it)) },
            )
            AnimatedContent(
                targetState = state.selectedDay,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                label = "day",
                modifier = Modifier.weight(1f),
            ) { day ->
                Column(Modifier.fillMaxSize()) {
                    DayHeader(trip = trip, day = day, dayCostSar = state.dayCosts[day])
                    val items = trip.itemsForDay(day)
                    if (items.isEmpty()) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = Spacing.gutter, vertical = Spacing.sm),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                        ) {
                            EmptyState(
                                icon = Icons.Rounded.EventBusy,
                                title = stringResource(R.string.itinerary_empty_day_title),
                                message = stringResource(R.string.itinerary_empty_day_message),
                                actionLabel = stringResource(R.string.itinerary_add_activity),
                                onAction = { onEvent(DailyItineraryEvent.AddActivityClicked) },
                            )
                            if (shortScreen) Box(Modifier.navigationBarsPadding()) { actions() }
                        }
                    } else {
                        DayTimeline(
                            items = items,
                            placesById = state.placesById,
                            onRemove = { onEvent(DailyItineraryEvent.RemoveItem(it)) },
                            contentPadding = PaddingValues(horizontal = Spacing.gutter, vertical = Spacing.sm),
                            footer = {
                                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                    TMSecondaryButton(
                                        text = stringResource(R.string.itinerary_add_activity),
                                        onClick = { onEvent(DailyItineraryEvent.AddActivityClicked) },
                                        icon = Icons.Rounded.Add,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    if (shortScreen) Box(Modifier.navigationBarsPadding()) { actions() }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Budget bar with the View map and Cost summary buttons from the Milestone 2 design. */
@Composable
private fun ItineraryActions(totalSar: Int, budgetSar: Int, onOpenMap: () -> Unit, onOpenCostSummary: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        BudgetBar(totalSar = totalSar, budgetSar = budgetSar, onClick = onOpenCostSummary)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            TMSecondaryButton(
                text = stringResource(R.string.itinerary_view_map),
                onClick = onOpenMap,
                icon = Icons.Rounded.Map,
                modifier = Modifier.weight(1f),
            )
            TMPrimaryButton(
                text = stringResource(R.string.itinerary_cost_summary),
                onClick = onOpenCostSummary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DayHeader(trip: Trip, day: Int, dayCostSar: Int?) {
    val colors = TravelMateTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.gutter, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                R.string.itinerary_day_header,
                day,
                Formatters.weekdayDayMonth(trip.startDate.plusDays((day - 1).toLong())),
            ),
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (dayCostSar != null) {
            Text(Formatters.money(dayCostSar), style = NumberStyle, color = colors.textSecondary)
        }
    }
}

@Composable
private fun TripMenu(onRename: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.cd_trip_options), tint = TravelMateTheme.colors.textPrimary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.itinerary_rename)) }, onClick = { expanded = false; onRename() })
            DropdownMenuItem(
                text = { Text(stringResource(R.string.itinerary_delete), color = TravelMateTheme.colors.error) },
                onClick = { expanded = false; onDelete() },
            )
        }
    }
}

@Composable
private fun RenameTripDialog(initialName: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    val canSave = name.isNotBlank()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TravelMateTheme.colors.surface,
        title = { Text(stringResource(R.string.itinerary_rename), style = MaterialTheme.typography.headlineSmall) },
        text = {
            TMTextField(
                value = name,
                onValueChange = { name = it.take(MAX_TRIP_NAME) },
                label = stringResource(R.string.itinerary_trip_name),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (canSave) onConfirm(name) }),
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(name) }, enabled = canSave) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun MessageWithBack(onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TMTopBar(title = "", onBack = onBack)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { content() }
    }
}

private const val MAX_TRIP_NAME = 60

/** Below this height (a phone in landscape) the itinerary actions scroll with the list. */
private const val SHORT_SCREEN_DP = 480
