package com.example.noteslist.domain.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val stackSettings: Flow<StackSettings>
    fun currentStackSettings(): StackSettings
    suspend fun updateStackSettings(settings: StackSettings)
}
