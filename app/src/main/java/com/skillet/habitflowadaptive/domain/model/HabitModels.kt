package com.skillet.habitflowadaptive.domain.model

enum class HabitKind {
    BOOLEAN,
    NUMERIC
}

enum class CompletionSource {
    APP,
    WIDGET,
    NOTIFICATION
}

data class Habit(
    val id: Long = 0L,
    val title: String,
    val kind: HabitKind = HabitKind.BOOLEAN,
    val targetValue: Int = 1,
    val scheduleMask: Int = 127,
    val reminderMinutes: Int? = null,
    val isArchived: Boolean = false
)

data class HabitWithStatus(
    val habit: Habit,
    val isCompleted: Boolean,
    val progressValue: Int
)

data class StreakSummary(
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRateLast7Days: Float
)