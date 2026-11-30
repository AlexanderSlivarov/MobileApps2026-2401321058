package com.equilibra.app.di

import android.content.Context
import android.os.AsyncTask
import androidx.room.Room
import com.equilibra.app.data.local.EquilibraDatabase
import com.equilibra.app.data.local.dao.BalanceWheelDao
import com.equilibra.app.data.local.dao.DayItemDao
import com.equilibra.app.data.local.dao.DecisionDao
import com.equilibra.app.data.local.dao.FindingDao
import com.equilibra.app.data.local.dao.ProfileDao
import com.equilibra.app.data.local.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * In the UI tests, replaces DatabaseModule: an empty database in memory instead of
 * equilibra.db. It disappears after the test, so the test never touches my real data.
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DatabaseModule::class])
object TestDatabaseModule {
    // AsyncTask is old, but Espresso waits for the work on its executor, so a check runs only
    // after the save has reached the database and the list has been updated.
    @Suppress("DEPRECATION")
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): EquilibraDatabase =
        Room
            .inMemoryDatabaseBuilder(context, EquilibraDatabase::class.java)
            .setQueryExecutor(AsyncTask.THREAD_POOL_EXECUTOR)
            .setTransactionExecutor(AsyncTask.THREAD_POOL_EXECUTOR)
            .build()

    @Provides
    fun provideTaskDao(db: EquilibraDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideFindingDao(db: EquilibraDatabase): FindingDao = db.findingDao()

    @Provides
    fun provideDecisionDao(db: EquilibraDatabase): DecisionDao = db.decisionDao()

    @Provides
    fun provideBalanceWheelDao(db: EquilibraDatabase): BalanceWheelDao = db.balanceWheelDao()

    @Provides
    fun provideProfileDao(db: EquilibraDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideDayItemDao(db: EquilibraDatabase): DayItemDao = db.dayItemDao()
}
