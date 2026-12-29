package studio.pomelo.timer

import org.junit.Assert.*
import org.junit.Test
import studio.pomelo.timer.domain.model.*
import studio.pomelo.timer.ui.timer.*
import java.time.LocalDate
import java.time.ZoneOffset

class SessionTest {
    private val tick = TimerEvent.Tick
    private val play = TimerEvent.Toggle
    private fun Session.at(event: TimerEvent, time: Long) = step(event, time, time)

    @Test fun oneChimePerModeEvenWhenSmallAndLate() {
        for (mode in Mode.entries) {
            val running = Session().at(TimerEvent.Select(mode),0).session.at(play,0).session
            val small = running.at(TimerEvent.SetCompact(true),999).session
            val late = small.at(tick,mode.duration + 5000)
            assertTrue(late.chime)
            assertEquals(mode == Mode.FOCUS,late.entry?.done == true)
            if (mode == Mode.FOCUS) assertEquals(mode.duration,late.entry!!.ended)
            val again = late.session.at(tick,mode.duration + 6000)
            assertFalse(again.chime)
            assertNull(again.entry)
        }
    }
    @Test fun mutedFinishStillCountsAndNeverReplays() {
        val muted = Session().at(play,0).session.copy(sound=false,face=Face.PULSE)
        val result = muted.at(tick,1500000)
        assertFalse(result.chime)
        assertEquals(1,result.session.ui.clock.completed)
        assertTrue(result.entry!!.done)
        assertFalse(result.session.copy(sound=true).at(tick,1501000).chime)
    }
    @Test fun partialSessionExcludesPauseAndBreaks() {
        val paused = Session().at(play,0).session.at(play,60000)
        assertFalse(paused.chime)
        val resume = paused.session.at(play,190000).session.copy(face=Face.SUN)
        val stop = resume.at(TimerEvent.Select(Mode.SHORT),850000)
        assertFalse(stop.chime)
        assertFalse(stop.entry!!.done)
        assertEquals(720000L,stop.entry!!.spans.sumOf { it.until-it.from })
        assertEquals(0,stop.session.ui.clock.completed)
        val reset = stop.session.at(play,900000).session.at(TimerEvent.Reset,910000)
        assertNull(reset.entry)
        assertFalse(reset.chime)
    }
    @Test fun midnightSeparatesDurationFromCount() {
        val date = LocalDate.of(2026,1,2)
        val start = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() - 600000
        val run = Session().step(play,0,start).session
        val result = run.step(tick,1500000,start+1500000)
        val week = historyWeek(listOf(result.entry!!),date,ZoneOffset.UTC)
        assertEquals(600000L,week[5].duration)
        assertEquals(0,week[5].count)
        assertEquals(900000L,week[6].duration)
        assertEquals(1,week[6].count)
    }
    @Test fun resetAndSameModeNeverAddFalseCompletions() {
        val running = Session().at(play,0).session
        val same = running.at(TimerEvent.Select(Mode.FOCUS),1000)
        assertTrue(same.session.ui.clock.running)
        assertNull(same.entry)
        val result = same.session.at(TimerEvent.Reset,2000)
        assertFalse(result.chime)
        assertEquals(2000L,result.entry!!.spans.single().until)
        assertNull(result.session.at(TimerEvent.Reset,3000).entry)
    }
}
