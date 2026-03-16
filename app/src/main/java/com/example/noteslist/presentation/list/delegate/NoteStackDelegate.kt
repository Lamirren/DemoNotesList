package com.example.noteslist.presentation.list.delegate

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.customview.NoteView
import com.example.noteslist.presentation.list.NotesListItem
import com.example.noteslist.presentation.mapper.toUi
import com.example.noteslist.presentation.stackview.NoteStackView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class NotesStackDelegate(
    private val onReadChanged: (noteId: String, isRead: Boolean) -> Unit,
    private val onExpandedChanged: (date: LocalDate, isExpanded: Boolean) -> Unit
) : AdapterDelegate {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    override fun isForViewType(item: NotesListItem): Boolean {
        return item is NotesListItem.NotesStackItem
    }

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        return ViewHolder(
            NoteStackView(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, item: NotesListItem) {
        holder as ViewHolder
        item as NotesListItem.NotesStackItem
        holder.bind(
            date = item.date,
            notes = item.notes,
            isExpanded = item.isExpanded,
            timeFormatter = timeFormatter,
            onReadChanged = onReadChanged,
            onExpandedChanged = onExpandedChanged
        )
    }

    private class ViewHolder(
        private val noteStackView: NoteStackView
    ) : RecyclerView.ViewHolder(noteStackView) {

        fun bind(
            date: LocalDate,
            notes: List<Note>,
            isExpanded: Boolean,
            timeFormatter: DateTimeFormatter,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit,
            onExpandedChanged: (date: LocalDate, isExpanded: Boolean) -> Unit
        ) {
            val sortedNotes = notes.sortedByDescending { it.createdAt }

            val noteViews = sortedNotes.map { note ->
                createNoteView(
                    parent = noteStackView,
                    date = date,
                    note = note,
                    timeFormatter = timeFormatter,
                    onReadChanged = onReadChanged,
                    onExpandedChanged = onExpandedChanged
                ) to note.createdAt
            }

            noteStackView.onExpandedChanged = { expanded ->
                onExpandedChanged(date, expanded)
            }

            noteStackView.setNotes(noteViews)
            noteStackView.setExpanded(isExpanded)
        }

        private fun createNoteView(
            parent: NoteStackView,
            date: LocalDate,
            note: Note,
            timeFormatter: DateTimeFormatter,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit,
            onExpandedChanged: (date: LocalDate, isExpanded: Boolean) -> Unit
        ): NoteView {
            var currentNote = note
            var skipNextReadToggle = false

            return NoteView(parent.context).apply {
                bind(currentNote.toUi(timeFormatter))

                onNoteClick = {
                    if (!parent.isExpanded()) {
                        skipNextReadToggle = true
                        parent.setExpanded(true)
                        onExpandedChanged(date, true)
                    }
                }

                onReadToggle = { newIsRead ->
                    if (skipNextReadToggle) {
                        skipNextReadToggle = false
                    } else {
                        currentNote = currentNote.copy(isRead = newIsRead)
                        bind(currentNote.toUi(timeFormatter))
                        onReadChanged(currentNote.id, newIsRead)
                    }
                }
            }
        }
    }
}
