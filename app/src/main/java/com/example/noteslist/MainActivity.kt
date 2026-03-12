package com.example.noteslist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.noteslist.presentation.model.NoteUi
import com.example.noteslist.presentation.customview.NoteView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val noteView = findViewById<NoteView>(R.id.noteView)

        val note = NoteUi(
            title = "Купить продукты, но здесь должна быть длинная строка",
            text = "Молоко, яйца, хлеб, сыр, кофе. И проверить, не закончились ли батарейки. " +
                    "Кажется, закончились, рил купить надо",
            createdAt = "12.12.12",
            isImportant = true,
            isRead = false
        )

        noteView.bind(note)

        noteView.onReadToggle = { newIsRead ->
            val updatedNote = note.copy(isRead = newIsRead)
            noteView.bind(updatedNote)
        }
    }
}