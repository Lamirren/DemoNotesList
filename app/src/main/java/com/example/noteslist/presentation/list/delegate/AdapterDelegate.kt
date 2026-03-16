package com.example.noteslist.presentation.list.delegate

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.list.NotesListItem

interface AdapterDelegate {
    fun isForViewType(item: NotesListItem): Boolean
    fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder
    fun onBindViewHolder(holder: RecyclerView.ViewHolder, item: NotesListItem)
}