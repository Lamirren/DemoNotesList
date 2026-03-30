package com.example.noteslist.presentation.list.delegate

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.customview.NoteView
import com.example.noteslist.presentation.list.NotesListItem
import com.example.noteslist.presentation.mapper.toUi
import java.time.format.DateTimeFormatter

class ImportantNoteDelegate(
    private val onNoteClick: (Note) -> Unit,
    private val onReadChanged: (noteId: String, isRead: Boolean) -> Unit
) : AdapterDelegate {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    override fun isForViewType(item: NotesListItem): Boolean {
        return item is NotesListItem.ImportantNoteItem
    }

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        return ViewHolder(
            NoteView(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, item: NotesListItem) {
        holder as ViewHolder
        item as NotesListItem.ImportantNoteItem
        holder.bind(item.note, timeFormatter, onNoteClick, onReadChanged)
    }

    private class ViewHolder(
        private val noteView: NoteView
    ) : RecyclerView.ViewHolder(noteView) {

        fun bind(
            note: Note,
            timeFormatter: DateTimeFormatter,
            onNoteClick: (Note) -> Unit,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit
        ) {
            var currentNote = note

            noteView.bind(currentNote.toUi(timeFormatter))

            noteView.onNoteClick = {
                onNoteClick(currentNote)
            }

            noteView.onReadLongClick = { newIsRead ->
                currentNote = currentNote.copy(isRead = newIsRead)
                noteView.bind(currentNote.toUi(timeFormatter))
                onReadChanged(currentNote.id, newIsRead)
            }
        }
    }
}
