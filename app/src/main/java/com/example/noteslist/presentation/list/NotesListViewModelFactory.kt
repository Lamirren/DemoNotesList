package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase

class NotesListViewModelFactory(
    private val observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NotesListViewModel(
            observeNotesUseCase = observeNotesUseCase,
            toggleNoteReadUseCase = toggleNoteReadUseCase
        ) as T
    }
}
