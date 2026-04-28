package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.SeedDemoNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import com.example.noteslist.domain.usecase.settings.ObserveStackSettingsUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(FlowPreview::class)
class NotesListViewModel(
    observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase,
    private val seedDemoNotesUseCase: SeedDemoNotesUseCase,
    observeStackSettingsUseCase: ObserveStackSettingsUseCase,
) : ViewModel() {

    private val expandedDates = MutableStateFlow<Set<LocalDate>>(emptySet())
    private val rawSearchQuery = MutableStateFlow("")

    private val searchQuery = rawSearchQuery
        .map { it.trim() }
        .debounce(SEARCH_DEBOUNCE_MILLIS)
        .distinctUntilChanged()

    val state = combine(
        observeNotesUseCase(),
        expandedDates,
        searchQuery,
        observeStackSettingsUseCase(),
    ) { notes, expanded, query, stackSettings ->
        val filteredNotes = if (query.isBlank()) {
            notes
        } else {
            notes.filter { it.title.contains(query, ignoreCase = true) }
        }
        NotesListState(
            items = NotesListMapper.map(filteredNotes, expanded),
            stackSettings = stackSettings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        NotesListState()
    )

    init {
        viewModelScope.launch {
            seedDemoNotesUseCase()
        }
    }

    fun onSearchQueryChanged(query: String) {
        rawSearchQuery.value = query
    }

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

    companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}
