package com.equilibra.app.domain

/** What is wrong with the sign-in form before it is sent to Firebase. */
enum class AuthProblem { EMPTY_EMAIL, INVALID_EMAIL, EMPTY_PASSWORD, SHORT_PASSWORD }

/**
 * Checks the email and password on the phone first, so the user gets a clear message at once
 * and no request goes to the server for an obviously wrong form. Kept free of Android
 * classes so it can be unit-tested.
 */
object AuthValidation {
    /** Firebase does not accept shorter passwords. */
    const val MIN_PASSWORD_LENGTH = 6

    /** Something, then @, then something with a dot in it, e.g. "name@mail.com". */
    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    /** The first problem found in the form, or null when it can be sent. */
    fun check(
        email: String,
        password: String,
    ): AuthProblem? =
        when {
            email.isBlank() -> AuthProblem.EMPTY_EMAIL
            !EMAIL.matches(email.trim()) -> AuthProblem.INVALID_EMAIL
            password.isEmpty() -> AuthProblem.EMPTY_PASSWORD
            password.length < MIN_PASSWORD_LENGTH -> AuthProblem.SHORT_PASSWORD
            else -> null
        }
}
