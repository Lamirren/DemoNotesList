package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.SeedDemoNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import com.example.noteslist.domain.usecase.settings.FirstLaunchShimmerUseCase
import com.example.noteslist.domain.usecase.settings.ObserveStackSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(FlowPreview::class)
class NotesListViewModel(
    observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase,
    private val seedDemoNotesUseCase: SeedDemoNotesUseCase,
    observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val firstLaunchShimmerUseCase: FirstLaunchShimmerUseCase,
) : ViewModel() {

    private val expandedDates: MutableStateFlow<Set<LocalDate>> = MutableStateFlow(emptySet())
    private val rawSearchQuery: MutableStateFlow<String> = MutableStateFlow("")
    private val loading: MutableStateFlow<Boolean> = MutableStateFlow(firstLaunchShimmerUseCase.shouldShow())

    private val searchQuery: Flow<String> = rawSearchQuery
        .map { it.trim() }
        .debounce(SEARCH_DEBOUNCE_MILLIS)
        .distinctUntilChanged()

    val state: StateFlow<NotesListState> = combine(
        observeNotesUseCase(),
        expandedDates,
        searchQuery,
        observeStackSettingsUseCase(),
        loading,
    ) { notes, expanded, query, stackSettings, isLoading ->
        withContext(Dispatchers.Default) {
            val filteredNotes = if (query.isBlank()) {
                notes
            } else {
                notes.filter { it.title.contains(query, ignoreCase = true) }
            }

            NotesListState(
                items = NotesListMapper.map(filteredNotes, expanded),
                stackSettings = stackSettings,
                isLoading = isLoading,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = NotesListState(isLoading = loading.value),
    )

    init {
        viewModelScope.launch {
            if (loading.value) {
                val startedAt = System.currentTimeMillis()
                seedDemoNotesUseCase()
                val elapsed = System.currentTimeMillis() - startedAt
                if (elapsed < SHIMMER_DELAY) delay(SHIMMER_DELAY - elapsed)
                firstLaunchShimmerUseCase.markShown()
                loading.value = false
            } else {
                seedDemoNotesUseCase()
            }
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
        const val SHIMMER_DELAY = 500L
    }
}
