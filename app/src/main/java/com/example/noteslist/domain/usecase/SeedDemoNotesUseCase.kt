package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.repository.NoteRepository

class SeedDemoNotesUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke() = repository.seedDemoNotesIfNeeded()
}
