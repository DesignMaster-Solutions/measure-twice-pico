package com.designmastersolutions.measuretwice.content

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.spatial.ui.platform.containers.openStage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

const val SLAB_STAGE_ID = "SlabStage"

/** One Plan for the control window and the 1:1 Stage (same process), so a nudge or a Marked shows in both. */
object SharedPlan {
    var plan by mutableStateOf(Plan())
    var stageOpen by mutableStateOf(false)
}

fun toggleStage(context: Context) = CoroutineScope(Dispatchers.Default).launch {
    if (SharedPlan.stageOpen) { closeStage(); SharedPlan.stageOpen = false; return@launch }
    // Mixed: passthrough stays on, the slab sits in the real bathroom (and no skybox/IBL to configure).
    SharedPlan.stageOpen = context.openStage(SLAB_STAGE_ID, StageStyle.Mixed) is OpenStageResult.Allowed
}

// Stage space: origin on the floor under the headset, +Z toward the user.
// shortcut: fixed spot at a standard 86 cm vanity height, 0.9 m ahead, until plane tracking finds the real top.
private val SLAB_SPOT = Vector3(0f, 0.86f, -0.9f)

/** The slab at real size (1 cm = 1 cm), flat like the vanity top, with the same cutout and marks as the window. */
@Composable
fun SlabStage() {
    val scene = remember { SlabScene(tiltDeg = 0f) }
    DisposableEffect(Unit) { onDispose { scene.root.destroy(); SharedPlan.stageOpen = false } }
    val p = SharedPlan.plan
    SpatialView(update = { _, _ -> scene.update(1.0, p.sink, p.pos, p.walk) }) { content, _ ->
        scene.update(1.0, p.sink, p.pos, p.walk)
        content.addEntity(scene.root)
        // The SpatialView origin is its own bounding-box centre, not the Stage origin: convert the Stage spot (root is at identity here).
        scene.root.components[TransformComponent::class.java]?.setPosition(scene.root.convertPositionFrom(SLAB_SPOT, null))
    }
}
