package com.example.noteslist.presentation.navigation

import android.os.Parcelable
import com.example.noteslist.domain.model.Note
import kotlinx.parcelize.Parcelize
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Аргументы навигации для экрана создания/редактирования заметки.
 */
@Parcelize
data class NoteEditorNavArg(
    val id: String,
    val title: String,
    val text: String,
    /**
     * Время создания заметки в виде epoch millis.
     * Так его проще хранить и преобразовывать.
     */
    val createdAtMillis: Long,
    val isImportant: Boolean,
    val isRead: Boolean,
) : Parcelable

fun Note.toNavArg(): NoteEditorNavArg {
    val createdAtMillis = createdAt
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    return NoteEditorNavArg(
        id = id,
        title = title,
        text = text,
        createdAtMillis = createdAtMillis,
        isImportant = isImportant,
        isRead = isRead
    )
}

fun NoteEditorNavArg.toLocalDateTime(): LocalDateTime {
    return LocalDateTime.ofInstant(
        Instant.ofEpochMilli(createdAtMillis),
        ZoneId.systemDefault()
    )
}