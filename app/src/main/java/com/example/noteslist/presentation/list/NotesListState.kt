package com.example.noteslist.presentation.list

import com.example.noteslist.domain.settings.StackSettings

data class NotesListState(
    val items: List<NotesListItem> = emptyList(),
    val stackSettings: StackSettings = StackSettings(),
    val isLoading: Boolean = false,
)
