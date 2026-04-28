package com.example.noteslist.presentation.list

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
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
import com.example.noteslist.presentation.ext.appContainer
import com.example.noteslist.presentation.navigation.NoteEditorNavArg
import com.example.noteslist.presentation.navigation.NotesHost
import com.example.noteslist.presentation.navigation.toNavArg
import com.example.noteslist.presentation.settings.SettingsDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    private val viewModel: NotesListViewModel by viewModels {
        appContainer.notesListComponent().viewModelFactory()
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var addNoteFab: FloatingActionButton
    private lateinit var notesAdapter: NotesAdapter
    private lateinit var settingsFab: FloatingActionButton
    private lateinit var shimmerView: View

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        searchEditText = view.findViewById(R.id.searchEditText)
        addNoteFab = view.findViewById(R.id.addNoteFab)
        settingsFab = view.findViewById(R.id.settingsFab)
        shimmerView = view.findViewById(R.id.shimmerContainer)

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showExitDialog()
                }
            }
        )

        notesAdapter = NotesAdapter(
            onNoteClick = { note ->
                openEditor(note.toNavArg())
            },
            onNoteReadChanged = viewModel::onNoteReadChanged,
            onStackExpandedChanged = viewModel::onStackExpandedChanged,
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notesAdapter
            (itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
            addOnScrollListener(createFabScrollListener())
        }

        searchEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.onSearchQueryChanged(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })

        addNoteFab.setOnClickListener { openEditor(noteArg = null) }

        settingsFab.setOnClickListener {
            SettingsDialogFragment().show(childFragmentManager, SettingsDialogFragment.TAG)
        }

        observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    notesAdapter.stackSettings = state.stackSettings
                    notesAdapter.submitList(state.items)
                    shimmerView.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    recyclerView.visibility = if (state.isLoading) View.GONE else View.VISIBLE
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
                    dy > 0 && addNoteFab.isShown -> {
                        addNoteFab.hide()
                        settingsFab.hide()
                    }
                    dy < 0 && !addNoteFab.isShown -> {
                        addNoteFab.show()
                        settingsFab.show()
                    }
                    dy == 0 && !recyclerView.canScrollVertically(1) -> {
                        addNoteFab.show()
                        settingsFab.show()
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
