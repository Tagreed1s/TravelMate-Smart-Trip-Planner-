package com.travelmate.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.travelmate.R
import com.travelmate.core.Formatters

/** "Free" for 0, otherwise "SAR 65". The word comes from strings.xml; numbers are formatted by [Formatters]. */
@Composable
fun priceOrFree(sar: Int): String = if (sar == 0) stringResource(R.string.price_free) else Formatters.money(sar)

/** Joins short facts with a middle dot, for example "Restaurant · SAR 65". */
fun dotJoin(vararg parts: String): String = parts.filter { it.isNotBlank() }.joinToString(" · ")
