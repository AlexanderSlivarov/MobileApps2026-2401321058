package com.equilibra.app.di

import com.equilibra.app.data.repository.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** A user who is already signed in. No Firebase, no internet, no real password. */
class FakeAuthRepository : AuthRepository {
    override var isSignedIn = true
    override val email: String? get() = if (isSignedIn) "test@equilibra.app" else null

    override suspend fun signIn(
        email: String,
        password: String,
    ) {
        isSignedIn = true
    }

    override suspend fun register(
        email: String,
        password: String,
    ) {
        isSignedIn = true
    }

    override fun signOut() {
        isSignedIn = false
    }
}

/** In the UI tests, replaces AuthModule: the app starts signed in, straight on Me. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [AuthModule::class])
object FakeAuthModule {
    @Provides
    @Singleton
    fun provideAuthRepository(): AuthRepository = FakeAuthRepository()
}
