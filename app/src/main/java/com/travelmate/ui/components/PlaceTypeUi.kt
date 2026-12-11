package com.travelmate.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.Museum
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.travelmate.R
import com.travelmate.domain.model.PlaceType

/** Display text and icons for place types (kept out of the domain layer; the text is in strings.xml). */
@get:StringRes
val PlaceType.labelRes: Int
    get() = when (this) {
        PlaceType.ATTRACTION -> R.string.place_type_attraction
        PlaceType.RESTAURANT -> R.string.place_type_restaurant
        PlaceType.ACTIVITY -> R.string.place_type_activity
        PlaceType.EVENT -> R.string.place_type_event
    }

val PlaceType.label: String
    @Composable get() = stringResource(labelRes)

val PlaceType.pluralLabel: String
    @Composable get() = stringResource(
        when (this) {
            PlaceType.ATTRACTION -> R.string.place_type_attractions
            PlaceType.RESTAURANT -> R.string.place_type_restaurants
            PlaceType.ACTIVITY -> R.string.place_type_activities
            PlaceType.EVENT -> R.string.place_type_events
        },
    )

val PlaceType.icon: ImageVector
    get() = when (this) {
        PlaceType.ATTRACTION -> Icons.Rounded.Museum
        PlaceType.RESTAURANT -> Icons.Rounded.Restaurant
        PlaceType.ACTIVITY -> Icons.Rounded.Hiking
        PlaceType.EVENT -> Icons.Rounded.Celebration
    }
