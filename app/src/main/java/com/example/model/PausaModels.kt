package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class AppDestination(
    val route: String,
    @StringRes val labelRes: Int,
) {
    HOME("inicio", R.string.nav_home),
    FOCUS("enfoque", R.string.nav_focus),
    BREATHE("respirar", R.string.nav_breathe),
    SETTINGS("ajustes", R.string.nav_settings),
}

enum class ThemeMode(val storageKey: String, @StringRes val labelRes: Int) {
    SYSTEM("system", R.string.theme_system),
    LIGHT("light", R.string.theme_light),
    DARK("dark", R.string.theme_dark);

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

enum class FocusMode(@StringRes val labelRes: Int) {
    WORK(R.string.focus_mode_work),
    SHORT_BREAK(R.string.focus_mode_short_break),
    LONG_BREAK(R.string.focus_mode_long_break),
}

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED,
}

enum class BreathingPhase(
    @StringRes val labelRes: Int,
    @StringRes val tipRes: Int,
) {
    READY(R.string.breathe_phase_ready, R.string.breathe_tip_ready),
    INHALE(R.string.breathe_phase_inhale, R.string.breathe_tip_inhale),
    HOLD(R.string.breathe_phase_hold, R.string.breathe_tip_hold),
    EXHALE(R.string.breathe_phase_exhale, R.string.breathe_tip_exhale),
    REST(R.string.breathe_phase_rest, R.string.breathe_tip_rest),
    DONE(R.string.breathe_phase_done, R.string.breathe_tip_done),
}

data class BreathingStep(
    val phase: BreathingPhase,
    val durationSeconds: Int,
)

enum class BreathingPattern(
    @StringRes val nameRes: Int,
    @StringRes val ratioRes: Int,
    @StringRes val descriptionRes: Int,
    val steps: List<BreathingStep>,
) {
    BOX(
        nameRes = R.string.pattern_box_name,
        ratioRes = R.string.pattern_box_ratio,
        descriptionRes = R.string.pattern_box_desc,
        steps = listOf(
            BreathingStep(BreathingPhase.INHALE, 4),
            BreathingStep(BreathingPhase.HOLD, 4),
            BreathingStep(BreathingPhase.EXHALE, 4),
            BreathingStep(BreathingPhase.REST, 4),
        ),
    ),
    RELAXING_478(
        nameRes = R.string.pattern_478_name,
        ratioRes = R.string.pattern_478_ratio,
        descriptionRes = R.string.pattern_478_desc,
        steps = listOf(
            BreathingStep(BreathingPhase.INHALE, 4),
            BreathingStep(BreathingPhase.HOLD, 7),
            BreathingStep(BreathingPhase.EXHALE, 8),
        ),
    ),
    COHERENT(
        nameRes = R.string.pattern_coherent_name,
        ratioRes = R.string.pattern_coherent_ratio,
        descriptionRes = R.string.pattern_coherent_desc,
        steps = listOf(
            BreathingStep(BreathingPhase.INHALE, 5),
            BreathingStep(BreathingPhase.EXHALE, 5),
        ),
    ),
    CLARITY(
        nameRes = R.string.pattern_energy_name,
        ratioRes = R.string.pattern_energy_ratio,
        descriptionRes = R.string.pattern_energy_desc,
        steps = listOf(
            BreathingStep(BreathingPhase.INHALE, 4),
            BreathingStep(BreathingPhase.HOLD, 2),
            BreathingStep(BreathingPhase.EXHALE, 4),
        ),
    ),
}

data class PausaPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val workMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val dailyGoalSessions: Int = 4,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val autoStartBreak: Boolean = false,
)

data class FocusRound(
    val id: Long,
    val mode: FocusMode,
    val durationMinutes: Int,
    val intention: String,
    val completedAtMillis: Long,
)

data class DailyQuote(
    val text: String,
    val author: String,
)

object PausaQuotes {
    val items: List<DailyQuote> = listOf(
        DailyQuote(
            text = "La quietud es el lugar donde la mente vuelve a escucharse con claridad.",
            author = "Pausa",
        ),
        DailyQuote(
            text = "No tienes que correr todo el día; basta con dar el siguiente paso con calma.",
            author = "Sabiduría cotidiana",
        ),
        DailyQuote(
            text = "Cada respiración profunda es una pequeña puerta abierta hacia el presente.",
            author = "Práctica consciente",
        ),
        DailyQuote(
            text = "Hacer menos, pero hacerlo con plena atención, transforma por completo tu jornada.",
            author = "Filosofía lenta",
        ),
        DailyQuote(
            text = "Descansar no es detener el progreso; es permitir que las ideas respiren.",
            author = "Ritmo sereno",
        ),
        DailyQuote(
            text = "Cuando simplificas el momento actual, la claridad aparece casi sin esfuerzo.",
            author = "Atención plena",
        ),
    )
}

data class FocusUiState(
    val mode: FocusMode = FocusMode.WORK,
    val status: TimerStatus = TimerStatus.IDLE,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val intention: String = "",
    val completedRounds: List<FocusRound> = emptyList(),
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else {
            ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        }
}

data class BreathingUiState(
    val pattern: BreathingPattern = BreathingPattern.RELAXING_478,
    val isRunning: Boolean = false,
    val phase: BreathingPhase = BreathingPhase.READY,
    val phaseSecondsLeft: Int = BreathingPattern.RELAXING_478.steps.first().durationSeconds,
    val phaseDurationSeconds: Int = BreathingPattern.RELAXING_478.steps.first().durationSeconds,
    val phaseProgress: Float = 0f,
    val currentCycle: Int = 1,
    val targetCycles: Int = 5,
    val completedCyclesToday: Int = 0,
)

data class PausaUiState(
    val currentDestination: AppDestination = AppDestination.HOME,
    val preferences: PausaPreferences = PausaPreferences(),
    val focus: FocusUiState = FocusUiState(),
    val breathing: BreathingUiState = BreathingUiState(),
    val quoteIndex: Int = 0,
    val resetMessageVisible: Boolean = false,
) {
    val currentQuote: DailyQuote
        get() = PausaQuotes.items[quoteIndex % PausaQuotes.items.size]

    val completedWorkSessionsToday: Int
        get() = focus.completedRounds.count { it.mode == FocusMode.WORK }

    val focusedMinutesToday: Int
        get() = focus.completedRounds
            .filter { it.mode == FocusMode.WORK }
            .sumOf { it.durationMinutes }
}
