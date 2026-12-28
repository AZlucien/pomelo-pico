package studio.pomelo.timer

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import studio.pomelo.timer.ui.timer.TimerScreen

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                TimerScreen { compact ->
                    val width = if (compact) 320.dp else 528.dp
                    val height = if (compact) 180.dp else 596.dp
                    // OS 6.3 clamps planar windows to at least 320 × 180 dp on the emulator.
                    Modifier.windowConstraints(
                        minWidth = width, maxWidth = width, minHeight = height, maxHeight = height
                    )
                }
            }
        }
    }
