package com.skillet.habitflowadaptive.ui.habits

import com.skillet.habitflowadaptive.domain.model.HabitKind
import java.time.LocalDate

sealed interface HabitsEvent{
    data class ToggleHabit(
        val habitId: Long
    ) : HabitsEvent

    data class ArchiveHabit(
        val habitId: Long
    ) : HabitsEvent

    data class ChangeDate(
        val date: LocalDate
    ) : HabitsEvent

    data class CreateHabit(
        val title: String,
        val kind: HabitKind = HabitKind.BOOLEAN,
        val targetValue: Int = 1
    ) : HabitsEvent

    data object DismissError : HabitsEvent

}