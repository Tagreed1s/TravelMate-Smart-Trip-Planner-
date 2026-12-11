package com.travelmate.core

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.database.DatabaseException
import com.travelmate.R

/** Turns an exception into a short message the user can act on. */
object ErrorMessages {
    fun userMessage(t: Throwable): UiText = when {
        t is FirebaseNetworkException -> uiText(R.string.error_network)
        t is FirebaseAuthWeakPasswordException -> uiText(R.string.error_weak_password)
        t is FirebaseAuthUserCollisionException -> uiText(R.string.error_email_in_use)
        t is FirebaseAuthInvalidUserException -> uiText(R.string.error_wrong_credentials)
        t is FirebaseAuthInvalidCredentialsException -> uiText(R.string.error_wrong_credentials)
        t is DatabaseException && t.message.orEmpty().contains("permission", ignoreCase = true) ->
            uiText(R.string.error_permission)
        t is IllegalStateException && t.message == "Not signed in" -> uiText(R.string.error_signed_out)
        else -> t.localizedMessage?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) } ?: uiText(R.string.error_generic)
    }
}
