package studio.pomelo.timer.ui.timer

import android.content.Context
import android.media.MediaPlayer
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import studio.pomelo.timer.R
import studio.pomelo.timer.data.LocalJournal
import studio.pomelo.timer.domain.model.Face

class TimerViewModel(private val app: Context) : ViewModel() {
    private val journal = LocalJournal(app)
    private val state = MutableStateFlow(journal.read())
    val uiState = state.asStateFlow()
    private val rows = MutableStateFlow(journal.entries())
    val records = rows.asStateFlow()
    private var ticker: Job? = null
    private var player: MediaPlayer? = null

    init {
        val saved = state.value.ui.clock.deadline
        // Catch up a previously finished timer without playing stale reminders on launch.
        applyEvent(TimerEvent.Tick, notify = saved != null && SystemClock.elapsedRealtime() - saved < 5000)
        schedule()
    }
    fun send(event: TimerEvent) {
        val previous = state.value.ui.clock.deadline
        applyEvent(event)
        if (state.value.ui.clock.deadline != previous) schedule()
    }
    private fun applyEvent(event: TimerEvent, notify: Boolean = true) {
        val change = state.value.step(event, SystemClock.elapsedRealtime(), System.currentTimeMillis())
        val next = change.session
        if (event != TimerEvent.Tick || next.ui.clock.deadline != state.value.ui.clock.deadline)
            journal.save(next, change.entry)
        change.entry?.let { rows.value = rows.value + it }
        state.value = next
        if (notify && change.chime) play()
    }
    private fun schedule() {
        ticker?.cancel()
        if (state.value.ui.clock.running) ticker = viewModelScope.launch {
            while (state.value.ui.clock.running) {
                delay((state.value.ui.clock.left - 1) % 1000 + 1)
                applyEvent(TimerEvent.Tick)
            }
        }
    }
    fun choose(face: Face) = update(state.value.copy(face = face))
    fun toggleSound() {
        update(state.value.copy(sound = !state.value.sound))
        if (!state.value.sound) clearPlayer()
    }
    private fun update(next: Session) {
        journal.save(next)
        state.value = next
    }
    fun play() {
        clearPlayer()
        runCatching {
            player = MediaPlayer.create(app, R.raw.chime)
            player?.setOnCompletionListener { if (player === it) clearPlayer() }
            player?.setOnErrorListener { p, _, _ -> if (player === p) clearPlayer(); true }
            player?.start()
        }.onFailure { clearPlayer() }
    }
    private fun clearPlayer() { player?.release(); player = null }
    override fun onCleared() { clearPlayer() }
}
