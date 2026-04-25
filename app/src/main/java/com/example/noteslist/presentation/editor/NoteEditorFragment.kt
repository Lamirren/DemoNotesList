package com.example.noteslist.presentation.editor

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.activity.OnBackPressedCallback
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import com.example.noteslist.R
import com.example.noteslist.presentation.ext.appContainer
import com.example.noteslist.presentation.navigation.NotesHost
import kotlinx.coroutines.launch

class NoteEditorFragment : Fragment() {

    /**
     * Аргументы навигации для editor-экрана.
     *
     * noteArg == null - создание новой заметки,
     * noteArg != null - редактирование существующей.
     */
    private val args: NoteEditorFragmentArgs by navArgs()

    private val viewModel: NoteEditorViewModel by viewModels {
        NoteEditorViewModelFactory(
            noteArg = args.noteArg,
            addNoteUseCase = appContainer.addNoteUseCase,
            updateNoteUseCase = appContainer.updateNoteUseCase
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val composeView = ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val state = viewModel.state.collectAsStateWithLifecycle().value

                MaterialTheme {
                    NoteEditorScreen(
                        state = state,
                        onTitleChanged = viewModel::onTitleChanged,
                        onTextChanged = viewModel::onTextChanged,
                        onImportantChanged = viewModel::onImportantChanged,
                        onReadChanged = viewModel::onReadChanged,
                        onSaveClick = viewModel::save
                    )
                }
            }
        }

        return ScrollView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFillViewport = true
            addView(composeView)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBackPressHandler()
        observeEvents()
    }

    /**
     * Обработка запроса на закрытие editor.
     *
     * Если есть несохраненные изменения, сначала спрашиваем подтверждение.
     * Иначе просто закрываем экран.
     */
    fun handleCloseRequest() {
        if (viewModel.hasUnsavedChanges()) {
            showDiscardChangesDialog()
        } else {
            closeEditor()
        }
    }

    /**
     * Нужен внешнему контейнеру, чтобы понять,
     * можно ли закрывать/заменять editor без подтверждения.
     */
    fun hasUnsavedChanges(): Boolean {
        return viewModel.hasUnsavedChanges()
    }

    /**
     * Используется, когда текущий editor хотят заменить другим editor-экраном
     * (например, пользователь нажал на другую заметку в two-pane режиме).
     */
    fun confirmCloseForReplacement(onConfirmed: () -> Unit) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.discard_changes_dialog_title)
            .setMessage(R.string.discard_changes_dialog_message)
            .setPositiveButton(R.string.discard_changes_dialog_confirm) { _, _ ->
                onConfirmed()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /**
     * Подписка на одноразовые события.
     */
    private fun observeEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        NoteEditorEvent.Close -> closeEditor()
                    }
                }
            }
        }
    }

    /**
     * Перехватываем системную кнопку "назад" на уровне Fragment.
     *
     * Это нужно, чтобы вместо мгновенного закрытия экрана сначала проверить,
     * есть ли несохраненные изменения.
     */
    private fun setupBackPressHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleCloseRequest()
                }
            }
        )
    }

    /**
     * Диалог подтверждения закрытия editor при несохраненных изменениях.
     */
    private fun showDiscardChangesDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.discard_changes_dialog_title)
            .setMessage(R.string.discard_changes_dialog_message)
            .setPositiveButton(R.string.discard_changes_dialog_confirm) { _, _ ->
                closeEditor()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun closeEditor() {
        val host = activity as? NotesHost ?: return
        host.closeEditor()
    }
}