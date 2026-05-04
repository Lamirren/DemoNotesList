package com.example.noteslist.data

import com.example.noteslist.data.db.NoteDao
import com.example.noteslist.data.db.toDomain
import com.example.noteslist.data.db.toEntity
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

class PersistentNoteRepository(
    private val dao: NoteDao,
    private val applicationScope: CoroutineScope,
) : NoteRepository {

    override fun observeNotes(): Flow<List<Note>> =
        dao.observeNotes().map { notes ->
            notes.map { it.toDomain() }
        }

    override suspend fun addNote(title: String, text: String, isImportant: Boolean): Note {
        val note = Note(
            id = UUID.randomUUID().toString(),
            title = title,
            text = text,
            createdAt = LocalDateTime.now(),
            isImportant = isImportant,
            isRead = false,
        )

        writeLongerThanScreen {
            dao.insert(note.toEntity())
        }

        return note
    }

    override suspend fun updateNote(note: Note) {
        writeLongerThanScreen {
            dao.update(note.toEntity())
        }
    }

    override suspend fun setNodeRead(noteId: String, isRead: Boolean) {
        writeLongerThanScreen {
            dao.setRead(noteId, isRead)
        }
    }

    override suspend fun seedDemoNotesIfNeeded() {
        if (dao.countNotes() == 0) {
            dao.insertAll(createDemoNotes().map { it.toEntity() })
        }
    }

    private suspend fun writeLongerThanScreen(block: suspend () -> Unit) {
        applicationScope.launch {
            block()
        }.join()
    }

    private fun createDemoNotes(): List<Note> {
        val now = LocalDateTime.now()

        return listOf(
            Note(
                id = "demo-1",
                title = "Это приложение с заметками",
                text = "Можно создать заметку!",
                createdAt = now.minusMinutes(5),
                isImportant = false,
                isRead = false,
            ),
            Note(
                id = "demo-2",
                title = "Можно изменить заметку!",
                text = "Зажми заметку и отметь как важное",
                createdAt = now.minusMinutes(20),
                isImportant = true,
                isRead = true,
            ),
            Note(
                id = "demo-3",
                title = "Сверху есть поиск",
                text = "А еще есть поддержка горизонтального режима!",
                createdAt = now.minusHours(2),
                isImportant = false,
                isRead = false,
            ),
        )
    }
}