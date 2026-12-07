package com.designmastersolutions.measuretwice

import com.designmastersolutions.measuretwice.content.HomeStage
import com.designmastersolutions.measuretwice.content.SLAB_STAGE_ID
import com.designmastersolutions.measuretwice.content.SlabStage
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // Control window first; "On the stone 1:1" opens the Stage with the slab at real size.
        DefaultWindowContainer {
            PicoTheme {
                HomeStage()
            }
        }
        Stage(SLAB_STAGE_ID) { SlabStage() }
    }

