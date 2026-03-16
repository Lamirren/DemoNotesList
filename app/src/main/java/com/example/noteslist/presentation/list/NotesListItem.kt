package com.example.noteslist.presentation.list

import com.example.noteslist.domain.model.Note
import java.time.LocalDate

sealed interface NotesListItem {
    val id: String

    data class DateHeader(
        val date: LocalDate
    ) : NotesListItem {
        override val id: String = "header_$date"
    }

    data class ImportantNoteItem(
        val note: Note
    ) : NotesListItem {
        override val id: String = "important_${note.id}"
    }

    data class NotesStackItem(
        val date: LocalDate,
        val notes: List<Note>,
        val isExpanded: Boolean
    ) : NotesListItem {
        override val id: String = buildString {
            append("stack_")
            append(date)
            append("_")
            append(notes.joinToString("_") { it.id })
        }
    }
}
