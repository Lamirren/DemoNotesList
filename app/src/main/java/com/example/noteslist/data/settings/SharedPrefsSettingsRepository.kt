package com.example.noteslist.data.settings

import android.content.SharedPreferences
import com.example.noteslist.domain.settings.SettingsRepository
import com.example.noteslist.domain.settings.StackSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import androidx.core.content.edit

class SharedPrefsSettingsRepository(
    private val prefs: SharedPreferences,
    private val ioDispatcher: CoroutineDispatcher,
) : SettingsRepository {
    private val _stackSettings = MutableStateFlow(readStackSettings())
    override val stackSettings = _stackSettings.asStateFlow()

    override fun currentStackSettings(): StackSettings = _stackSettings.value

    override fun shouldShowFirstLaunchShimmer(): Boolean = prefs.getBoolean(KEY_SHOW_SHIMMER, true)

    override suspend fun setFirstLaunchShimmerShown() = withContext(ioDispatcher) {
        prefs.edit { putBoolean(KEY_SHOW_SHIMMER, false) }
    }

    override suspend fun updateStackSettings(settings: StackSettings) = withContext(ioDispatcher) {
        prefs.edit {
            putInt(KEY_STACK_SPACING, settings.stackSpacingDp)
                .putInt(KEY_STACK_MAX_VISIBLE, settings.stackMaxVisible)
        }
        _stackSettings.value = settings
    }

    private fun readStackSettings(): StackSettings = StackSettings(
        stackSpacingDp = prefs.getInt(KEY_STACK_SPACING, 40),
        stackMaxVisible = prefs.getInt(KEY_STACK_MAX_VISIBLE, 3),
    )

    private companion object {
        const val KEY_STACK_SPACING = "stack_spacing"
        const val KEY_STACK_MAX_VISIBLE = "stack_max_visible"
        const val KEY_SHOW_SHIMMER = "show_first_launch_shimmer"
    }
}
