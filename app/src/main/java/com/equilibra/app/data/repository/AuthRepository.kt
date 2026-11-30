package com.equilibra.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sign in, create an account and sign out with Firebase Authentication (email + password).
 * The only class that talks to Firebase; the screens use it through their ViewModels.
 * My data (Room) stays on the phone; the account only lets me into the app.
 */
@Singleton
class AuthRepository
    @Inject
    constructor(
        private val auth: FirebaseAuth,
    ) {
        /** True when someone is signed in. Firebase remembers it on the phone, also after a restart. */
        val isSignedIn: Boolean get() = auth.currentUser != null

        /** The email of the signed-in account, or null. */
        val email: String? get() = auth.currentUser?.email

        /**
         * Signs in. Firebase's Task is turned into a suspend call with await(), so the
         * ViewModel waits for the answer from the server without blocking the screen.
         * Throws a FirebaseAuthException (wrong password, no internet...) when it fails.
         */
        suspend fun signIn(
            email: String,
            password: String,
        ) {
            auth.signInWithEmailAndPassword(email, password).await()
        }

        /** Creates a new account and signs in with it. Throws when it fails (e.g. email taken). */
        suspend fun register(
            email: String,
            password: String,
        ) {
            auth.createUserWithEmailAndPassword(email, password).await()
        }

        fun signOut() = auth.signOut()
    }
