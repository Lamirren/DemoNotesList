package com.example.noteslist.presentation.ext

import android.content.Context
import androidx.fragment.app.Fragment
import com.example.noteslist.NotesApplication
import com.example.noteslist.di.AppContainer

/**
 * Возвращает AppContainer приложения из Context.
 */
val Context.appContainer: AppContainer
    get() = (applicationContext as NotesApplication).appContainer

/**
 * Обертка для доступа к AppContainer из Fragment.
 */
val Fragment.appContainer: AppContainer
    get() = requireContext().appContainer