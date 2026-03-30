package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.repository.NoteRepository

class ToggleNoteReadUseCase(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(noteId: String, isRead: Boolean) {
        repository.setNodeRead(noteId, isRead)
    }
}
