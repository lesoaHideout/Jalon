package com.example.jalon.ui.planning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalon.data.local.TaskEntity
import com.example.jalon.data.local.TaskStatus
import com.example.jalon.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class Period(val weekly: Boolean = false, val anchor: LocalDate = LocalDate.now()) {
    val from: LocalDate =
        if (weekly) anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) else anchor
    val to: LocalDate = if (weekly) from.plusDays(6) else from
    val days get() = generateSequence(from) { it.plusDays(1) }.takeWhile { it <= to }.toList()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlanningViewModel @Inject constructor(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _period = MutableStateFlow(Period())
    val period = _period.asStateFlow()

    val tasks = _period
        .flatMapLatest { repository.observePlanned(it.from, it.to) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setWeekly(weekly: Boolean) = _period.update { it.copy(weekly = weekly) }

    fun shift(step: Long) = _period.update {
        it.copy(anchor = it.anchor.plusDays(if (it.weekly) step * 7 else step))
    }

    fun today() = _period.update { it.copy(anchor = LocalDate.now()) }

    fun toggleDone(task: TaskEntity) {
        val next = if (task.status == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
        viewModelScope.launch { repository.save(task.copy(status = next)) }
    }
}