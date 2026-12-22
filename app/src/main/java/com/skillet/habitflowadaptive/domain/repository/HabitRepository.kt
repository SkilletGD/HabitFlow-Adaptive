package com.skillet.habitflowadaptive.domain.repository

import com.skillet.habitflowadaptive.domain.model.CompletionSource
import com.skillet.habitflowadaptive.domain.model.Habit
import com.skillet.habitflowadaptive.domain.model.HabitWithStatus
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabitsForDay(epochDay: Long): Flow<List<HabitWithStatus>>
    suspend fun createHabit(habit: Habit): Long
    suspend fun archiveHabit(habitId: Long)
    suspend fun toggleHabitForDay(
        habitId: Long,
        epochDay: Long,
        source: CompletionSource
    )
    suspend fun getCompletedEpochDays(habitId: Long): List<Long>
}