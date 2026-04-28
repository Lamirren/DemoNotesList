package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.SeedDemoNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import com.example.noteslist.domain.usecase.settings.FirstLaunchShimmerUseCase
import com.example.noteslist.domain.usecase.settings.ObserveStackSettingsUseCase

class NotesListViewModelFactory(
    private val observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase,
    private val seedDemoNotesUseCase: SeedDemoNotesUseCase,
    private val observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val firstLaunchShimmerUseCase: FirstLaunchShimmerUseCase,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NotesListViewModel(
            observeNotesUseCase = observeNotesUseCase,
            toggleNoteReadUseCase = toggleNoteReadUseCase,
            seedDemoNotesUseCase = seedDemoNotesUseCase,
            observeStackSettingsUseCase = observeStackSettingsUseCase,
            firstLaunchShimmerUseCase = firstLaunchShimmerUseCase,
        ) as T
    }
}
