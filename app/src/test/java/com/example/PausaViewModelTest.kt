package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppDestination
import com.example.model.BreathingPattern
import com.example.model.BreathingPhase
import com.example.model.FocusMode
import com.example.model.PausaQuotes
import com.example.model.TimerStatus
import com.example.ui.PausaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PausaViewModelTest {

    private lateinit var viewModel: PausaViewModel

    @Before
    fun setUp() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        viewModel = PausaViewModel(application)
    }

    @Test
    fun `initial state defaults to Home in idle focus mode`() {
        val state = viewModel.uiState.value
        assertEquals(AppDestination.HOME, state.currentDestination)
        assertEquals(FocusMode.WORK, state.focus.mode)
        assertEquals(TimerStatus.IDLE, state.focus.status)
        assertEquals(25 * 60, state.focus.remainingSeconds)
        assertEquals(BreathingPhase.READY, state.breathing.phase)
    }

    @Test
    fun `navigateTo updates current destination`() {
        viewModel.navigateTo(AppDestination.FOCUS)
        assertEquals(AppDestination.FOCUS, viewModel.uiState.value.currentDestination)

        viewModel.navigateTo(AppDestination.BREATHE)
        assertEquals(AppDestination.BREATHE, viewModel.uiState.value.currentDestination)

        viewModel.navigateTo(AppDestination.SETTINGS)
        assertEquals(AppDestination.SETTINGS, viewModel.uiState.value.currentDestination)

        viewModel.navigateTo(AppDestination.HOME)
        assertEquals(AppDestination.HOME, viewModel.uiState.value.currentDestination)
    }

    @Test
    fun `nextQuote advances and wraps around curated quotes`() {
        val total = PausaQuotes.items.size
        repeat(total) {
            viewModel.nextQuote()
        }
        assertEquals(0, viewModel.uiState.value.quoteIndex)

        viewModel.nextQuote()
        assertEquals(1, viewModel.uiState.value.quoteIndex)
    }

    @Test
    fun `selectFocusMode updates mode and resets timer duration`() {
        viewModel.selectFocusMode(FocusMode.SHORT_BREAK)
        assertEquals(FocusMode.SHORT_BREAK, viewModel.uiState.value.focus.mode)
        assertEquals(5 * 60, viewModel.uiState.value.focus.totalSeconds)
        assertEquals(5 * 60, viewModel.uiState.value.focus.remainingSeconds)

        viewModel.selectFocusMode(FocusMode.LONG_BREAK)
        assertEquals(FocusMode.LONG_BREAK, viewModel.uiState.value.focus.mode)
        assertEquals(15 * 60, viewModel.uiState.value.focus.totalSeconds)
    }

    @Test
    fun `selectPresetMinutes clamps range and updates work duration`() {
        viewModel.selectPresetMinutes(45)
        assertEquals(45 * 60, viewModel.uiState.value.focus.totalSeconds)
        assertEquals(45 * 60, viewModel.uiState.value.focus.remainingSeconds)

        viewModel.selectPresetMinutes(120)
        assertEquals(90 * 60, viewModel.uiState.value.focus.totalSeconds)

        viewModel.selectPresetMinutes(1)
        assertEquals(5 * 60, viewModel.uiState.value.focus.totalSeconds)
    }

    @Test
    fun `updateIntention stores text up to 60 characters`() {
        val longText = "a".repeat(80)
        viewModel.updateIntention(longText)
        assertEquals(60, viewModel.uiState.value.focus.intention.length)
    }

    @Test
    fun `selectBreathingPattern resets phase and cycle counter`() {
        viewModel.selectBreathingPattern(BreathingPattern.BOX)
        val breathing = viewModel.uiState.value.breathing
        assertEquals(BreathingPattern.BOX, breathing.pattern)
        assertEquals(BreathingPhase.READY, breathing.phase)
        assertEquals(4, breathing.phaseDurationSeconds)
        assertEquals(1, breathing.currentCycle)
        assertFalse(breathing.isRunning)
    }

    @Test
    fun `selectTargetCycles clamps between 1 and 20`() {
        viewModel.selectTargetCycles(8)
        assertEquals(8, viewModel.uiState.value.breathing.targetCycles)

        viewModel.selectTargetCycles(0)
        assertEquals(1, viewModel.uiState.value.breathing.targetCycles)

        viewModel.selectTargetCycles(30)
        assertEquals(20, viewModel.uiState.value.breathing.targetCycles)
    }

    @Test
    fun `launchQuickBreathing selects 478 pattern and navigates to Breathe`() {
        viewModel.selectBreathingPattern(BreathingPattern.COHERENT)
        viewModel.launchQuickBreathing()

        assertEquals(AppDestination.BREATHE, viewModel.uiState.value.currentDestination)
        assertEquals(BreathingPattern.RELAXING_478, viewModel.uiState.value.breathing.pattern)
    }

    @Test
    fun `skipFocusPhase alternates between work and break`() {
        viewModel.skipFocusPhase()
        assertEquals(FocusMode.SHORT_BREAK, viewModel.uiState.value.focus.mode)

        viewModel.skipFocusPhase()
        assertEquals(FocusMode.WORK, viewModel.uiState.value.focus.mode)
    }

    @Test
    fun `resetTodayStats clears counters and displays confirmation message`() {
        viewModel.resetTodayStats()
        val state = viewModel.uiState.value
        assertEquals(0, state.completedWorkSessionsToday)
        assertEquals(0, state.focusedMinutesToday)
        assertEquals(0, state.breathing.completedCyclesToday)
        assertTrue(state.resetMessageVisible)
    }
}
