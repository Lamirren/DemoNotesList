package com.example.noteslist.di

import com.example.noteslist.domain.repository.NoteRepository
import com.example.noteslist.domain.usecase.AddNoteUseCase
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.SeedDemoNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.presentation.editor.NoteEditorViewModelFactory
import com.example.noteslist.presentation.list.NotesListViewModelFactory
import com.example.noteslist.presentation.navigation.NoteEditorNavArg

class AppContainer(
    noteRepository: NoteRepository,
) {
    private val observeNotesUseCase = ObserveNotesUseCase(noteRepository)
    private val addNoteUseCase = AddNoteUseCase(noteRepository)
    private val updateNoteUseCase = UpdateNoteUseCase(noteRepository)
    private val toggleNoteReadUseCase = ToggleNoteReadUseCase(noteRepository)
    private val seedDemoNotesUseCase = SeedDemoNotesUseCase(noteRepository)

    fun notesListComponent(): NotesListComponent = NotesListComponent(
        observeNotesUseCase = observeNotesUseCase,
        toggleNoteReadUseCase = toggleNoteReadUseCase,
        seedDemoNotesUseCase = seedDemoNotesUseCase,
    )

    fun noteEditorComponent(noteArg: NoteEditorNavArg?): NoteEditorComponent = NoteEditorComponent(
        noteArg = noteArg,
        addNoteUseCase = addNoteUseCase,
        updateNoteUseCase = updateNoteUseCase,
    )
}

class NotesListComponent(
    private val observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase,
    private val seedDemoNotesUseCase: SeedDemoNotesUseCase,
) {
    fun viewModelFactory(): NotesListViewModelFactory = NotesListViewModelFactory(
        observeNotesUseCase = observeNotesUseCase,
        toggleNoteReadUseCase = toggleNoteReadUseCase,
        seedDemoNotesUseCase = seedDemoNotesUseCase,
    )
}

class NoteEditorComponent(
    private val noteArg: NoteEditorNavArg?,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
) {
    fun viewModelFactory(): NoteEditorViewModelFactory = NoteEditorViewModelFactory(
        noteArg = noteArg,
        addNoteUseCase = addNoteUseCase,
        updateNoteUseCase = updateNoteUseCase,
    )
}
