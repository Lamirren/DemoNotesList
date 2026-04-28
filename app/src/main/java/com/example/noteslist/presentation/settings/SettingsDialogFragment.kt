package com.example.noteslist.presentation.settings

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.noteslist.R
import com.example.noteslist.presentation.ext.appContainer
import kotlinx.coroutines.launch

class SettingsDialogFragment : DialogFragment() {
    private val viewModel: SettingsViewModel by viewModels {
        appContainer.settingsComponent().viewModelFactory()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_settings, null)
        val spacingInput = view.findViewById<EditText>(R.id.stackSpacingInput)
        val maxVisibleInput = view.findViewById<EditText>(R.id.stackMaxVisibleInput)
        val saveButton = view.findViewById<Button>(R.id.saveSettingsButton)

        lifecycleScope.launch {
            val settings = viewModel.settings.value
            spacingInput.setText(settings.stackSpacingDp.toString())
            maxVisibleInput.setText(settings.stackMaxVisible.toString())
        }

        saveButton.setOnClickListener {
            viewModel.update(
                stackSpacingDp = spacingInput.text.toString().toIntOrNull() ?: DEFAULT_SPACING,
                stackMaxVisible = maxVisibleInput.text.toString().toIntOrNull() ?: DEFAULT_STACK_MAX_VISIBLE,
            )
            dismiss()
        }

        return androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_title)
            .setView(view)
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    companion object {
        const val TAG = "SettingsDialogFragment"
        const val DEFAULT_SPACING = 40
        const val DEFAULT_STACK_MAX_VISIBLE = 3
    }
}
