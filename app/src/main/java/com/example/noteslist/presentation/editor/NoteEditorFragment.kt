package com.example.noteslist.presentation.editor

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import com.example.noteslist.R
import com.example.noteslist.databinding.FragmentNoteEditorBinding
import com.example.noteslist.presentation.ext.appContainer
import com.example.noteslist.presentation.navigation.NotesHost
import com.google.android.material.textfield.TextInputEditText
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

    /**
     * Храним nullable-ссылку, потому что view у Fragment имеет отдельный lifecycle.
     */
    private var _binding: FragmentNoteEditorBinding? = null

    private inline fun withBinding(action: FragmentNoteEditorBinding.() -> Unit) {
        val binding = _binding ?: return
        action(binding)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentNoteEditorBinding.inflate(inflater, container, false)
        _binding = binding
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUi()
        observeState()
        observeEvents()
        setupBackPressHandler()
    }

    override fun onDestroyView() {
        // Обнуляем binding раньше super.onDestroyView(),
        // чтобы не держать ссылку на уничтоженную view.
        _binding = null
        super.onDestroyView()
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
     * Навешивает обработчики пользовательского ввода.
     */
    private fun setupUi() = withBinding {
        titleInputEditText.doAfterTextChanged { editable ->
            viewModel.onTitleChanged(editable?.toString().orEmpty())
        }

        noteTextInputEditText.doAfterTextChanged { editable ->
            viewModel.onTextChanged(editable?.toString().orEmpty())
        }

        importantCheckBox.setOnCheckedChangeListener { _, isChecked ->
            viewModel.onImportantChanged(isChecked)
        }

        readCheckBox.setOnCheckedChangeListener { _, isChecked ->
            viewModel.onReadChanged(isChecked)
        }

        saveButton.setOnClickListener {
            viewModel.save()
        }
    }

    /**
     * Подписка на state экрана.
     */
    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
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
     * Отрисовывает текущее состояние editor-экрана.
     */
    private fun render(state: NoteEditorState) = withBinding {
        screenTitleTextView.text = getString(
            if (state.isEditMode) {
                R.string.edit_note_screen_title
            } else {
                R.string.new_note_screen_title
            }
        )

        titleInputEditText.setTextIfDifferent(state.title)
        noteTextInputEditText.setTextIfDifferent(state.text)
        importantCheckBox.setCheckedIfDifferent(state.isImportant)
        readCheckBox.setCheckedIfDifferent(state.isRead)

        titleErrorTextView.isVisible = state.titleError
        editOnlyGroup.isVisible = state.isEditMode
        createdAtValueTextView.text = state.createdAtText.orEmpty()
        saveButton.setText(
            if (state.isEditMode) R.string.save_button else R.string.add_button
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

private fun TextInputEditText.setTextIfDifferent(value: String) {
    val current = text?.toString().orEmpty()
    if (current != value) {
        setText(value)
        setSelection(text?.length ?: 0)
    }
}

private fun CompoundButton.setCheckedIfDifferent(value: Boolean) {
    if (isChecked != value) {
        isChecked = value
    }
}
