package studio.pomelo.timer.ui.timer

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerViewModel : ViewModel() {
    private val state = MutableStateFlow(TimerUiState())
    val uiState = state.asStateFlow()
    private var ticker: Job? = null

    // One deadline per session, independent of the window and its composition.
    fun send(event: TimerEvent) {
        val previous = state.value.clock.deadline
        val next = state.value.handle(event, SystemClock.elapsedRealtime())
        state.value = next
        if (previous == next.clock.deadline) return
        ticker?.cancel()
        if (next.clock.running) ticker = viewModelScope.launch {
            while (state.value.clock.running) {
                delay((state.value.clock.left - 1) % 1000 + 1)
                state.value = state.value.handle(TimerEvent.Tick, SystemClock.elapsedRealtime())
            }
        }
    }
}
