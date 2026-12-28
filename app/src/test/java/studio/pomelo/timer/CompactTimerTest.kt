package studio.pomelo.timer

import org.junit.Assert.*
import org.junit.Test
import studio.pomelo.timer.domain.model.*
import studio.pomelo.timer.ui.timer.*

class CompactTimerTest {
    @Test fun compactRoundTripKeepsDeadline() {
        val start = TimerUiState().handle(TimerEvent.Toggle, 1000)
        val small = start.handle(TimerEvent.SetCompact(true), 9000)
        assertTrue(small.compact)
        assertEquals(1492L, small.clock.seconds)
        val back = small.handle(TimerEvent.SetCompact(false), 31200)
        assertFalse(back.compact)
        assertEquals(start.clock.deadline, back.clock.deadline)
        assertEquals(1470L, back.clock.seconds)
    }

    @Test fun pausedBreakStaysPaused() {
        val paused = TimerUiState().handle(TimerEvent.Select(Mode.SHORT), 0)
            .handle(TimerEvent.Toggle, 0).handle(TimerEvent.Toggle, 12345)
        assertEquals(paused, paused.handle(TimerEvent.SetCompact(true), 20000)
            .handle(TimerEvent.SetCompact(false), 400000))
    }

    @Test fun completionWhileSmallCountsOnce() {
        val small = TimerUiState(Timer(completed = 3)).handle(TimerEvent.Toggle, 0)
            .handle(TimerEvent.SetCompact(true), 1)
            .handle(TimerEvent.Tick, 1500000)
        assertTrue(small.compact)
        assertEquals(4, small.clock.completed)
        val back = small.handle(TimerEvent.SetCompact(false), 1520000)
        assertEquals(4, back.clock.completed)
        assertEquals(Mode.LONG, back.handle(TimerEvent.Toggle, 1530000).clock.mode)
    }
}
