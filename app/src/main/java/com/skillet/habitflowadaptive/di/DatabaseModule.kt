package com.skillet.habitflowadaptive.di

import android.content.Context
import androidx.room.Room
import com.skillet.habitflowadaptive.data.local.HabitDatabase
import com.skillet.habitflowadaptive.data.local.dao.HabitDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideHabitDatabase(
        @ApplicationContext context: Context
    ): HabitDatabase = Room.databaseBuilder(
        context,
        HabitDatabase::class.java,
        "habitflow.db"
    ).build()

    @Provides
    fun provideHabitDao(database: HabitDatabase): HabitDao = database.habitDao()
}