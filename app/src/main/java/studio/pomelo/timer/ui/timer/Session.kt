package studio.pomelo.timer.ui.timer

import studio.pomelo.timer.domain.model.*

// A wall-clock anchor is only used to assign completed intervals to local dates.
// Duration always comes from the countdown's monotonic deadline.
data class Session(
    val ui: TimerUiState = TimerUiState(),
    val face: Face = Face.HONEY,
    val sound: Boolean = true,
    val spans: List<Span> = emptyList(),
    val started: Long? = null,
    val initialLeft: Long = 0
) {
    fun step(event: TimerEvent, now: Long, wall: Long): Change {
        val before = ui.clock
        val expired = before.running && before.tick(now).left == 0L
        val switching = event is TimerEvent.Select && event.mode != before.mode
        val reset = switching || event == TimerEvent.Reset
        val next = when {
            event is TimerEvent.Select && !switching -> ui.handle(TimerEvent.Tick, now)
            else -> ui.handle(event, now)
        }
        val active = next.clock
        val stop = before.running && (!active.running || expired)
        val begin = active.running && !before.running
        val finish = expired || reset
        val elapsed = initialLeft - before.tick(now).left
        val end = if (expired) wall - (now - requireNotNull(before.deadline)) else wall
        val pieces = if (stop && before.mode == Mode.FOCUS && started != null && elapsed > 0)
            spans + Span(started, started + elapsed) else spans
        val record = if (finish && before.mode == Mode.FOCUS && pieces.isNotEmpty())
            Entry(pieces, end, expired) else null
        val result = copy(ui = next,
            started = when { begin -> wall; stop || finish -> null; else -> started },
            initialLeft = when { begin -> active.left; stop || finish -> 0; else -> initialLeft },
            spans = if (finish) emptyList() else pieces)
        return Change(result, record, expired && sound)
    }
}
data class Change(val session: Session, val entry: Entry?, val chime: Boolean)
