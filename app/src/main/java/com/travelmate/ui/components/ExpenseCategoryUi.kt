package com.travelmate.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.travelmate.R
import com.travelmate.domain.model.ExpenseCategory

/** Labels follow the Milestone 2 Trip Cost Summary mockup; the text is in strings.xml. */
val ExpenseCategory.label: String
    @Composable get() = stringResource(
        when (this) {
            ExpenseCategory.FLIGHTS -> R.string.expense_flights
            ExpenseCategory.STAY -> R.string.expense_stay
            ExpenseCategory.TRANSPORT -> R.string.expense_transport
            ExpenseCategory.FOOD -> R.string.expense_food
            ExpenseCategory.ACTIVITIES -> R.string.expense_activities
            ExpenseCategory.OTHER -> R.string.expense_other
        },
    )

val ExpenseCategory.icon: ImageVector
    get() = when (this) {
        ExpenseCategory.FLIGHTS -> Icons.Rounded.Flight
        ExpenseCategory.STAY -> Icons.Rounded.Hotel
        ExpenseCategory.TRANSPORT -> Icons.Rounded.DirectionsCar
        ExpenseCategory.FOOD -> Icons.Rounded.Restaurant
        ExpenseCategory.ACTIVITIES -> Icons.Rounded.Hiking
        ExpenseCategory.OTHER -> Icons.Rounded.Payments
    }
