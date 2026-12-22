package com.skillet.habitflowadaptive.ui.habits

import com.skillet.habitflowadaptive.domain.model.HabitWithStatus
import java.time.LocalDate
import java.time.LocalDate.now

data class HabitsUiState (
    val selectedDate: LocalDate = now(),
    val habits: List<HabitWithStatus> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)