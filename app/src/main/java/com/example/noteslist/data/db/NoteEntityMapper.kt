package com.example.noteslist.data.db

import com.example.noteslist.domain.model.Note
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

private val zone: ZoneId = ZoneId.systemDefault()

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    text = text,
    createdAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtMillis), zone),
    isImportant = isImportant,
    isRead = isRead,
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    text = text,
    createdAtMillis = createdAt.atZone(zone).toInstant().toEpochMilli(),
    isImportant = isImportant,
    isRead = isRead,
)
