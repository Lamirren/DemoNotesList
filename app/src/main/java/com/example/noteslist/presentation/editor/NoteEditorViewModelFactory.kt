package com.example.noteslist.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.domain.usecase.AddNoteUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.presentation.navigation.NoteEditorNavArg

class NoteEditorViewModelFactory(
    private val noteArg: NoteEditorNavArg?,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NoteEditorViewModel(
            noteArg = noteArg,
            addNoteUseCase = addNoteUseCase,
            updateNoteUseCase = updateNoteUseCase
        ) as T
    }
}
