package com.designmastersolutions.measuretwice.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.designmastersolutions.measuretwice.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
