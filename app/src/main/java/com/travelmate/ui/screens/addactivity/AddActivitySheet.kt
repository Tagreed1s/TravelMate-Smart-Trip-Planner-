package com.travelmate.ui.screens.addactivity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.travelmate.R
import com.travelmate.core.Formatters
import com.travelmate.core.asString
import com.travelmate.core.uiText
import com.travelmate.domain.model.Place
import com.travelmate.domain.model.PlaceType
import com.travelmate.ui.components.EmptyState
import com.travelmate.ui.components.GlassCard
import com.travelmate.ui.components.RemoteImage
import com.travelmate.ui.components.TMChip
import com.travelmate.ui.components.TMTextField
import com.travelmate.ui.components.dotJoin
import com.travelmate.ui.components.label
import com.travelmate.ui.components.pluralLabel
import com.travelmate.ui.components.priceOrFree
import com.travelmate.ui.theme.PreviewSurface
import com.travelmate.ui.theme.Spacing
import com.travelmate.ui.theme.TMShapes
import com.travelmate.ui.theme.ThemePreviews
import com.travelmate.ui.theme.TravelMateTheme

/**
 * Add Activity sheet, opened from Daily Itinerary (no route of its own).
 * Lists the destination's places that are not in the trip yet; "+" adds one to the end of the day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityRoute(
    tripId: String,
    day: Int,
    onDismiss: () -> Unit,
) {
    val viewModel: AddActivityViewModel = viewModel(
        key = "add-activity-$tripId-$day",
        factory = AddActivityViewModel.factory(tripId, day),
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.onEvent(AddActivityEvent.Opened) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = TravelMateTheme.colors.surface,
        shape = TMShapes.sheet,
    ) {
        AddActivitySheet(state = state, onEvent = viewModel::onEvent)
    }
}

@Composable
fun AddActivitySheet(state: AddActivityUiState, onEvent: (AddActivityEvent) -> Unit) {
    val colors = TravelMateTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(Modifier.padding(horizontal = Spacing.gutter), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.add_activity_title, state.day),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (state.addedCount > 0) {
                Text(stringResource(R.string.add_activity_added, state.addedCount), style = MaterialTheme.typography.labelLarge, color = colors.primary)
            }
        }
        TMTextField(
            value = state.query,
            onValueChange = { onEvent(AddActivityEvent.QueryChanged(it)) },
            placeholder = stringResource(R.string.add_activity_search),
            leadingIcon = Icons.Rounded.Search,
            modifier = Modifier.padding(horizontal = Spacing.gutter),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.gutter),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item { TMChip(label = stringResource(R.string.filter_all), selected = state.filter == null, onClick = { onEvent(AddActivityEvent.FilterChanged(null)) }) }
            items(PlaceType.entries) { type ->
                TMChip(
                    label = type.pluralLabel,
                    selected = state.filter == type,
                    onClick = { onEvent(AddActivityEvent.FilterChanged(type)) },
                )
            }
        }
        state.message?.let {
            Text(
                it.asString(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.error,
                modifier = Modifier.padding(horizontal = Spacing.gutter),
            )
        }
        Box(Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 460.dp), contentAlignment = Alignment.Center) {
            when {
                state.loading -> CircularProgressIndicator(color = colors.primary)
                state.error != null -> EmptyState(
                    icon = Icons.Rounded.CloudOff,
                    title = stringResource(R.string.add_activity_error),
                    message = state.error?.asString(),
                )
                state.candidates.isEmpty() -> EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = if (state.query.isBlank() && state.filter == null) {
                        stringResource(R.string.add_activity_all_added)
                    } else {
                        stringResource(R.string.add_activity_no_match)
                    },
                    message = if (state.query.isBlank() && state.filter == null) null else stringResource(R.string.add_activity_no_match_message),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = Spacing.gutter),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    items(state.candidates, key = { it.id }) { place ->
                        CandidateRow(place = place, onAdd = { onEvent(AddActivityEvent.Add(place)) })
                    }
                }
            }
        }
    }
}

/** Thumbnail, name, "Restaurant · SAR 65 · 1 h" and the add button. */
@Composable
private fun CandidateRow(place: Place, onAdd: () -> Unit) {
    val colors = TravelMateTheme.colors
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            RemoteImage(url = place.imageUrl, contentDescription = null, modifier = Modifier.size(56.dp).clip(TMShapes.chip))
            Column(Modifier.weight(1f)) {
                Text(
                    place.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    dotJoin(place.type.label, priceOrFree(place.priceSar), Formatters.duration(place.durationMin)),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }
            IconButton(onClick = onAdd) {
                Icon(Icons.Rounded.AddCircle, contentDescription = stringResource(R.string.cd_add_place, place.name), tint = colors.primary)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun AddActivityEmptyPreview() = PreviewSurface {
    AddActivitySheet(state = AddActivityUiState(loading = false, day = 2), onEvent = {})
}

@ThemePreviews
@Composable
private fun AddActivityDayFullPreview() = PreviewSurface {
    AddActivitySheet(
        state = AddActivityUiState(loading = false, day = 1, addedCount = 2, message = uiText(R.string.add_activity_day_full, 1, "SAMPLE Place", "22:00")),
        onEvent = {},
    )
}

@ThemePreviews
@Composable
private fun AddActivityLoadingPreview() = PreviewSurface {
    AddActivitySheet(state = AddActivityUiState(loading = true), onEvent = {})
}
