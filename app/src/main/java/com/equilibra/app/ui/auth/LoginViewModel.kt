package com.equilibra.app.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equilibra.app.R
import com.equilibra.app.data.repository.AuthRepository
import com.equilibra.app.domain.AuthProblem
import com.equilibra.app.domain.AuthValidation
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What the sign-in screen shows. */
data class LoginUiState(
    /** Waiting for Firebase: the buttons are off and a progress circle turns. */
    val loading: Boolean = false,
    /** The message to show under the form, or null. */
    @param:StringRes val error: Int? = null,
    /** Signed in: the screen moves on to the app. */
    val signedIn: Boolean = false,
)

/**
 * Sign in or create an account. Survives rotation, so a request that is running is not
 * started again and its answer is not lost.
 */
@HiltViewModel
class LoginViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LoginUiState())
        val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

        fun signIn(
            email: String,
            password: String,
        ) = send(email, password) { e, p -> authRepository.signIn(e, p) }

        fun register(
            email: String,
            password: String,
        ) = send(email, password) { e, p -> authRepository.register(e, p) }

        /** Checks the form, then runs [action] (sign in or register) and shows its result. */
        private fun send(
            email: String,
            password: String,
            action: suspend (String, String) -> Unit,
        ) {
            if (_uiState.value.loading) return
            val problem = AuthValidation.check(email, password)
            if (problem != null) {
                _uiState.value = LoginUiState(error = messageOf(problem))
                return
            }
            viewModelScope.launch {
                _uiState.value = LoginUiState(loading = true)
                _uiState.value =
                    try {
                        action(email.trim(), password)
                        LoginUiState(signedIn = true)
                    } catch (e: Exception) {
                        LoginUiState(error = messageOf(e))
                    }
            }
        }

        @StringRes
        private fun messageOf(problem: AuthProblem): Int =
            when (problem) {
                AuthProblem.EMPTY_EMAIL -> R.string.login_error_empty_email
                AuthProblem.INVALID_EMAIL -> R.string.login_error_invalid_email
                AuthProblem.EMPTY_PASSWORD -> R.string.login_error_empty_password
                AuthProblem.SHORT_PASSWORD -> R.string.login_error_short_password
            }

        /** Firebase's errors as a short message. The order matters: the most specific first. */
        @StringRes
        private fun messageOf(error: Exception): Int =
            when (error) {
                is FirebaseAuthWeakPasswordException -> R.string.login_error_weak_password
                is FirebaseAuthUserCollisionException -> R.string.login_error_email_taken
                is FirebaseAuthInvalidUserException, is FirebaseAuthInvalidCredentialsException -> R.string.login_error_wrong
                is FirebaseNetworkException -> R.string.login_error_network
                else -> R.string.login_error_other
            }
    }
