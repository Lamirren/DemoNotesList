package com.example.noteslist.presentation.list

import androidx.recyclerview.widget.DiffUtil

object NotesDiffCallback : DiffUtil.ItemCallback<NotesListItem>() {

    override fun areItemsTheSame(oldItem: NotesListItem, newItem: NotesListItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: NotesListItem, newItem: NotesListItem): Boolean {
        return oldItem == newItem
    }
}
