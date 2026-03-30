package com.example.noteslist

import android.app.Application
import com.example.noteslist.data.InMemoryNoteRepository
import com.example.noteslist.domain.usecase.AddNoteUseCase
import com.example.noteslist.domain.usecase.ObserveNotesUseCase
import com.example.noteslist.domain.usecase.ToggleNoteReadUseCase
import com.example.noteslist.domain.usecase.UpdateNoteUseCase

// Простой и ручной DI
class NotesApplication : Application() {
    val appContainer: AppContainer by lazy {
        AppContainer()
    }
}

class AppContainer {
    private val noteRepository = InMemoryNoteRepository()

    val observeNotesUseCase = ObserveNotesUseCase(noteRepository)
    val addNoteUseCase = AddNoteUseCase(noteRepository)
    val updateNoteUseCase = UpdateNoteUseCase(noteRepository)
    val toggleNoteReadUseCase = ToggleNoteReadUseCase(noteRepository)
}
