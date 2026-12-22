package com.skillet.habitflowadaptive.ui.habits

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillet.habitflowadaptive.domain.model.CompletionSource
import com.skillet.habitflowadaptive.domain.model.Habit
import com.skillet.habitflowadaptive.domain.model.HabitKind
import com.skillet.habitflowadaptive.domain.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val errorFlow = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HabitsUiState> = selectedDateFlow
        .flatMapLatest { date ->
            repository.observeHabitsForDay(date.toEpochDay())
                .map { habits ->
                    HabitsUiState(
                        selectedDate = date,
                        habits = habits,
                        isLoading = false,
                        errorMessage = errorFlow.value
                    )
                }
                .catch { throwable ->
                    emit(
                        HabitsUiState(
                            selectedDate = date,
                            habits = emptyList(),
                            isLoading = false,
                            errorMessage = throwable.message ?: "Error al cargar hábitos"
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HabitsUiState()
        )

    fun onEvent(event: HabitsEvent) {
        when (event) {
            is HabitsEvent.ToggleHabit -> viewModelScope.launch {
                runCatching {
                    repository.toggleHabitForDay(
                        habitId = event.habitId,
                        epochDay = selectedDateFlow.value.toEpochDay(),
                        source = CompletionSource.APP
                    )
                }.onFailure {
                    errorFlow.value = "No se pudo actualizar el hábito"
                }
            }

            is HabitsEvent.CreateHabit -> viewModelScope.launch {
                val cleanTitle = event.title.trim()
                if (cleanTitle.isEmpty()) {
                    errorFlow.value = "Escribe un nombre para el hábito"
                    return@launch
                }
                val target = if (event.kind == HabitKind.NUMERIC) {
                    event.targetValue.coerceAtLeast(1)
                } else {
                    1
                }
                runCatching {
                    repository.createHabit(
                        Habit(
                            title = cleanTitle,
                            kind = event.kind,
                            targetValue = target
                        )
                    )
                }.onFailure {
                    errorFlow.value = "No se pudo crear el hábito"
                }
            }

            is HabitsEvent.ArchiveHabit -> viewModelScope.launch {
                runCatching {
                    repository.archiveHabit(event.habitId)
                }.onFailure {
                    errorFlow.value = "No se pudo archivar el hábito"
                }
            }

            is HabitsEvent.ChangeDate -> {
                errorFlow.value = null
                selectedDateFlow.value = event.date
            }

            HabitsEvent.DismissError -> {
                errorFlow.value = null
            }
        }
    }
}