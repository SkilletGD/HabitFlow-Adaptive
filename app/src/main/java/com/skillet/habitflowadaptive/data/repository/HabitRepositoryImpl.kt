package com.skillet.habitflowadaptive.data.repository

import com.skillet.habitflowadaptive.data.local.dao.HabitDao
import com.skillet.habitflowadaptive.data.local.entity.HabitEntity
import com.skillet.habitflowadaptive.data.local.entity.HabitLogEntity
import com.skillet.habitflowadaptive.data.local.entity.HabitType
import com.skillet.habitflowadaptive.data.local.entity.LogSource
import com.skillet.habitflowadaptive.domain.model.CompletionSource
import com.skillet.habitflowadaptive.domain.model.Habit
import com.skillet.habitflowadaptive.domain.model.HabitKind
import com.skillet.habitflowadaptive.domain.model.HabitWithStatus
import com.skillet.habitflowadaptive.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao
) : HabitRepository {

    override fun observeHabitsForDay(epochDay: Long): Flow<List<HabitWithStatus>> =
        combine(
            habitDao.observeActiveHabits(),
            habitDao.observeLogsForDay(epochDay)
        ) { habits, logs ->
            val logsByHabitId = logs.associateBy { it.habitId }
            habits.map { entity ->
                val habit = entity.toDomain()
                val log = logsByHabitId[entity.id]
                val progress = log?.progressValue ?: 0
                val completed = when (habit.kind) {
                    HabitKind.BOOLEAN -> log != null
                    HabitKind.NUMERIC -> progress >= habit.targetValue
                }
                HabitWithStatus(
                    habit = habit,
                    isCompleted = completed,
                    progressValue = progress
                )
            }
        }

    override suspend fun createHabit(habit: Habit): Long =
        habitDao.insertHabit(habit.toEntity())

    override suspend fun archiveHabit(habitId: Long) {
        habitDao.archiveHabit(habitId)
    }

    override suspend fun toggleHabitForDay(
        habitId: Long,
        epochDay: Long,
        source: CompletionSource
    ) {
        val existing = habitDao.getLog(habitId, epochDay)
        if (existing != null) {
            habitDao.deleteLog(habitId, epochDay)
        } else {
            val habit = habitDao.getHabitById(habitId) ?: return
            habitDao.upsertLog(
                HabitLogEntity(
                    habitId = habitId,
                    epochDay = epochDay,
                    progressValue = habit.targetValue,
                    source = source.toEntitySource()
                )
            )
        }
    }

    override suspend fun getCompletedEpochDays(habitId: Long): List<Long> =
        habitDao.getLogsForHabit(habitId).map { it.epochDay }

    private fun HabitEntity.toDomain(): Habit = Habit(
        id = id,
        title = title,
        kind = when(type) {
            HabitType.BOOLEAN -> HabitKind.BOOLEAN
            HabitType.NUMERIC -> HabitKind.NUMERIC
        },
        targetValue = targetValue,
        scheduleMask = scheduleMask,
        reminderMinutes = reminderMinutes,
        isArchived = isArchived
    )

    private fun Habit.toEntity(): HabitEntity = HabitEntity(
        id = id,
        title = title,
        type = when (kind) {
            HabitKind.BOOLEAN -> HabitType.BOOLEAN
            HabitKind.NUMERIC -> HabitType.NUMERIC
        },
        targetValue = targetValue,
        scheduleMask = scheduleMask,
        reminderMinutes = reminderMinutes,
        isArchived = isArchived
    )

    private fun CompletionSource.toEntitySource(): LogSource = when (this) {
        CompletionSource.APP -> LogSource.APP
        CompletionSource.WIDGET -> LogSource.WIDGET
        CompletionSource.NOTIFICATION -> LogSource.NOTIFICATION
    }
}