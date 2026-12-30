package com.example.ui.fragments

import androidx.compose.runtime.Composable
import com.example.model.PausaUiState
import com.example.ui.screens.SettingsScreen

class SettingsFragment : BasePausaFragment() {

    @Composable
    override fun FragmentContent(uiState: PausaUiState) {
        SettingsScreen(
            preferences = uiState.preferences,
            resetMessageVisible = uiState.resetMessageVisible,
            onSetThemeMode = sharedViewModel::setThemeMode,
            onSetWorkMinutes = sharedViewModel::setWorkMinutes,
            onSetShortBreakMinutes = sharedViewModel::setShortBreakMinutes,
            onSetLongBreakMinutes = sharedViewModel::setLongBreakMinutes,
            onSetDailyGoal = sharedViewModel::setDailyGoal,
            onSetHapticsEnabled = sharedViewModel::setHapticsEnabled,
            onSetSoundEnabled = sharedViewModel::setSoundEnabled,
            onSetAutoStartBreak = sharedViewModel::setAutoStartBreak,
            onResetTodayStats = sharedViewModel::resetTodayStats,
        )
    }

    companion object {
        const val TAG = "fragment_settings"
        fun newInstance(): SettingsFragment = SettingsFragment()
    }
}
