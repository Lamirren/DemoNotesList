package com.example.noteslist.presentation.list

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.example.noteslist.R
import com.example.noteslist.databinding.FragmentNotesListBinding
import com.example.noteslist.presentation.ext.appContainer
import com.example.noteslist.presentation.navigation.NoteEditorNavArg
import com.example.noteslist.presentation.navigation.NotesHost
import com.example.noteslist.presentation.navigation.toNavArg
import com.example.noteslist.presentation.settings.SettingsDialogFragment
import kotlinx.coroutines.launch

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    private var _binding: FragmentNotesListBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val viewModel: NotesListViewModel by viewModels {
        appContainer.notesListComponent().viewModelFactory()
    }

    private val notesAdapter: NotesAdapter by lazy {
        NotesAdapter(
            onNoteClick = { note ->
                openEditor(note.toNavArg())
            },
            onNoteReadChanged = viewModel::onNoteReadChanged,
            onStackExpandedChanged = viewModel::onStackExpandedChanged,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentNotesListBinding.bind(view)

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showExitDialog()
                }
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notesAdapter
            (itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
            addOnScrollListener(createFabScrollListener())
        }

        binding.searchEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.onSearchQueryChanged(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })

        binding.addNoteFab.setOnClickListener {
            openEditor(noteArg = null)
        }

        binding.settingsFab.setOnClickListener {
            SettingsDialogFragment().show(childFragmentManager, SettingsDialogFragment.TAG)
        }

        observeState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    notesAdapter.stackSettings = state.stackSettings
                    notesAdapter.submitList(state.items)

                    binding.shimmerContainer.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE

                    binding.recyclerView.visibility =
                        if (state.isLoading) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun openEditor(noteArg: NoteEditorNavArg?) {
        (requireActivity() as NotesHost).openEditor(noteArg)
    }

    private fun createFabScrollListener(): RecyclerView.OnScrollListener {
        return object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                when {
                    dy > 0 && binding.addNoteFab.isShown -> {
                        binding.addNoteFab.hide()
                        binding.settingsFab.hide()
                    }

                    dy < 0 && !binding.addNoteFab.isShown -> {
                        binding.addNoteFab.show()
                        binding.settingsFab.show()
                    }

                    dy == 0 && !recyclerView.canScrollVertically(1) -> {
                        binding.addNoteFab.show()
                        binding.settingsFab.show()
                    }
                }
            }
        }
    }

    private fun showExitDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.exit_dialog_title)
            .setMessage(R.string.exit_dialog_message)
            .setPositiveButton(R.string.exit_dialog_confirm) { _, _ ->
                requireActivity().finish()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}