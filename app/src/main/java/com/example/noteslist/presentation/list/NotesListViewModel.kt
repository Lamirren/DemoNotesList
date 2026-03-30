package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class NotesListViewModel(
    observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase
) : ViewModel() {

    private val expandedDates = MutableStateFlow<Set<LocalDate>>(emptySet())

    val items: StateFlow<List<NotesListItem>> = combine(
        observeNotesUseCase(),
        expandedDates
    ) { notes, expanded ->
        NotesListMapper.map(notes, expanded)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun onNoteReadChanged(noteId: String, isRead: Boolean) {
        viewModelScope.launch {
            toggleNoteReadUseCase(noteId, isRead)
        }
    }

    fun onStackExpandedChanged(date: LocalDate, isExpanded: Boolean) {
        expandedDates.value = expandedDates.value.toMutableSet().apply {
            if (isExpanded) add(date) else remove(date)
        }
    }
}
