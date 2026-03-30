package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.repository.NoteRepository

class ObserveNotesUseCase(
    private val repository: NoteRepository
) {
    operator fun invoke() = repository.observeNotes()
}
