package com.example.noteslist.domain.model

data class NoteUi(
    val title: String,
    val text: String,
    val createdAt: String,
    val isImportant: Boolean,
    val isRead: Boolean,
)
