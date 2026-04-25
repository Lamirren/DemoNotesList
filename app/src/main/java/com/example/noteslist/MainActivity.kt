package com.example.noteslist

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.navigation.fragment.NavHostFragment
import com.example.noteslist.presentation.editor.NoteEditorFragment
import com.example.noteslist.presentation.editor.NoteEditorFragmentArgs
import com.example.noteslist.presentation.list.NotesListFragmentDirections
import com.example.noteslist.presentation.navigation.NoteEditorNavArg
import com.example.noteslist.presentation.navigation.NotesHost

class MainActivity : AppCompatActivity(R.layout.activity_main), NotesHost {

    override val isTwoPane: Boolean
        get() = detailContainer?.isShown == true

    private val detailContainer: View?
        get() = findViewById(R.id.detail_container)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        normalizeNavigationState()
    }

    /**
     * Открывает editor для заметок.
     *
     * Поведение зависит от режима:
     * - two-pane: показываем editor во второй панели;
     * - single-pane: переходим на обычный экран редактора через NavController.
     */
    override fun openEditor(noteArg: NoteEditorNavArg?) {
        if (isTwoPane) {
            showEditorInPane(noteArg)
        } else {
            val navController = getNavHostFragment().navController
            navController.navigate(
                NotesListFragmentDirections.actionNotesListFragmentToNoteEditorFragment(noteArg)
            )
        }
    }

    /**
     * Закрывает editor заметок.
     *
     * - В two-pane режиме editor живет в detail_container, поэтому просто удаляем фрагмент.
     * - В single-pane режиме editor находится в back stack Navigation, поэтому делаем navigateUp().
     */
    override fun closeEditor() {
        if (isTwoPane) {
            val detailFragment = supportFragmentManager.findFragmentById(R.id.detail_container) ?: return
            supportFragmentManager.commit {
                remove(detailFragment)
            }
        } else {
            getNavHostFragment().navController.navigateUp()
        }
    }

    override fun hasOpenedEditor(): Boolean {
        return if (isTwoPane) {
            supportFragmentManager.findFragmentById(R.id.detail_container) != null
        } else {
            getNavHostFragment().navController.currentDestination?.id == R.id.noteEditorFragment
        }
    }

    /**
     * Приводит состояние навигации к корректному виду после пересоздания activity.
     *
     * Основные ветки:
     *
     * 1. Режим two-pane
     * 2. Режим single-pane
     */
    private fun normalizeNavigationState() {
        val detailFragment = supportFragmentManager.findFragmentById(R.id.detail_container)
        val navController = getNavHostFragment().navController

        if (isTwoPane) {
            /**
             * Сценарий:
             * до поворота editor был открыт как отдельный экран,
             * после поворота хотим показать его справа.
             */
            if (navController.currentDestination?.id == R.id.noteEditorFragment) {
                val args = navController.currentBackStackEntry
                    ?.arguments
                    ?.let(NoteEditorFragmentArgs::fromBundle)
                    ?.noteArg

                /**
                 * Возвращаем nav stack к экрану списка.
                 * false означает, что сам notesListFragment не удаляем.
                 */
                navController.popBackStack(R.id.notesListFragment, false)
                /**
                 * Теперь editor открываем уже не через navController,
                 * а во второй панели.
                 */
                showEditorInPane(args)
            }
        } else {
            /**
             * Сценарий:
             * до поворота editor был открыт справа в detail_container,
             * после поворота надо сделать его обычным полноэкранным экраном.
             */
            if (detailFragment != null && navController.currentDestination?.id == R.id.notesListFragment) {
                val args = NoteEditorFragmentArgs.fromBundle(detailFragment.requireArguments()).noteArg
                navController.navigate(
                    NotesListFragmentDirections.actionNotesListFragmentToNoteEditorFragment(args)
                )
            }

            /**
             * В single-pane режиме detail_container больше не нужен.
             * Даже если editor уже был перенесен в nav stack,
             * старый фрагмент справа нужно удалить.
             */
            if (detailFragment != null) {
                supportFragmentManager.commit {
                    remove(detailFragment)
                }
            }
        }
    }

    /**
     * Показывает editor в правой панели.
     *
     * Если там уже открыт editor и в нем есть несохраненные изменения,
     * то новый editor не подменяем молча, а сначала просим подтверждение закрыть.
     */
    private fun showEditorInPane(noteArg: NoteEditorNavArg?) {
        val currentEditor = supportFragmentManager.findFragmentById(R.id.detail_container) as? NoteEditorFragment
        if (currentEditor != null && currentEditor.hasUnsavedChanges()) {
            currentEditor.confirmCloseForReplacement {
                replaceEditor(noteArg)
            }
            return
        }

        replaceEditor(noteArg)
    }

    /**
     * Полностью заменяет editor во второй панели.
     *
     * Каждый раз создается новый экземпляр NoteEditorFragment
     * с новыми аргументами.
     */
    private fun replaceEditor(noteArg: NoteEditorNavArg?) {

        val fragment = NoteEditorFragment().apply {
            arguments = NoteEditorFragmentArgs(noteArg).toBundle()
        }

        supportFragmentManager.commit {
            replace(R.id.detail_container, fragment)
        }
    }

    /**
     * Поиск nav host fragment по id.
     */
    private fun getNavHostFragment(): NavHostFragment {
        return supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
    }
}
