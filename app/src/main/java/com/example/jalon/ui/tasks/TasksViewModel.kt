package com.example.jalon.ui.tasks

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalon.data.local.*
import com.example.jalon.data.repository.SubjectRepository
import com.example.jalon.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskEditor(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val subjectId: Long? = null,
    val dueDate: LocalDate = LocalDate.now().plusDays(1),
    val plannedDate: LocalDate? = null,
    val priority: Priority = Priority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val minutes: String = "30",
    val showErrors: Boolean = false,
) {
    val titleError get() = showErrors && title.isBlank()
    val subjectError get() = showErrors && subjectId == null
    val minutesValue get() = minutes.toIntOrNull()?.takeIf { it in 1..1440 }
    val minutesError get() = showErrors && minutesValue == null
}

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val tasksRepository: TaskRepository,
    subjectRepository: SubjectRepository,
) : ViewModel() {

    private val _query = MutableStateFlow(TaskQuery())
    val query = _query.asStateFlow()

    val tasks: StateFlow<List<TaskWithSubject>?> =
        combine(tasksRepository.observeAll(), _query) { list, query -> query.apply(list) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun updateQuery(change: TaskQuery.() -> TaskQuery) = _query.update { it.change() }

    val subjects: StateFlow<List<SubjectEntity>> = subjectRepository.observeAll()
        .map { list -> list.map { it.subject } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var editor by mutableStateOf<TaskEditor?>(null)
        private set
    var pendingDelete by mutableStateOf<TaskEntity?>(null)
        private set

    fun openEditor(task: TaskEntity? = null) {
        editor = task?.run {
            TaskEditor(id, title, description, subjectId, dueDate, plannedDate,
                priority, status, estimatedMinutes.toString())
        } ?: TaskEditor()
    }

    fun edit(change: TaskEditor.() -> TaskEditor) { editor = editor?.change() }
    fun closeEditor() { editor = null }

    fun save() {
        val form = editor ?: return
        val subjectId = form.subjectId
        val minutes = form.minutesValue
        if (form.title.isBlank() || subjectId == null || minutes == null) {
            editor = form.copy(showErrors = true)
            return
        }
        editor = null
        viewModelScope.launch {
            tasksRepository.save(
                TaskEntity(form.id, subjectId, form.title.trim(), form.description.trim(),
                    form.dueDate, form.plannedDate, form.priority, form.status, minutes),
            )
        }
    }

    fun nextStatus(task: TaskEntity) {
        val next = TaskStatus.entries[(task.status.ordinal + 1) % TaskStatus.entries.size]
        viewModelScope.launch { tasksRepository.save(task.copy(status = next)) }
    }

    fun askDelete(task: TaskEntity) { pendingDelete = task }
    fun cancelDelete() { pendingDelete = null }

    fun confirmDelete() {
        val task = pendingDelete ?: return
        pendingDelete = null
        viewModelScope.launch { tasksRepository.delete(task) }
    }
}