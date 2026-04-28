package com.example.noteslist.data

import com.example.noteslist.data.db.NoteDao
import com.example.noteslist.data.db.toDomain
import com.example.noteslist.data.db.toEntity
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NoteRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.UUID

class PersistentNoteRepository(
    private val dao: NoteDao,
    private val ioDispatcher: CoroutineDispatcher,
    private val applicationScope: CoroutineScope,
) : NoteRepository {
    override fun observeNotes(): Flow<List<Note>> = dao.observeNotes().map { list -> list.map { it.toDomain() } }

    override suspend fun addNote(title: String, text: String, isImportant: Boolean): Note {
        val note = Note(UUID.randomUUID().toString(), title, text, LocalDateTime.now(), isImportant, false)
        writeLongerThanScreen { dao.insert(note.toEntity()) }
        return note
    }

    override suspend fun updateNote(note: Note) = writeLongerThanScreen { dao.update(note.toEntity()) }

    override suspend fun setNodeRead(noteId: String, isRead: Boolean) = writeLongerThanScreen { dao.setRead(noteId, isRead) }

    override suspend fun seedDemoNotesIfNeeded() = withContext(ioDispatcher) {
        if (dao.countNotes() == 0) dao.insertAll(createDemoNotes().map { it.toEntity() })
    }

    private suspend fun writeLongerThanScreen(block: suspend () -> Unit) {
        applicationScope.launch(ioDispatcher) { block() }.join()
    }

    private fun createDemoNotes(): List<Note> {
        val now = LocalDateTime.now()
        return listOf(
            Note("demo-1", "Это приложение с заметками", "Можно создать заметку!", now.minusMinutes(5), false, false),
            Note("demo-2", "Можно изменить заметку!", "Зажми заметку и отметь как важное", now.minusMinutes(20), true, true),
            Note("demo-3", "Сверху есть поиск", "А еще есть поддержка горизонтального режима!", now.minusHours(2), false, false),
        )
    }
}
