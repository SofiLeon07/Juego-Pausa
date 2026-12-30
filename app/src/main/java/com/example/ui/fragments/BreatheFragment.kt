package com.example.ui.fragments

import androidx.compose.runtime.Composable
import com.example.model.PausaUiState
import com.example.ui.screens.BreatheScreen

class BreatheFragment : BasePausaFragment() {

    @Composable
    override fun FragmentContent(uiState: PausaUiState) {
        BreatheScreen(
            breathingState = uiState.breathing,
            onSelectPattern = sharedViewModel::selectBreathingPattern,
            onSelectTargetCycles = sharedViewModel::selectTargetCycles,
            onToggleBreathing = sharedViewModel::toggleBreathing,
        )
    }

    companion object {
        const val TAG = "fragment_breathe"
        fun newInstance(): BreatheFragment = BreatheFragment()
    }
}
