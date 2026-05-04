package com.example.noteslist.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.usecase.AddNoteUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.domain.validation.NoteValidationPolicy.MAX_TITLE_LENGTH
import com.example.noteslist.presentation.navigation.NoteEditorNavArg
import com.example.noteslist.presentation.navigation.toLocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NoteEditorViewModel(
    private val noteArg: NoteEditorNavArg?,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
) : ViewModel() {
    private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
    private val initialSnapshot: NoteEditorSnapshot
    private val titleValidationFlow = MutableStateFlow(noteArg?.title.orEmpty())

    private val _state: MutableStateFlow<NoteEditorState>
    val state: StateFlow<NoteEditorState>
        get() = _state.asStateFlow()

    private val _events = MutableSharedFlow<NoteEditorEvent>()
    val events: Flow<NoteEditorEvent>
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
        viewModelScope.launch {
            titleValidationFlow
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .mapLatest { title -> withContext(Dispatchers.Default) { title.length > MAX_TITLE_LENGTH } }
                .collect { isTooLong -> updateState { copy(titleTooLongError = isTooLong) } }
        }
    }

    fun onTitleChanged(value: String) {
        updateState { copy(title = value, titleRequiredError = false) }
        titleValidationFlow.value = value
    }

    fun onTextChanged(value: String) = updateState { copy(text = value) }
    fun onImportantChanged(value: Boolean) = updateState { copy(isImportant = value) }
    fun onReadChanged(value: Boolean) = updateState { copy(isRead = value) }

    fun save() {
        val current = _state.value
        val trimmedTitle = current.title.trim()
        val titleRequiredError = trimmedTitle.isEmpty()
        val titleTooLongError = current.title.length > MAX_TITLE_LENGTH

        if (titleRequiredError || titleTooLongError) {
            _state.value = current.copy(
                titleRequiredError = titleRequiredError,
                titleTooLongError = titleTooLongError,
            )
            return
        }

        viewModelScope.launch {
            if (noteArg == null) {
                addNoteUseCase(
                    title = trimmedTitle,
                    text = current.text.trim(),
                    isImportant = current.isImportant,
                )
            } else {
                updateNoteUseCase(
                    Note(
                        id = noteArg.id,
                        title = trimmedTitle,
                        text = current.text.trim(),
                        createdAt = noteArg.toLocalDateTime(),
                        isImportant = current.isImportant,
                        isRead = current.isRead,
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
        val newHasChanges = updated.toSnapshot() != initialSnapshot

        _state.value = if (updated.hasChanges == newHasChanges) {
            updated
        } else {
            updated.copy(hasChanges = newHasChanges)
        }
    }

    private fun NoteEditorState.toSnapshot(): NoteEditorSnapshot {
        return NoteEditorSnapshot(
            title = title,
            text = text,
            isImportant = isImportant,
            isRead = isRead
        )
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}
