package com.example.noteslist.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.settings.StackSettings
import com.example.noteslist.domain.usecase.settings.ObserveStackSettingsUseCase
import com.example.noteslist.domain.usecase.settings.UpdateStackSettingsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    observeStackSettingsUseCase: ObserveStackSettingsUseCase,
    private val updateStackSettingsUseCase: UpdateStackSettingsUseCase,
) : ViewModel() {

    val settings = observeStackSettingsUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(UI_STATE_STOP_TIMEOUT_MILLIS),
        initialValue = observeStackSettingsUseCase.current(),
    )

    fun update(stackSpacingDp: Int, stackMaxVisible: Int) {
        viewModelScope.launch {
            updateStackSettingsUseCase(
                StackSettings(
                    stackSpacingDp = stackSpacingDp.coerceIn(MIN_STACK_SPACING_DP, MAX_STACK_SPACING_DP),
                    stackMaxVisible = stackMaxVisible.coerceIn(MIN_STACK_MAX_VISIBLE, MAX_STACK_MAX_VISIBLE),
                )
            )
        }
    }

    companion object {
        const val MIN_STACK_SPACING_DP = 8
        const val MAX_STACK_SPACING_DP = 96

        const val MIN_STACK_MAX_VISIBLE = 1
        const val MAX_STACK_MAX_VISIBLE = 10

        const val UI_STATE_STOP_TIMEOUT_MILLIS = 5_000L
    }
}