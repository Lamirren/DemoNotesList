package com.example.noteslist.presentation.list

import com.example.noteslist.domain.model.Note
import java.time.LocalDate

object NotesListMapper {
    fun map(
        notes: List<Note>,
        expandedDates: Set<LocalDate>
    ): List<NotesListItem> {
        if (notes.isEmpty()) return emptyList()

        val groupedByDate = notes
            .sortedByDescending { it.createdAt }
            .groupBy { it.createdAt.toLocalDate() }

        val result = mutableListOf<NotesListItem>()

        groupedByDate
            .toSortedMap(compareByDescending { it })
            .forEach { (date, dayNotes) ->

                result += NotesListItem.DateHeader(date)

                val importantNotes = dayNotes
                    .filter { it.isImportant }
                    .sortedByDescending { it.createdAt }

                val regularNotes = dayNotes
                    .filter { !it.isImportant }
                    .sortedByDescending { it.createdAt }

                importantNotes.forEach { note ->
                    result += NotesListItem.ImportantNoteItem(note)
                }

                if (regularNotes.isNotEmpty()) {
                    result += NotesListItem.NotesStackItem(
                        date = date,
                        notes = regularNotes,
                        isExpanded = date in expandedDates
                    )
                }
            }

        return result
    }
}
