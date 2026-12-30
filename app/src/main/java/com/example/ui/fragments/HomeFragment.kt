package com.example.ui.fragments

import androidx.compose.runtime.Composable
import com.example.model.PausaUiState
import com.example.ui.screens.HomeScreen

class HomeFragment : BasePausaFragment() {

    @Composable
    override fun FragmentContent(uiState: PausaUiState) {
        HomeScreen(
            uiState = uiState,
            onStartFocus = sharedViewModel::launchQuickFocus,
            onStartBreak = sharedViewModel::launchQuickBreak,
            onStartBreathing = sharedViewModel::launchQuickBreathing,
            onNextQuote = sharedViewModel::nextQuote,
        )
    }

    companion object {
        const val TAG = "fragment_home"
        fun newInstance(): HomeFragment = HomeFragment()
    }
}
