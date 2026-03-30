package com.example.noteslist.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.usecase.AddNoteUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.presentation.navigation.NoteEditorNavArg
import com.example.noteslist.presentation.navigation.toLocalDateTime
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

data class NoteEditorSnapshot(
    val title: String,
    val text: String,
    val isImportant: Boolean,
    val isRead: Boolean,
)

sealed interface NoteEditorEvent {
    data object Close : NoteEditorEvent
}

class NoteEditorViewModel(
    private val noteArg: NoteEditorNavArg?,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase
) : ViewModel() {

    private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
    private val initialSnapshot: NoteEditorSnapshot

    private val _state: MutableStateFlow<NoteEditorState>
    val state: StateFlow<NoteEditorState>
        get() = _state.asStateFlow()

    private val _events = MutableSharedFlow<NoteEditorEvent>()
    val events: SharedFlow<NoteEditorEvent>
        get() = _events.asSharedFlow()

    init {
        val initialCreatedAt = noteArg?.toLocalDateTime()
        val isEditMode = noteArg != null

        initialSnapshot = NoteEditorSnapshot(
            title = noteArg?.title.orEmpty(),
            text = noteArg?.text.orEmpty(),
            isImportant = noteArg?.isImportant ?: false,
            isRead = noteArg?.isRead ?: false
        )

        _state = MutableStateFlow(
            NoteEditorState(
                title = initialSnapshot.title,
                text = initialSnapshot.text,
                isImportant = initialSnapshot.isImportant,
                isRead = initialSnapshot.isRead,
                createdAtText = initialCreatedAt?.format(formatter),
                isEditMode = isEditMode,
                hasChanges = false
            )
        )
    }

    fun onTitleChanged(value: String) {
        updateState {
            copy(title = value, titleError = false)
        }
    }

    fun onTextChanged(value: String) {
        updateState {
            copy(text = value)
        }
    }

    fun onImportantChanged(value: Boolean) {
        updateState {
            copy(isImportant = value)
        }
    }

    fun onReadChanged(value: Boolean) {
        updateState {
            copy(isRead = value)
        }
    }

    fun save() {
        val current = _state.value
        val trimmedTitle = current.title.trim()

        if (trimmedTitle.isEmpty()) {
            _state.value = current.copy(titleError = true)
            return
        }

        viewModelScope.launch {
            if (noteArg == null) {
                addNoteUseCase(
                    title = trimmedTitle,
                    text = current.text.trim(),
                    isImportant = current.isImportant
                )
            } else {
                updateNoteUseCase(
                    Note(
                        id = noteArg.id,
                        title = trimmedTitle,
                        text = current.text.trim(),
                        createdAt = noteArg.toLocalDateTime(),
                        isImportant = current.isImportant,
                        isRead = current.isRead
                    )
                )
            }

            _events.emit(NoteEditorEvent.Close)
        }
    }

    fun hasUnsavedChanges(): Boolean {
        return _state.value.hasChanges
    }

    private fun updateState(transform: NoteEditorState.() -> NoteEditorState) {
        val updated = _state.value.transform()
        _state.value = updated.copy(
            hasChanges = NoteEditorSnapshot(
                title = updated.title,
                text = updated.text,
                isImportant = updated.isImportant,
                isRead = updated.isRead
            ) != initialSnapshot
        )
    }
}
