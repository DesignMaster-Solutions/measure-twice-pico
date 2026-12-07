package com.designmastersolutions.measuretwice

import com.designmastersolutions.measuretwice.content.HomeStage
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // 2D control window first; the 3D slab moves to a Stage when scene understanding lands.
        DefaultWindowContainer {
            PicoTheme {
                HomeStage()
            }
        }
    }

