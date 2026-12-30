package com.example.ui.fragments

import androidx.compose.runtime.Composable
import com.example.model.PausaUiState
import com.example.ui.screens.FocusScreen

class FocusFragment : BasePausaFragment() {

    @Composable
    override fun FragmentContent(uiState: PausaUiState) {
        FocusScreen(
            focusState = uiState.focus,
            dailyGoal = uiState.preferences.dailyGoalSessions,
            onSelectMode = sharedViewModel::selectFocusMode,
            onSelectPresetMinutes = sharedViewModel::selectPresetMinutes,
            onUpdateIntention = sharedViewModel::updateIntention,
            onToggleTimer = sharedViewModel::toggleFocusTimer,
            onResetTimer = sharedViewModel::resetFocusTimer,
            onSkipPhase = sharedViewModel::skipFocusPhase,
        )
    }

    companion object {
        const val TAG = "fragment_focus"
        fun newInstance(): FocusFragment = FocusFragment()
    }
}
