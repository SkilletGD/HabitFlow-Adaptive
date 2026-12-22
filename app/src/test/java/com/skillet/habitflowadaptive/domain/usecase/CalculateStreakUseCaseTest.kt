package com.skillet.habitflowadaptive.domain.usecase

import com.skillet.habitflowadaptive.domain.model.CompletionSource
import com.skillet.habitflowadaptive.domain.model.Habit
import com.skillet.habitflowadaptive.domain.model.HabitWithStatus
import com.skillet.habitflowadaptive.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalculateStreakUseCaseTest {

    private class FakeHabitRepository(
        initialDays: List<Long> = emptyList()
    ) : HabitRepository {
        private val logsByHabit = mutableMapOf<Long, MutableSet<Long>>().apply {
            if (initialDays.isNotEmpty()) {
                put(1L, initialDays.toMutableSet())
            }
        }
        private val stateFlow = MutableStateFlow<List<HabitWithStatus>>(emptyList())

        override fun observeHabitsForDay(epochDay: Long): Flow<List<HabitWithStatus>> = stateFlow

        override suspend fun createHabit(habit: Habit): Long = 1L

        override suspend fun archiveHabit(habitId: Long) = Unit

        override suspend fun toggleHabitForDay(
            habitId: Long,
            epochDay: Long,
            source: CompletionSource
        ) {
            val set = logsByHabit.getOrPut(habitId) { mutableSetOf() }
            if (!set.add(epochDay)) set.remove(epochDay)
        }

        override suspend fun getCompletedEpochDays(habitId: Long): List<Long> =
            logsByHabit[habitId]?.toList().orEmpty()
    }

    @Test
    fun `active streak across month boundary and duplicate days`() = runTest {
        val today = LocalDate.of(2026, 4, 2) // cruza de marzo a abril
        val days = listOf(
            LocalDate.of(2026, 3, 31).toEpochDay(),
            LocalDate.of(2026, 4, 1).toEpochDay(),
            LocalDate.of(2026, 4, 1).toEpochDay(), // duplicado intencional
            LocalDate.of(2026, 4, 2).toEpochDay()
        )
        val useCase = CalculateStreakUseCase(FakeHabitRepository(days))

        val summary = useCase(habitId = 1L, todayEpochDay = today.toEpochDay())

        assertEquals(3, summary.currentStreak)
        assertEquals(3, summary.bestStreak)
        assertEquals(3 / 7f, summary.completionRateLast7Days, 0.0001f)
    }

    @Test
    fun `streak stays alive if yesterday completed but today pending`() = runTest {
        val today = LocalDate.of(2026, 4, 10)
        val days = listOf(
            LocalDate.of(2026, 4, 8).toEpochDay(),
            LocalDate.of(2026, 4, 9).toEpochDay()
        )
        val useCase = CalculateStreakUseCase(FakeHabitRepository(days))

        val summary = useCase(habitId = 1L, todayEpochDay = today.toEpochDay())

        assertEquals(2, summary.currentStreak)
        assertEquals(2, summary.bestStreak)
    }

    @Test
    fun `broken streak keeps higher historical bestStreak`() = runTest {
        val today = LocalDate.of(2026, 4, 20)
        val days = listOf(
            // racha anterior de 5 días
            LocalDate.of(2026, 4, 1).toEpochDay(),
            LocalDate.of(2026, 4, 2).toEpochDay(),
            LocalDate.of(2026, 4, 3).toEpochDay(),
            LocalDate.of(2026, 4, 4).toEpochDay(),
            LocalDate.of(2026, 4, 5).toEpochDay(),
            // racha actual de 2 días (con hueco)
            LocalDate.of(2026, 4, 19).toEpochDay(),
            LocalDate.of(2026, 4, 20).toEpochDay()
        )
        val useCase = CalculateStreakUseCase(FakeHabitRepository(days))

        val summary = useCase(habitId = 1L, todayEpochDay = today.toEpochDay())

        assertEquals(2, summary.currentStreak)
        assertEquals(5, summary.bestStreak)
    }
}