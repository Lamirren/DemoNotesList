package com.example.noteslist.domain.usecase.settings

import com.example.noteslist.domain.settings.SettingsRepository

class FirstLaunchShimmerUseCase(private val repository: SettingsRepository) {
    fun shouldShow(): Boolean = repository.shouldShowFirstLaunchShimmer()
    suspend fun markShown() = repository.setFirstLaunchShimmerShown()
}
