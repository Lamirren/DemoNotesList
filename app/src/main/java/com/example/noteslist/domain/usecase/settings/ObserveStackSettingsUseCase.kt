package com.example.noteslist.domain.usecase.settings

import com.example.noteslist.domain.settings.SettingsRepository

class ObserveStackSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke() = repository.stackSettings

    fun current() = repository.currentStackSettings()
}
