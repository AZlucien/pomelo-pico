package studio.pomelo.timer.ui.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import studio.pomelo.timer.ui.timer.components.TimerPanel

@Composable
fun TimerScreen(windowBounds: (Boolean) -> Modifier) {
    val model = viewModel<TimerViewModel>()
    val state by model.uiState.collectAsStateWithLifecycle()
    TimerPanel(windowBounds(state.compact), state.clock, state.compact, model::send)
}
