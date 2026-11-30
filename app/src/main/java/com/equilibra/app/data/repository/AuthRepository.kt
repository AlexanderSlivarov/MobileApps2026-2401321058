package com.equilibra.app.data.repository

/**
 * Sign in, create an account and sign out. An interface, so the app and the tests can use
 * different implementations: the app gets FirebaseAuthRepository (through Hilt, see AuthModule),
 * the UI test gets a fake one that is already signed in and needs no internet.
 */
interface AuthRepository {
    /** True when someone is signed in. */
    val isSignedIn: Boolean

    /** The email of the signed-in account, or null. */
    val email: String?

    /** Signs in. Throws when it fails (wrong password, no internet...). */
    suspend fun signIn(
        email: String,
        password: String,
    )

    /** Creates a new account and signs in with it. Throws when it fails (e.g. email taken). */
    suspend fun register(
        email: String,
        password: String,
    )

    fun signOut()
}
