package studio.pomelo.timer.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import studio.pomelo.timer.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
