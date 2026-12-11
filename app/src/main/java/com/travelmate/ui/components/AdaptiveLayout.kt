package com.travelmate.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Widest a column of text and form fields gets on tablets and in landscape, so lines stay easy to read. */
val ReadableMaxWidth: Dp = 640.dp

/** Centers the content and limits it to [ReadableMaxWidth]; on a phone in portrait it changes nothing. */
fun Modifier.readableWidth(): Modifier = this
    .fillMaxWidth()
    .wrapContentWidth()
    .widthIn(max = ReadableMaxWidth)
