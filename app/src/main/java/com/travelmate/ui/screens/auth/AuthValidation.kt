package com.travelmate.ui.screens.auth

/** Input rules shared by Login, Sign Up and Forgot Password. */
object AuthValidation {
    const val MIN_PASSWORD = 6
    const val MAX_NAME = 60

    /** Same pattern as android.util.Patterns.EMAIL_ADDRESS, kept in Kotlin so it also works in JVM unit tests. */
    private val EMAIL = Regex(
        "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+",
    )

    fun isValidEmail(email: String): Boolean = EMAIL.matches(email.trim())
}
