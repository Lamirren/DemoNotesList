package com.example.noteslist.presentation.editor

data class NoteEditorState(
    val title: String = "",
    val text: String = "",
    val isImportant: Boolean = false,
    val isRead: Boolean = false,
    val createdAtText: String? = null,
    val isEditMode: Boolean = false,
    val titleRequiredError: Boolean = false,
    val titleTooLongError: Boolean = false,
    val hasChanges: Boolean = false,
)
