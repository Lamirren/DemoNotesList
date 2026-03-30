package com.example.noteslist.presentation.navigation

/**
 * Контракт для контейнера, который умеет открывать и закрывать editor.
 *
 * Обычно его реализует [com.example.noteslist.MainActivity], а фрагменты работают через этот интерфейс,
 * не завязываясь напрямую на конкретную activity.
 */
interface NotesHost {
    /**
     * `true`, если UI сейчас работает в двухпанельном режиме:
     * список и editor могут быть показаны одновременно.
     */
    val isTwoPane: Boolean

    /**
     * Открывает editor для создания новой заметки или редактирования существующей.
     *
     * @param noteArg данные, которые передаются при переходе, `null` означает создание новой заметки.
     */
    fun openEditor(noteArg: NoteEditorNavArg?)
    fun closeEditor()
    fun hasOpenedEditor(): Boolean
}
