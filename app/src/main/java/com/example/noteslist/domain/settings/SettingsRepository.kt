package com.example.noteslist.domain.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val stackSettings: Flow<StackSettings>
    fun currentStackSettings(): StackSettings
    fun shouldShowFirstLaunchShimmer(): Boolean
    suspend fun setFirstLaunchShimmerShown()
    suspend fun updateStackSettings(settings: StackSettings)
}
