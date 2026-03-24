package com.example.noteslist.presentation.list.delegate

import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.presentation.ext.dpToInt
import com.example.noteslist.presentation.list.NoteListDefaults
import com.example.noteslist.presentation.list.NotesListItem
import java.time.format.DateTimeFormatter

class DateHeaderDelegate : AdapterDelegate {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    override fun isForViewType(item: NotesListItem): Boolean {
        return item is NotesListItem.DateHeader
    }

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        return ViewHolder(
            TextView(parent.context).apply {
                textSize = 18f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(
                    dpToInt(NoteListDefaults.LEFT_PADDING_DP),
                    dpToInt(NoteListDefaults.TOP_PADDING_DP),
                    dpToInt(NoteListDefaults.RIGHT_PADDING_DP),
                    dpToInt(NoteListDefaults.BOTTOM_PADDING_DP)
                )
            }
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, item: NotesListItem) {
        holder as ViewHolder
        item as NotesListItem.DateHeader
        holder.bind(item.date.format(dateFormatter))
    }

    private class ViewHolder(
        private val textView: TextView
    ) : RecyclerView.ViewHolder(textView) {

        fun bind(text: String) {
            textView.text = text
        }
    }
}
