package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.model.AppDestination
import com.example.model.BreathingPattern
import com.example.model.BreathingPhase
import com.example.model.FocusMode
import com.example.model.FocusRound
import com.example.model.PausaPreferences
import com.example.model.PausaQuotes
import com.example.model.PausaUiState
import com.example.model.ThemeMode
import com.example.model.TimerStatus
import com.example.util.FeedbackHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

class PausaViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application.applicationContext)
    private val feedbackHelper = FeedbackHelper(application.applicationContext)

    private val _uiState = MutableStateFlow(PausaUiState())
    val uiState: StateFlow<PausaUiState> = _uiState.asStateFlow()

    private var focusTimerJob: Job? = null
    private var breathingJob: Job? = null
    private var resetBannerJob: Job? = null
    private var roundCounter: Long = 0L

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { current ->
                    val shouldSyncDuration = current.focus.status == TimerStatus.IDLE
                    val updatedSeconds = if (shouldSyncDuration) {
                        durationForMode(current.focus.mode, prefs) * 60
                    } else {
                        current.focus.totalSeconds
                    }
                    val updatedRemaining = if (shouldSyncDuration) {
                        updatedSeconds
                    } else {
                        current.focus.remainingSeconds
                    }
                    current.copy(
                        preferences = prefs,
                        focus = current.focus.copy(
                            totalSeconds = updatedSeconds,
                            remainingSeconds = updatedRemaining,
                        ),
                    )
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun nextQuote() {
        _uiState.update {
            it.copy(quoteIndex = (it.quoteIndex + 1) % PausaQuotes.items.size)
        }
    }

    // --- Home Quick Actions ---

    fun launchQuickFocus() {
        selectFocusMode(FocusMode.WORK)
        navigateTo(AppDestination.FOCUS)
        if (_uiState.value.focus.status != TimerStatus.RUNNING) {
            toggleFocusTimer()
        }
    }

    fun launchQuickBreak() {
        selectFocusMode(FocusMode.SHORT_BREAK)
        navigateTo(AppDestination.FOCUS)
        if (_uiState.value.focus.status != TimerStatus.RUNNING) {
            toggleFocusTimer()
        }
    }

    fun launchQuickBreathing() {
        selectBreathingPattern(BreathingPattern.RELAXING_478)
        navigateTo(AppDestination.BREATHE)
    }

    // --- Focus Timer Actions ---

    fun selectFocusMode(mode: FocusMode) {
        focusTimerJob?.cancel()
        val seconds = durationForMode(mode, _uiState.value.preferences) * 60
        _uiState.update {
            it.copy(
                focus = it.focus.copy(
                    mode = mode,
                    status = TimerStatus.IDLE,
                    totalSeconds = seconds,
                    remainingSeconds = seconds,
                ),
            )
        }
    }

    fun selectPresetMinutes(minutes: Int) {
        if (_uiState.value.focus.status == TimerStatus.RUNNING) return
        val clamped = minutes.coerceIn(5, 90)
        _uiState.update {
            it.copy(
                focus = it.focus.copy(
                    mode = FocusMode.WORK,
                    status = TimerStatus.IDLE,
                    totalSeconds = clamped * 60,
                    remainingSeconds = clamped * 60,
                ),
            )
        }
    }

    fun updateIntention(text: String) {
        _uiState.update {
            it.copy(focus = it.focus.copy(intention = text.take(60)))
        }
    }

    fun toggleFocusTimer() {
        when (_uiState.value.focus.status) {
            TimerStatus.RUNNING -> pauseFocusTimer()
            TimerStatus.IDLE, TimerStatus.PAUSED -> startFocusTimer()
            TimerStatus.FINISHED -> {
                resetFocusTimer()
                startFocusTimer()
            }
        }
    }

    private fun startFocusTimer() {
        val currentFocus = _uiState.value.focus
        if (currentFocus.remainingSeconds <= 0) {
            resetFocusTimer()
        }
        val initialRemainingMs = _uiState.value.focus.remainingSeconds * 1000L
        val endRealtimeMs = SystemClock.elapsedRealtime() + initialRemainingMs

        if (_uiState.value.preferences.hapticsEnabled) {
            feedbackHelper.gentlePulse(28L)
        }

        _uiState.update {
            it.copy(focus = it.focus.copy(status = TimerStatus.RUNNING))
        }

        focusTimerJob?.cancel()
        focusTimerJob = viewModelScope.launch {
            while (true) {
                val leftMs = endRealtimeMs - SystemClock.elapsedRealtime()
                if (leftMs <= 0L) {
                    onFocusTimerFinished()
                    break
                }
                val leftSeconds = ceil(leftMs / 1000.0).toInt().coerceAtLeast(0)
                _uiState.update { state ->
                    if (state.focus.remainingSeconds != leftSeconds) {
                        state.copy(focus = state.focus.copy(remainingSeconds = leftSeconds))
                    } else {
                        state
                    }
                }
                delay(150L)
            }
        }
    }

    private fun pauseFocusTimer() {
        focusTimerJob?.cancel()
        _uiState.update {
            it.copy(focus = it.focus.copy(status = TimerStatus.PAUSED))
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        val state = _uiState.value
        val seconds = durationForMode(state.focus.mode, state.preferences) * 60
        _uiState.update {
            it.copy(
                focus = it.focus.copy(
                    status = TimerStatus.IDLE,
                    totalSeconds = seconds,
                    remainingSeconds = seconds,
                ),
            )
        }
    }

    fun skipFocusPhase() {
        focusTimerJob?.cancel()
        val nextMode = when (_uiState.value.focus.mode) {
            FocusMode.WORK -> {
                val workCount = _uiState.value.completedWorkSessionsToday
                if (workCount > 0 && workCount % 4 == 0) FocusMode.LONG_BREAK else FocusMode.SHORT_BREAK
            }
            FocusMode.SHORT_BREAK, FocusMode.LONG_BREAK -> FocusMode.WORK
        }
        selectFocusMode(nextMode)
    }

    private fun onFocusTimerFinished() {
        val currentState = _uiState.value
        val prefs = currentState.preferences
        val finishedMode = currentState.focus.mode
        val completedMinutes = (currentState.focus.totalSeconds / 60).coerceAtLeast(1)

        if (prefs.hapticsEnabled) {
            feedbackHelper.completionPulse()
        }
        if (prefs.soundEnabled) {
            feedbackHelper.playCompletionTone()
        }

        val newRound = FocusRound(
            id = ++roundCounter,
            mode = finishedMode,
            durationMinutes = completedMinutes,
            intention = currentState.focus.intention.trim(),
            completedAtMillis = System.currentTimeMillis(),
        )

        _uiState.update {
            it.copy(
                focus = it.focus.copy(
                    status = TimerStatus.FINISHED,
                    remainingSeconds = 0,
                    completedRounds = listOf(newRound) + it.focus.completedRounds,
                ),
            )
        }

        if (finishedMode == FocusMode.WORK && prefs.autoStartBreak) {
            val completedWorkCount = _uiState.value.completedWorkSessionsToday
            val breakMode = if (completedWorkCount % 4 == 0) {
                FocusMode.LONG_BREAK
            } else {
                FocusMode.SHORT_BREAK
            }
            val breakSeconds = durationForMode(breakMode, prefs) * 60
            _uiState.update {
                it.copy(
                    focus = it.focus.copy(
                        mode = breakMode,
                        status = TimerStatus.IDLE,
                        totalSeconds = breakSeconds,
                        remainingSeconds = breakSeconds,
                    ),
                )
            }
            startFocusTimer()
        }
    }

    // --- Breathing Guide Actions ---

    fun selectBreathingPattern(pattern: BreathingPattern) {
        breathingJob?.cancel()
        val firstStep = pattern.steps.first()
        _uiState.update {
            it.copy(
                breathing = it.breathing.copy(
                    pattern = pattern,
                    isRunning = false,
                    phase = BreathingPhase.READY,
                    phaseSecondsLeft = firstStep.durationSeconds,
                    phaseDurationSeconds = firstStep.durationSeconds,
                    phaseProgress = 0f,
                    currentCycle = 1,
                ),
            )
        }
    }

    fun selectTargetCycles(cycles: Int) {
        if (_uiState.value.breathing.isRunning) return
        _uiState.update {
            it.copy(breathing = it.breathing.copy(targetCycles = cycles.coerceIn(1, 20)))
        }
    }

    fun toggleBreathing() {
        if (_uiState.value.breathing.isRunning) {
            stopBreathing()
        } else {
            startBreathing()
        }
    }

    private fun startBreathing() {
        val pattern = _uiState.value.breathing.pattern
        val targetCycles = _uiState.value.breathing.targetCycles
        val steps = pattern.steps

        breathingJob?.cancel()
        breathingJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    breathing = it.breathing.copy(
                        isRunning = true,
                        currentCycle = 1,
                        phase = steps.first().phase,
                        phaseSecondsLeft = steps.first().durationSeconds,
                        phaseDurationSeconds = steps.first().durationSeconds,
                        phaseProgress = 0f,
                    ),
                )
            }

            for (cycle in 1..targetCycles) {
                for (step in steps) {
                    if (_uiState.value.preferences.hapticsEnabled) {
                        feedbackHelper.gentlePulse(24L)
                    }
                    val stepDurationMs = step.durationSeconds * 1000L
                    val phaseStartMs = SystemClock.elapsedRealtime()
                    while (true) {
                        val elapsedMs = SystemClock.elapsedRealtime() - phaseStartMs
                        if (elapsedMs >= stepDurationMs) break
                        val progress = (elapsedMs.toFloat() / stepDurationMs.toFloat()).coerceIn(0f, 1f)
                        val secondsLeft = ceil((stepDurationMs - elapsedMs) / 1000.0).toInt().coerceAtLeast(1)
                        _uiState.update {
                            it.copy(
                                breathing = it.breathing.copy(
                                    isRunning = true,
                                    currentCycle = cycle,
                                    phase = step.phase,
                                    phaseSecondsLeft = secondsLeft,
                                    phaseDurationSeconds = step.durationSeconds,
                                    phaseProgress = progress,
                                ),
                            )
                        }
                        delay(32L)
                    }
                }
                _uiState.update {
                    it.copy(
                        breathing = it.breathing.copy(
                            completedCyclesToday = it.breathing.completedCyclesToday + 1,
                        ),
                    )
                }
            }

            if (_uiState.value.preferences.hapticsEnabled) {
                feedbackHelper.completionPulse()
            }
            if (_uiState.value.preferences.soundEnabled) {
                feedbackHelper.playCompletionTone()
            }
            _uiState.update {
                it.copy(
                    breathing = it.breathing.copy(
                        isRunning = false,
                        phase = BreathingPhase.DONE,
                        phaseSecondsLeft = 0,
                        phaseProgress = 1f,
                    ),
                )
            }
        }
    }

    fun stopBreathing() {
        breathingJob?.cancel()
        val firstStep = _uiState.value.breathing.pattern.steps.first()
        _uiState.update {
            it.copy(
                breathing = it.breathing.copy(
                    isRunning = false,
                    phase = BreathingPhase.READY,
                    phaseSecondsLeft = firstStep.durationSeconds,
                    phaseDurationSeconds = firstStep.durationSeconds,
                    phaseProgress = 0f,
                    currentCycle = 1,
                ),
            )
        }
    }

    // --- Settings Actions ---

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setWorkMinutes(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setWorkMinutes(minutes) }
    }

    fun setShortBreakMinutes(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setShortBreakMinutes(minutes) }
    }

    fun setLongBreakMinutes(minutes: Int) {
        viewModelScope.launch { preferencesRepository.setLongBreakMinutes(minutes) }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { preferencesRepository.setDailyGoal(goal) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setAutoStartBreak(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoStartBreak(enabled) }
    }

    fun resetTodayStats() {
        _uiState.update {
            it.copy(
                focus = it.focus.copy(completedRounds = emptyList()),
                breathing = it.breathing.copy(completedCyclesToday = 0),
                resetMessageVisible = true,
            )
        }
        resetBannerJob?.cancel()
        resetBannerJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update { it.copy(resetMessageVisible = false) }
        }
    }

    private fun durationForMode(mode: FocusMode, prefs: PausaPreferences): Int =
        when (mode) {
            FocusMode.WORK -> prefs.workMinutes
            FocusMode.SHORT_BREAK -> prefs.shortBreakMinutes
            FocusMode.LONG_BREAK -> prefs.longBreakMinutes
        }

    override fun onCleared() {
        super.onCleared()
        focusTimerJob?.cancel()
        breathingJob?.cancel()
        resetBannerJob?.cancel()
    }
}
