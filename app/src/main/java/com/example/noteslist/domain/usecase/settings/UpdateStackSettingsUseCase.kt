package com.example.noteslist.domain.usecase.settings

import com.example.noteslist.domain.settings.SettingsRepository
import com.example.noteslist.domain.settings.StackSettings

class UpdateStackSettingsUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(settings: StackSettings) = repository.updateStackSettings(settings)
}
