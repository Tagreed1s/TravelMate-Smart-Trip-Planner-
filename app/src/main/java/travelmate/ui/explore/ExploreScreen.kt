package com.travelmate.ui.screens.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.travelmate.R
import com.travelmate.core.asString
import com.travelmate.ui.components.DestinationCard
import com.travelmate.ui.components.EmptyState
import com.travelmate.ui.components.TMTextField
import com.travelmate.ui.components.TMTopBar
import com.travelmate.ui.theme.AmbientBackground
import com.travelmate.ui.theme.Spacing
import com.travelmate.ui.theme.TravelMateTheme

/**
 * Route: explore (home tab). Destination list from Firebase with live search.
 * "Plan" on a card opens Create Trip; the avatar opens Profile.
 */
@Composable
fun ExploreRoute(
    contentPadding: PaddingValues,
    onOpenDestination: (String) -> Unit,
    onPlanTrip: (String) -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: ExploreViewModel = viewModel(factory = ExploreViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Hoisted so the scroll position survives tab switches and loading states.
    val listState = rememberLazyGridState()
    // A new search (or Clear search) starts at the top of the results. Coming back to the tab keeps the position.
    var lastQuery by rememberSaveable { mutableStateOf(state.query) }
    LaunchedEffect(state.query) {
        if (state.query != lastQuery) {
            lastQuery = state.query
            listState.scrollToItem(0)
        }
    }

    ExploreScreen(
        state = state,
        listState = listState,
        contentPadding = contentPadding,
        onEvent = viewModel::onEvent,
        onOpenDestination = onOpenDestination,
        onPlanTrip = onPlanTrip,
        onOpenProfile = onOpenProfile,
    )
}

@Composable
fun ExploreScreen(
    state: ExploreUiState,
    listState: LazyGridState,
    contentPadding: PaddingValues,
    onEvent: (ExploreEvent) -> Unit,
    onOpenDestination: (String) -> Unit,
    onPlanTrip: (String) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    AmbientBackground {
        Column(Modifier.fillMaxSize()) {
            TMTopBar(
                title = stringResource(
                    R.string.explore_greeting,
                    state.user?.firstName ?: stringResource(R.string.explore_default_name),
                ),
                avatarInitials = state.user?.initials ?: "?",
                onAvatarClick = onOpenProfile,
            )
            TMTextField(
                value = state.query,
                onValueChange = { onEvent(ExploreEvent.QueryChanged(it)) },
                placeholder = stringResource(R.string.explore_search_hint),
                leadingIcon = Icons.Rounded.Search,
                trailingIcon = if (state.query.isNotEmpty()) {
                    {
                        IconButton(onClick = { onEvent(ExploreEvent.ClearQuery) }) {
                            Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.explore_clear_search))
                        }
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier.padding(horizontal = Spacing.gutter),
            )
            Box(Modifier.weight(1f)) {
                when {
                    state.loading -> CircularProgressIndicator(
                        color = TravelMateTheme.colors.primary,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    state.error != null -> EmptyState(
                        icon = Icons.Rounded.CloudOff,
                        title = stringResource(R.string.explore_error_title),
                        message = state.error?.asString(),
                        actionLabel = stringResource(R.string.action_try_again),
                        onAction = { onEvent(ExploreEvent.Retry) },
                        modifier = Modifier.align(Alignment.Center),
                    )
                    state.filtered.isEmpty() -> EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = stringResource(R.string.explore_no_match_title),
                        message = stringResource(R.string.explore_no_match_message),
                        actionLabel = if (state.query.isNotEmpty()) stringResource(R.string.explore_clear_search) else null,
                        onAction = if (state.query.isNotEmpty()) ({ onEvent(ExploreEvent.ClearQuery) }) else null,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    // One column on a phone; two or three on a tablet or in landscape.
                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        state = listState,
                        contentPadding = PaddingValues(
                            start = Spacing.gutter,
                            end = Spacing.gutter,
                            top = Spacing.lg,
                            bottom = contentPadding.calculateBottomPadding() + Spacing.lg,
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                    ) {
                        items(state.filtered, key = { it.id }) { destination ->
                            DestinationCard(
                                destination = destination,
                                onClick = { onOpenDestination(destination.id) },
                                onPlan = { onPlanTrip(destination.id) },
                                isFavorite = destination.id in state.favoriteIds,
                                onToggleFavorite = { onEvent(ExploreEvent.ToggleFavorite(destination.id)) },
                            )
                        }
                    }
                }
            }
        }
    }
}
