package studio.pomelo.timer.ui.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import studio.pomelo.timer.ui.timer.components.TimerPanel

@Composable
fun TimerScreen(windowBounds: (Boolean) -> Modifier) {
    val app = LocalContext.current.applicationContext
    val model = viewModel { TimerViewModel(app) }
    val session by model.uiState.collectAsStateWithLifecycle()
    val records by model.records.collectAsStateWithLifecycle()
    TimerPanel(windowBounds(session.ui.compact), session, records,
        model::send, model::choose, model::toggleSound, model::play)
}
