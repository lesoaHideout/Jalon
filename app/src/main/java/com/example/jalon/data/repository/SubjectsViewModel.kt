package com.example.jalon.ui.subjects

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jalon.data.local.SubjectEntity
import com.example.jalon.data.local.TaskStatus
import com.example.jalon.data.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SubjectItem(val subject: SubjectEntity, val done: Int, val total: Int) {
    val progress get() = if (total == 0) 0f else done.toFloat() / total
}

data class SubjectEditor(
    val id: Long = 0,
    val name: String = "",
    val colorIndex: Int = 0,
    val showError: Boolean = false,
)

@HiltViewModel
class SubjectsViewModel @Inject constructor(
    private val repository: SubjectRepository,
) : ViewModel() {

    /** null tant que la base n'a pas répondu. */
    val subjects: StateFlow<List<SubjectItem>?> = repository.observeAll()
        .map { list ->
            list.map { (subject, tasks) ->
                SubjectItem(subject, tasks.count { it.status == TaskStatus.DONE }, tasks.size)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var editor by mutableStateOf<SubjectEditor?>(null)
        private set
    var pendingDelete by mutableStateOf<SubjectItem?>(null)
        private set

    fun openEditor(subject: SubjectEntity? = null) {
        editor = subject?.let { SubjectEditor(it.id, it.name, it.colorIndex) } ?: SubjectEditor()
    }

    fun onNameChange(name: String) { editor = editor?.copy(name = name, showError = false) }
    fun onColorChange(index: Int) { editor = editor?.copy(colorIndex = index) }
    fun closeEditor() { editor = null }

    fun save() {
        val form = editor ?: return
        if (form.name.isBlank()) {
            editor = form.copy(showError = true)
            return
        }
        editor = null
        viewModelScope.launch {
            repository.save(SubjectEntity(form.id, form.name.trim(), form.colorIndex))
        }
    }

    fun askDelete(item: SubjectItem) { pendingDelete = item }
    fun cancelDelete() { pendingDelete = null }

    fun confirmDelete() {
        val item = pendingDelete ?: return
        pendingDelete = null
        viewModelScope.launch { repository.delete(item.subject) }
    }
}