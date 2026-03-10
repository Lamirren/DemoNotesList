package com.example.noteslist.presentation.list

import com.example.noteslist.domain.model.Note
import java.time.LocalDate

sealed interface NotesListItem {

    data class DateHeader(
        val date: LocalDate
    ) : NotesListItem

    data class ImportantNoteItem(
        val note: Note
    ) : NotesListItem

    data class NotesStackItem(
        val date: LocalDate,
        val notes: List<Note>
    ) : NotesListItem
}
