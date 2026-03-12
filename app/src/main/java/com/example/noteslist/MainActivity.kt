package com.example.noteslist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.noteslist.presentation.model.NoteUi
import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.customview.NoteView
import com.example.noteslist.presentation.stackview.NoteStackView
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val noteStackView = findViewById<NoteStackView>(R.id.noteStackView)
        setupNoteStack(noteStackView)
    }

    private fun setupNoteStack(noteStackView: NoteStackView) {
        val notes = createMockNotes()

        val noteViews = notes.map { note ->
            createNoteView(note, noteStackView) to note.createdAt
        }

        noteStackView.setNotes(noteViews)
    }

    private fun createNoteView(
        note: Note,
        noteStackView: NoteStackView
    ): NoteView {
        var currentNote = note

        /**
         * Пока что костыльненько
         * Нужен из-за текущей реализации NoteView:
         * при одном клике сначала срабатывает onNoteClick,
         * а потом onReadToggle.
         *
         * Поэтому, если стек был свернут и мы его только что раскрыли,
         * следующий onReadToggle в этом же клике надо проигнорировать.
         */
        var skipNextReadToggle = false

        return NoteView(this).apply {
            bind(currentNote.toUi())

            onNoteClick = {
                if (!noteStackView.isExpanded()) {
                    skipNextReadToggle = true
                    noteStackView.setExpanded(true)
                }
            }

            onReadToggle = { newIsRead ->
                if (skipNextReadToggle) {
                    skipNextReadToggle = false
                } else {
                    currentNote = currentNote.copy(isRead = newIsRead)
                    bind(currentNote.toUi())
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
            )
        )
    }

    // Временно пока что маппер поживет здесь :)
    private fun Note.toUi(): NoteUi {
        return NoteUi(
            title = title,
            text = text,
            createdAt = createdAt.format(timeFormatter),
            isImportant = isImportant,
            isRead = isRead
        )
    }
}
