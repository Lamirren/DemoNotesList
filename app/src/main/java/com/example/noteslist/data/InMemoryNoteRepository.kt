package com.example.noteslist.data

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime
import java.util.UUID

class InMemoryNoteRepository : NoteRepository {

    private val notesFlow = MutableStateFlow(createMockNotes())

    override fun observeNotes(): Flow<List<Note>> = notesFlow

    override suspend fun addNote(
        title: String,
        text: String,
        isImportant: Boolean
    ): Note {
        val newNote = Note(
            id = UUID.randomUUID().toString(),
            title = title,
            text = text,
            createdAt = LocalDateTime.now(),
            isImportant = isImportant,
            isRead = false,
        )

        notesFlow.update { current ->
            (current + newNote).sortedByDescending { it.createdAt }
        }

        return newNote
    }

    override suspend fun updateNote(note: Note) {
        notesFlow.update { current ->
            current.map { existing ->
                if (existing.id == note.id) note else existing
            }.sortedByDescending { it.createdAt }
        }
    }

    override suspend fun seedDemoNotesIfNeeded() = Unit

    override suspend fun setNodeRead(noteId: String, isRead: Boolean) {
        notesFlow.update { current ->
            current.map { note ->
                if (note.id == noteId) {
                    note.copy(isRead = isRead)
                } else {
                    note
                }
            }
        }
    }

    private fun createMockNotes(): List<Note> {
        return listOf(
            Note(
                id = "1",
                title = "Купить продукты, но здесь должна быть длинная строка",
                text = "Молоко, яйца, хлеб, сыр, кофе. И проверить, не закончились ли батарейки. " +
                        "Кажется, закончились, рил купить надо",
                createdAt = LocalDateTime.now().minusMinutes(5),
                isImportant = false,
                isRead = false
            ),
            Note(
                id = "2",
                title = "Созвон с командой",
                text = "Обсудить текущий прогресс по задаче, зафиксировать блокеры и договориться по следующему шагу",
                createdAt = LocalDateTime.now().minusMinutes(20),
                isImportant = true,
                isRead = true
            ),
            Note(
                id = "3",
                title = "Идея для приложения",
                text = "Подумать над тем, как позже вынести хранение заметок в отдельный слой данных и подключить RecyclerView.",
                createdAt = LocalDateTime.now().minusHours(2),
                isImportant = false,
                isRead = false
            ),
            Note(
                id = "4",
                title = "Срочно оплатить подписку",
                text = "Проверить дату списания и продлить доступ.",
                createdAt = LocalDateTime.now().minusMinutes(30),
                isImportant = true,
                isRead = false
            ),
            Note(
                id = "5",
                title = "Важная заметка за вчера",
                text = "Надо не забыть отправить материалы.",
                createdAt = LocalDateTime.now().minusDays(1).minusHours(1),
                isImportant = true,
                isRead = true
            ),
            Note(
                id = "6",
                title = "Обычная заметка за вчера",
                text = "Черновик списка задач на завтра.",
                createdAt = LocalDateTime.now().minusDays(1).minusHours(2),
                isImportant = false,
                isRead = false
            ),
            Note(
                id = "7",
                title = "Еще одна обычная заметка за вчера",
                text = "Посмотреть варианты структуры RecyclerView с разными типами элементов.",
                createdAt = LocalDateTime.now().minusDays(1).minusHours(3),
                isImportant = false,
                isRead = false
            ),
            Note(
                id = "8",
                title = "Еще еще одна обычная заметка за вчера",
                text = "Посмотреть варианты структуры RecyclerView с разными типами элементов.",
                createdAt = LocalDateTime.now().minusDays(1).minusHours(4),
                isImportant = false,
                isRead = false
            ),
            Note(
                id = "9",
                title = "Еще еще еще одна обычная заметка за вчера",
                text = "Посмотреть варианты структуры RecyclerView с разными типами элементов.",
                createdAt = LocalDateTime.now().minusDays(1).minusHours(5),
                isImportant = false,
                isRead = false
            ),
        )
    }
}