package com.example.noteslist.presentation.mapper

import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.model.NoteUi
import java.time.format.DateTimeFormatter

fun Note.toUi(timeFormatter: DateTimeFormatter): NoteUi {
    return NoteUi(
        title = title,
        text = text,
        createdAt = createdAt.format(timeFormatter),
        isImportant = isImportant,
        isRead = isRead
    )
}
