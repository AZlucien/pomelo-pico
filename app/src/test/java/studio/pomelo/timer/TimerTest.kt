package studio.pomelo.timer

import org.junit.Assert.*
import org.junit.Test
import studio.pomelo.timer.domain.model.Mode
import studio.pomelo.timer.domain.model.Timer

class TimerTest {
    @Test fun pauseAndResume() {
        val start = Timer().toggle(100)
        assertEquals(1500L, start.tick(101).seconds)
        val paused = start.toggle(2550)
        assertFalse(paused.running)
        assertEquals(1497550L, paused.tick(100000).left)
        val resumed = paused.toggle(100000).tick(101000)
        assertEquals(1496550L, resumed.left)
        assertEquals(Timer(), resumed.reset())
    }

    @Test fun completeOnlyOnceEvenAfterSleep() {
        val end = Timer().toggle(500).tick(2000000).tick(3000000)
        assertEquals(1, end.completed)
        assertFalse(end.running)
        assertEquals(0L, end.seconds)
        val rest = end.toggle(3000000)
        assertEquals(Mode.SHORT, rest.mode)
        assertEquals(300L, rest.seconds)
        val after = rest.tick(3300000)
        assertEquals(1, after.completed)
        assertEquals(Mode.FOCUS, after.toggle(3300000).mode)
    }

    @Test fun longRestOnFourthRound() {
        val end = Timer(completed=3).toggle(0).tick(1500000)
        assertEquals(4, end.completed)
        assertEquals(Mode.LONG, end.toggle(1500000).mode)
        assertEquals(900L, end.toggle(1500000).seconds)
    }

    @Test fun changeModeStopsCountdown() {
        val rest = Timer().toggle(0).tick(50).reset(Mode.SHORT)
        assertFalse(rest.running)
        assertEquals(300L, rest.seconds)
        assertEquals(0, rest.completed)
    }
}
