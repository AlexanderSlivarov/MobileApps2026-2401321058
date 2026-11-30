package com.equilibra.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The real AuthRepository: Firebase Authentication with email + password. The only class
 * that talks to Firebase. My data (Room) stays on the phone; the account only lets me in.
 */
@Singleton
class FirebaseAuthRepository
    @Inject
    constructor(
        private val auth: FirebaseAuth,
    ) : AuthRepository {
        /** Firebase remembers the signed-in user on the phone, also after a restart. */
        override val isSignedIn: Boolean get() = auth.currentUser != null

        override val email: String? get() = auth.currentUser?.email

        /**
         * Firebase's Task is turned into a suspend call with await(), so the ViewModel waits
         * for the answer from the server without blocking the screen.
         */
        override suspend fun signIn(
            email: String,
            password: String,
        ) {
            auth.signInWithEmailAndPassword(email, password).await()
        }

        override suspend fun register(
            email: String,
            password: String,
        ) {
            auth.createUserWithEmailAndPassword(email, password).await()
        }

        override fun signOut() = auth.signOut()
    }
