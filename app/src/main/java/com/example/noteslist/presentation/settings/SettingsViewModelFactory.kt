package com.example.noteslist.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.noteslist.domain.usecase.settings.ObserveStackSettingsUseCase
import com.example.noteslist.domain.usecase.settings.UpdateStackSettingsUseCase

class SettingsViewModelFactory(
    private val observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val updateStackSettingsUseCase: UpdateStackSettingsUseCase,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(observeStackSettingsUseCase, updateStackSettingsUseCase) as T
    }
}
