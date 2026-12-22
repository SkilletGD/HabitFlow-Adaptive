package com.skillet.habitflowadaptive.domain.usecase

import com.skillet.habitflowadaptive.domain.model.StreakSummary
import com.skillet.habitflowadaptive.domain.repository.HabitRepository
import javax.inject.Inject

class CalculateStreakUseCase @Inject constructor(
    private val repository: HabitRepository
) {

    suspend operator fun invoke(
        habitId: Long,
        todayEpochDay: Long
    ): StreakSummary {
        val uniqueDays = repository.getCompletedEpochDays(habitId)
            .distinct()
            .sorted()

        if (uniqueDays.isEmpty()) {
            return StreakSummary(
                currentStreak = 0,
                bestStreak = 0,
                completionRateLast7Days = 0f
            )
        }

        val daySet = uniqueDays.toHashSet()

        val currentStreak = calculateCurrentStreak(
            daySet = daySet,
            todayEpochDay = todayEpochDay
        )

        val bestStreak = calculateBestStreak(uniqueDays)

        val windowStart = todayEpochDay - 6
        val completedInLast7Days = (windowStart..todayEpochDay).count { it in daySet }
        val completionRateLast7Days = completedInLast7Days / 7f

        return StreakSummary(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            completionRateLast7Days = completionRateLast7Days
        )
    }

    private fun calculateCurrentStreak(
        daySet: Set<Long>,
        todayEpochDay: Long
    ): Int {
        val startDay = when {
            todayEpochDay in daySet -> todayEpochDay
            (todayEpochDay - 1) in daySet -> todayEpochDay - 1
            else -> return 0
        }

        var streak = 0
        var cursor = startDay
        while (cursor in daySet) {
            streak++
            cursor--
        }
        return streak
    }

    private fun calculateBestStreak(sortedUniqueDays: List<Long>): Int {
        var best = 1
        var running = 1

        for (i in 1 until sortedUniqueDays.size) {
            if (sortedUniqueDays[i] == sortedUniqueDays[i - 1] + 1L) {
                running++
                if (running > best) best = running
            } else {
                running = 1
            }
        }
        return best
    }
}