package com.example.noteslist.di

import com.example.noteslist.domain.repository.NoteRepository
import com.example.noteslist.domain.settings.SettingsRepository
import com.example.noteslist.domain.usecase.AddNoteUseCase
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.SeedDemoNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase
import com.example.noteslist.domain.usecase.settings.FirstLaunchShimmerUseCase
import com.example.noteslist.domain.usecase.settings.ObserveStackSettingsUseCase
import com.example.noteslist.domain.usecase.settings.UpdateStackSettingsUseCase
import com.example.noteslist.presentation.editor.NoteEditorViewModelFactory
import com.example.noteslist.presentation.list.NotesListViewModelFactory
import com.example.noteslist.presentation.navigation.NoteEditorNavArg
import com.example.noteslist.presentation.settings.SettingsViewModelFactory

class AppContainer(
    private val noteRepository: NoteRepository,
    private val settingsRepository: SettingsRepository,
) {

    fun notesListComponent(): NotesListComponent = NotesListComponent(
        observeNotesUseCase = ObserveNotesUseCase(noteRepository),
        toggleNoteReadUseCase = ToggleNoteReadUseCase(noteRepository),
        seedDemoNotesUseCase = SeedDemoNotesUseCase(noteRepository),
        observeStackSettingsUseCase = ObserveStackSettingsUseCase(settingsRepository),
        firstLaunchShimmerUseCase = FirstLaunchShimmerUseCase(settingsRepository),
    )

    fun noteEditorComponent(noteArg: NoteEditorNavArg?): NoteEditorComponent = NoteEditorComponent(
        noteArg = noteArg,
        addNoteUseCase = AddNoteUseCase(noteRepository),
        updateNoteUseCase = UpdateNoteUseCase(noteRepository),
    )

    fun settingsComponent(): SettingsComponent = SettingsComponent(
        observeStackSettingsUseCase = ObserveStackSettingsUseCase(settingsRepository),
        updateStackSettingsUseCase = UpdateStackSettingsUseCase(settingsRepository),
    )
}

class NotesListComponent(
    private val observeNotesUseCase: ObserveNotesUseCase,
    private val toggleNoteReadUseCase: ToggleNoteReadUseCase,
    private val seedDemoNotesUseCase: SeedDemoNotesUseCase,
    private val observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val firstLaunchShimmerUseCase: FirstLaunchShimmerUseCase,
) {
    fun viewModelFactory(): NotesListViewModelFactory = NotesListViewModelFactory(
        observeNotesUseCase = observeNotesUseCase,
        toggleNoteReadUseCase = toggleNoteReadUseCase,
        seedDemoNotesUseCase = seedDemoNotesUseCase,
        observeStackSettingsUseCase = observeStackSettingsUseCase,
        firstLaunchShimmerUseCase = firstLaunchShimmerUseCase,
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

class SettingsComponent(
    private val observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val updateStackSettingsUseCase: UpdateStackSettingsUseCase,
) {
    fun viewModelFactory(): SettingsViewModelFactory = SettingsViewModelFactory(
        observeStackSettingsUseCase = observeStackSettingsUseCase,
        updateStackSettingsUseCase = updateStackSettingsUseCase,
    )
}