package com.example.noteslist

import android.app.Application
import androidx.room.Room
import com.example.noteslist.data.PersistentNoteRepository
import com.example.noteslist.data.db.NotesDatabase
import com.example.noteslist.data.settings.SharedPrefsSettingsRepository
import com.example.noteslist.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class NotesApplication : Application() {
    val appContainer: AppContainer by lazy {
        val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val database = Room.databaseBuilder(
            applicationContext,
            NotesDatabase::class.java,
            "notes.db",
        ).build()
        val noteRepository = PersistentNoteRepository(
            dao = database.noteDao(),
            ioDispatcher = Dispatchers.IO,
            applicationScope = appScope,
        )

        val settingsRepository = SharedPrefsSettingsRepository(
            prefs = getSharedPreferences("notes_settings", MODE_PRIVATE),
            ioDispatcher = Dispatchers.IO,
        )

        AppContainer(
            noteRepository = noteRepository,
            settingsRepository = settingsRepository,
        )
    }
}
