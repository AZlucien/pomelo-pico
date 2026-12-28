package studio.pomelo.timer.ui.timer

import studio.pomelo.timer.domain.model.Mode
import studio.pomelo.timer.domain.model.Timer

sealed interface TimerEvent {
    data class SetCompact(val value: Boolean) : TimerEvent
    data class Select(val mode: Mode) : TimerEvent
    data object Toggle : TimerEvent
    data object Reset : TimerEvent
    data object Tick : TimerEvent
}

data class TimerUiState(val clock: Timer = Timer(), val compact: Boolean = false) {
    fun handle(event: TimerEvent, now: Long): TimerUiState {
        val current = clock.tick(now)
        return when (event) {
            is TimerEvent.SetCompact -> copy(clock = current, compact = event.value)
            is TimerEvent.Select -> copy(clock = current.reset(event.mode))
            TimerEvent.Toggle -> copy(clock = clock.toggle(now))
            TimerEvent.Reset -> copy(clock = current.reset())
            TimerEvent.Tick -> copy(clock = current)
        }
    }
}
