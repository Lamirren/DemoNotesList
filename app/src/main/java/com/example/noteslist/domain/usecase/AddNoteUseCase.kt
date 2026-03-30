package com.example.noteslist.domain.usecase

import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.repository.NoteRepository

class AddNoteUseCase(
    private val repository: NoteRepository,
) {
    suspend operator fun invoke(
        title: String,
        text: String,
        isImportant: Boolean
    ): Note {
        return repository.addNote(
            title = title,
            text = text,
            isImportant = isImportant
        )
    }
}