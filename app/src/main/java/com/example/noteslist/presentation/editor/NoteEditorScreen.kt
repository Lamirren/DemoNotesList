package com.example.noteslist.presentation.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.noteslist.R

@Composable
fun NoteEditorScreen(
    state: NoteEditorState,
    onTitleChanged: (String) -> Unit,
    onTextChanged: (String) -> Unit,
    onImportantChanged: (Boolean) -> Unit,
    onReadChanged: (Boolean) -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(
                if (state.isEditMode) R.string.edit_note_screen_title else R.string.new_note_screen_title
            ),
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.title_hint)) },
            singleLine = true,
            isError = state.titleError
        )

        if (state.titleError) {
            Text(
                text = stringResource(R.string.title_required_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedTextField(
            value = state.text,
            onValueChange = onTextChanged,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            label = { Text(stringResource(R.string.note_text_hint)) }
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.isImportant,
                onCheckedChange = onImportantChanged
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.important_label))
        }

        if (state.isEditMode) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = state.isRead,
                    onCheckedChange = onReadChanged
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.read_label))
            }

            state.createdAtText?.let { createdAtText ->
                Text(
                    text = stringResource(R.string.created_at_label, createdAtText),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (state.isEditMode) R.string.save_button else R.string.add_button
                )
            )
        }
    }
}
