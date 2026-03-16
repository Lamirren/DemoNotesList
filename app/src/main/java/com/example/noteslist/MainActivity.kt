package com.example.noteslist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.list.NotesAdapter
import com.example.noteslist.presentation.list.NotesListMapper
import java.time.LocalDate
import java.time.LocalDateTime

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotesAdapter

    private var notes: List<Note> = emptyList()

    /**
     * Храним раскрытые группы по дате вне View,
     * чтобы состояние не терялось после submitList()
     */
    private val expandedDates = mutableSetOf<LocalDate>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)

        adapter = NotesAdapter(
            onImportantNoteReadChanged = ::onNoteReadChanged,
            onStackNoteReadChanged = ::onNoteReadChanged,
            onStackExpandedChanged = ::onStackExpandedChanged
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        notes = createMockNotes()
        renderNotes()
    }

    private fun renderNotes() {
        val items = NotesListMapper.map(
            notes = notes,
            expandedDates = expandedDates
        )
        adapter.submitList(items)
    }

    private fun onNoteReadChanged(noteId: String, isRead: Boolean) {
        notes = notes.map { note ->
            if (note.id == noteId) {
                note.copy(isRead = isRead)
            } else {
                note
            }
        }
        renderNotes()
    }

    private fun onStackExpandedChanged(date: LocalDate, isExpanded: Boolean) {
        if (isExpanded) {
            expandedDates += date
        } else {
            expandedDates -= date
        }
        renderNotes()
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