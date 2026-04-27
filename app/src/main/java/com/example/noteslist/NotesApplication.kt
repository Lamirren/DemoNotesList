package com.example.noteslist

import android.app.Application
import com.example.noteslist.data.InMemoryNoteRepository
import com.example.noteslist.di.AppContainer

class NotesApplication : Application() {
    val appContainer: AppContainer by lazy {
        val noteRepository = InMemoryNoteRepository()

        AppContainer(
            noteRepository = noteRepository,
        )
    }
}
