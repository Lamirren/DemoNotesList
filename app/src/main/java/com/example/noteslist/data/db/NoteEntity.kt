package com.example.noteslist.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val text: String,
    val createdAtMillis: Long,
    val isImportant: Boolean,
    val isRead: Boolean,
)
