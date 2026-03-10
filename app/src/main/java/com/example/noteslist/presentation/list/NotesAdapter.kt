package com.example.noteslist.presentation.list

import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.model.Note
import com.example.noteslist.presentation.customview.NoteView
import com.example.noteslist.presentation.ext.dpToInt
import com.example.noteslist.presentation.mapper.toUi
import com.example.noteslist.presentation.stackview.NoteStackView
import java.time.format.DateTimeFormatter

class NotesAdapter(
    private val onImportantNoteReadChanged: (noteId: String, isRead: Boolean) -> Unit,
    private val onStackNoteReadChanged: (noteId: String, isRead: Boolean) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    private val items = mutableListOf<NotesListItem>()

    fun submitItems(newItems: List<NotesListItem>) {
        items.clear()
        items += newItems
        notifyDataSetChanged() // Возможно стоит переехать на ListAdapter + DiffUtil?
    }

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is NotesListItem.DateHeader -> VIEW_TYPE_DATE_HEADER
            is NotesListItem.ImportantNoteItem -> VIEW_TYPE_IMPORTANT_NOTE
            is NotesListItem.NotesStackItem -> VIEW_TYPE_NOTES_STACK
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_DATE_HEADER -> DateHeaderViewHolder(
                TextView(parent.context).apply {
                    textSize = 18f
                    setTypeface(typeface, Typeface.BOLD)
                    setPadding(
                        dpToInt(4f),
                        dpToInt(12f),
                        dpToInt(4f),
                        dpToInt(12f)
                    )
                }
            )

            VIEW_TYPE_IMPORTANT_NOTE -> ImportantNoteViewHolder(
                NoteView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
            )

            VIEW_TYPE_NOTES_STACK -> NotesStackViewHolder(
                NoteStackView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
            )

            else -> error("Unknown viewType=$viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is NotesListItem.DateHeader -> {
                (holder as DateHeaderViewHolder).bind(item.date.format(dateFormatter))
            }

            is NotesListItem.ImportantNoteItem -> {
                (holder as ImportantNoteViewHolder).bind(
                    note = item.note,
                    timeFormatter = timeFormatter,
                    onReadChanged = onImportantNoteReadChanged
                )
            }

            is NotesListItem.NotesStackItem -> {
                (holder as NotesStackViewHolder).bind(
                    notes = item.notes,
                    timeFormatter = timeFormatter,
                    onReadChanged = onStackNoteReadChanged
                )
            }
        }
    }

    private class DateHeaderViewHolder(
        private val textView: TextView
    ) : RecyclerView.ViewHolder(textView) {

        fun bind(text: String) {
            textView.text = text
        }
    }

    private class ImportantNoteViewHolder(
        private val noteView: NoteView
    ) : RecyclerView.ViewHolder(noteView) {

        fun bind(
            note: Note,
            timeFormatter: DateTimeFormatter,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit
        ) {
            var currentNote = note

            noteView.bind(currentNote.toUi(timeFormatter))

            noteView.onNoteClick = {
                val newIsRead = !currentNote.isRead
                currentNote = currentNote.copy(isRead = newIsRead)
                noteView.bind(currentNote.toUi(timeFormatter))
                onReadChanged(currentNote.id, newIsRead)
            }

            noteView.onReadToggle = null
        }
    }

    private class NotesStackViewHolder(
        private val noteStackView: NoteStackView
    ) : RecyclerView.ViewHolder(noteStackView) {

        fun bind(
            notes: List<Note>,
            timeFormatter: DateTimeFormatter,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit
        ) {
            val noteViews = notes.map { note ->
                createNoteView(
                    parent = noteStackView,
                    note = note,
                    timeFormatter = timeFormatter,
                    onReadChanged = onReadChanged
                ) to note.createdAt
            }

            noteStackView.setNotes(noteViews)
        }

        private fun createNoteView(
            parent: NoteStackView,
            note: Note,
            timeFormatter: DateTimeFormatter,
            onReadChanged: (noteId: String, isRead: Boolean) -> Unit
        ): NoteView {
            var currentNote = note
            var skipNextReadToggle = false

            return NoteView(parent.context).apply {
                bind(currentNote.toUi(timeFormatter))

                onNoteClick = {
                    if (!parent.isExpanded()) {
                        skipNextReadToggle = true
                        parent.setExpanded(true)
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

    companion object {
        private const val VIEW_TYPE_DATE_HEADER = 0
        private const val VIEW_TYPE_IMPORTANT_NOTE = 1
        private const val VIEW_TYPE_NOTES_STACK = 2
    }
}
