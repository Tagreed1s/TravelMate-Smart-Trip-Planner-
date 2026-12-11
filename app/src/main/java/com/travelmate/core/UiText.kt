package com.travelmate.core

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/**
 * Text that a ViewModel gives to the UI. ViewModels have no Context, so they pass the string resource id
 * (and its arguments) and the screen turns it into text in the phone's language with [asString].
 */
sealed interface UiText {
    /** A string from res/values/strings.xml. */
    data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

    /** A plural from res/values/strings.xml, for example "1 day" or "3 days". */
    data class Plural(@PluralsRes val id: Int, val count: Int, val args: List<Any> = listOf(count)) : UiText

    /** Text that does not come from the app, for example a message from Firebase. */
    data class Dynamic(val value: String) : UiText
}

/** Shortcut for `UiText.Resource(R.string.x, listOf(a, b))`. */
fun uiText(@StringRes id: Int, vararg args: Any): UiText = UiText.Resource(id, args.toList())

/** For code that runs outside composition, for example a snackbar shown from a LaunchedEffect. */
fun UiText.asString(context: Context): String = when (this) {
    is UiText.Resource -> context.getString(id, *args.toTypedArray())
    is UiText.Plural -> context.resources.getQuantityString(id, count, *args.toTypedArray())
    is UiText.Dynamic -> value
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Resource -> stringResource(id, *args.toTypedArray())
    is UiText.Plural -> pluralStringResource(id, count, *args.toTypedArray())
    is UiText.Dynamic -> value
}
