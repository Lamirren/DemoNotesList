package com.example.noteslist.presentation.list.delegate

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.settings.StackSettings
import com.example.noteslist.presentation.customview.NoteView
import com.example.noteslist.presentation.list.NotesListItem
import com.example.noteslist.presentation.mapper.toUi
import com.example.noteslist.presentation.stackview.NoteStackView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class NoteStackDelegate(
    private val onNoteClick: (Note) -> Unit,
    private val onReadChanged: (noteId: String, isRead: Boolean) -> Unit,
    private val onExpandedChanged: (date: LocalDate, isExpanded: Boolean) -> Unit,
    private val stackSettingsProvider: () -> StackSettings,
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
            stackSettings = stackSettingsProvider(),
            timeFormatter = timeFormatter,
            onNoteClick = onNoteClick,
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
            stackSettings: StackSettings,
            timeFormatter: DateTimeFormatter,
            onNoteClick: (Note) -> Unit,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit,
            onExpandedChanged: (date: LocalDate, isExpanded: Boolean) -> Unit
        ) {
            val sortedNotes = notes.sortedByDescending { it.createdAt }
            val contentSignature = 31 * date.hashCode() + sortedNotes.hashCode()

            val noteViews = sortedNotes.map { note ->
                createNoteView(
                    parent = noteStackView,
                    note = note,
                    timeFormatter = timeFormatter,
                    onNoteSelected = onNoteClick,
                    onReadChanged = onReadChanged,
                ) to note.createdAt
            }

            noteStackView.setStackSettings(stackSettings)

            noteStackView.onExpandedChanged = { expanded ->
                onExpandedChanged(date, expanded)
            }

            noteStackView.setNotes(
                noteViewsWithDate = noteViews,
                contentSignature = contentSignature
            )
            noteStackView.setExpanded(isExpanded)
        }

        private fun createNoteView(
            parent: NoteStackView,
            note: Note,
            timeFormatter: DateTimeFormatter,
            onNoteSelected: (Note) -> Unit,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit,
        ): NoteView {
            var currentNote = note

            return NoteView(parent.context).apply {
                bind(currentNote.toUi(timeFormatter))

                this.onNoteClick = {
                    if (parent.isExpanded()) {
                        onNoteSelected(currentNote)
                    } else {
                        parent.expandWithAnimation()
                    }
                }

                onReadLongClick = { newIsRead ->
                    currentNote = currentNote.copy(isRead = newIsRead)
                    bind(currentNote.toUi(timeFormatter))
                    onReadChanged(currentNote.id, newIsRead)
                }
            }
        }
    }
}
