package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.model.Note
import com.example.noteslist.domain.settings.StackSettings
import com.example.noteslist.presentation.list.delegate.AdapterDelegate
import com.example.noteslist.presentation.list.delegate.DateHeaderDelegate
import com.example.noteslist.presentation.list.delegate.ImportantNoteDelegate
import com.example.noteslist.presentation.list.delegate.NoteStackDelegate
import java.time.LocalDate

class NotesAdapter(
    onNoteClick: (Note) -> Unit,
    onNoteReadChanged: (noteId: String, isRead: Boolean) -> Unit,
    onStackExpandedChanged: (date: LocalDate, isExpanded: Boolean) -> Unit
) : ListAdapter<NotesListItem, RecyclerView.ViewHolder>(NotesDiffCallback) {

    private val delegates: List<AdapterDelegate> = listOf(
        DateHeaderDelegate(),
        ImportantNoteDelegate(
            onNoteClick = onNoteClick,
            onReadChanged = onNoteReadChanged
        ),
        NoteStackDelegate(
            onNoteClick = onNoteClick,
            onReadChanged = onNoteReadChanged,
            onExpandedChanged = onStackExpandedChanged
        ) { stackSettings }
    )

    var stackSettings: StackSettings = StackSettings()
        set(value) {
            if (field != value) {
                field = value
                notifyItemRangeChanged(
                    0,
                    itemCount,
                    PAYLOAD_STACK_SETTINGS_CHANGED
                )
            }
        }

    override fun getItemViewType(position: Int): Int {
        val item = getItem(position)
        return delegates.indexOfFirst { it.isForViewType(item) }
            .takeIf { it >= 0 }
            ?: error("No delegate found for item=$item")
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return delegates[viewType].onCreateViewHolder(parent)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        delegates[getItemViewType(position)].onBindViewHolder(holder, item)
    }

    companion object {
        private const val PAYLOAD_STACK_SETTINGS_CHANGED = "payload_stack_settings_changed"
    }
}