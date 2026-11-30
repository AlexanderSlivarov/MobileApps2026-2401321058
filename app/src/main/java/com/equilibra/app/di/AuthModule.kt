package com.equilibra.app.di

import com.equilibra.app.data.repository.AuthRepository
import com.equilibra.app.data.repository.FirebaseAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Tells Hilt which AuthRepository to give out: the Firebase one. The UI test replaces this
 * module with one that gives a fake, signed-in AuthRepository.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository
}
