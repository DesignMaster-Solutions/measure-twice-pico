package com.designmastersolutions.measuretwice.content

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.LookAtComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.spatial.ui.platform.containers.openStage
import com.pico.spatial.sense.base.AnchorUpdate
import com.pico.spatial.sense.plane.PlaneTrackingManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

const val SLAB_STAGE_ID = "SlabStage"
private const val NOTE_ID = "note"

/** One Plan for the control window and the 1:1 Stage (same process), so a nudge or a Marked shows in both. */
object SharedPlan {
    var plan by mutableStateOf(Plan())
    var stageOpen by mutableStateOf(false)
    /** The real top found by plane tracking (Stage space); null = fixed 86 cm spot. */
    var top by mutableStateOf<TopCandidate?>(null)
}

fun toggleStage(context: Context) = CoroutineScope(Dispatchers.Default).launch {
    if (SharedPlan.stageOpen) { closeStage(); SharedPlan.stageOpen = false; return@launch }
    // Mixed: passthrough stays on, the slab sits in the real bathroom (and no skybox/IBL to configure).
    SharedPlan.stageOpen = context.openStage(SLAB_STAGE_ID, StageStyle.Mixed) is OpenStageResult.Allowed
}

// Stage space: origin on the floor under the headset, +Z toward the user.
// Fallback until plane tracking reports a counter-height surface: standard 86 cm vanity height, 0.9 m ahead.
private val SLAB_SPOT = Vector3(0f, VANITY_HEIGHT, -0.9f)

private fun spotFor(top: TopCandidate?) = top?.let { Vector3(it.x, it.y, it.z) } ?: SLAB_SPOT

/** Plane anchors -> SharedPlan.top while the Stage is open (needs Full Space and SPATIAL_DATA). */
private fun trackTop(): () -> Unit {
    val planes = mutableMapOf<java.util.UUID, TopCandidate>()
    val sub = PlaneTrackingManager.subscribeAnchorUpdate { u ->
        val a = u.anchor
        if (u.event == AnchorUpdate.Event.REMOVED) planes.remove(a.anchorUUID)
        else {
            // shortcut: assumes boundingBoxSize.x runs along the anchor local X (true in the emulator room); recheck on a headset.
            val ax = a.transform.quaternion.rotateVector(Vector3(1f, 0f, 0f))
            planes[a.anchorUUID] = TopCandidate(a.semantics.name, isTopFace(a.semantics.name, a.planeOrientation.name),
                a.transform.position.x, a.transform.position.y, a.transform.position.z, a.boundingBoxSize.x, a.boundingBoxSize.y,
                yawDeg = slabYawDeg(ax.x, ax.z, a.boundingBoxSize.x, a.boundingBoxSize.y))
        }
        SharedPlan.top = pickTop(planes.values)
        android.util.Log.i("MTPlane", "${u.event} ${a.semantics} ${a.planeOrientation} at ${a.transform.position} size ${a.boundingBoxSize} -> top=${SharedPlan.top?.semantic} yaw=${SharedPlan.top?.yawDeg}")
    }
    PlaneTrackingManager.start()
    android.util.Log.i("MTPlane", "tracking state=${PlaneTrackingManager.state}")
    return { sub.cancel(); PlaneTrackingManager.stop(); SharedPlan.top = null }
}

/** The slab at real size (1 cm = 1 cm), flat like the vanity top, with the same cutout and marks as the window. */
@Composable
fun SlabStage() {
    val scene = remember { SlabScene(tiltDeg = 0f).apply { makeMarksPinchable() } }
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val stopTracking = runCatching { trackTop() }.getOrNull()
        onDispose { stopTracking?.invoke(); scene.root.destroy(); SharedPlan.stageOpen = false }
    }
    val p = SharedPlan.plan
    val spot = spotFor(SharedPlan.top)
    // Stage origin seen from the SpatialView (pure translation), read once while root is at identity.
    var origin by remember { mutableStateOf<Vector3?>(null) }
    SpatialView(
        // Gaze + pinch, hand or controller ray on the amber mark = "Marked", without going back to the window.
        modifier = Modifier.pointerInput(Unit) {
            detectSpatialTapGesture(context, TargetEntity.any()) { tap ->
                val i = scene.marks.indexOf(tap.targetEntity)
                val plan = SharedPlan.plan
                SharedPlan.plan = plan.copy(walk = plan.walk.markedAt(i))
                android.util.Log.i("MTPinch", "pinched mark ${i + 1}: now ${stoneNote(SharedPlan.plan)}")
            }
        },
        attachments = {
            AttachmentPanel(NOTE_ID) {
                Text(stoneNote(SharedPlan.plan), color = Color.White, fontSize = 28.sp,
                    modifier = Modifier.background(Color(0xE614161A), RoundedCornerShape(16.dp)).padding(horizontal = 24.dp, vertical = 14.dp))
            }
        },
        update = { _, _ ->
        scene.update(1.0, p.sink, p.pos, p.walk)
        val s = spotFor(SharedPlan.top)
        origin?.let { o ->
            val t = scene.root.components[TransformComponent::class.java]
            t?.setPosition(Vector3(o.x + s.x, o.y + s.y, o.z + s.z))
            t?.setEulerAngles(EulerAngles(0f, SharedPlan.top?.yawDeg ?: 0f, 0f))
        }
    }) { content, attachments ->
        scene.update(1.0, p.sink, p.pos, p.walk)
        content.addEntity(scene.root)
        attachments.entity(NOTE_ID)?.let { note ->
            // Standing 18 cm above the back edge.
            note.components[TransformComponent::class.java]?.apply {
                setPosition(Vector3(0f, 0.18f, -(SLAB_D / 200).toFloat()))
                setScaleVector(Vector3(3f)) // panel dp are sized for a window at arm's length; 3x reads from standing height
            }
            // The installer walks around the top: the note turns to them, staying upright.
            note.components.set(LookAtComponent().apply { setViewerAsTarget(); alignLocalUpToWorldUp = true })
            scene.root.addChild(note)
        }
        // The SpatialView origin is its own bounding-box centre, not the Stage origin: convert the Stage spot (root is at identity here).
        val o = scene.root.convertPositionFrom(Vector3(0f, 0f, 0f), null)
        origin = o
        scene.root.components[TransformComponent::class.java]?.setPosition(Vector3(o.x + spot.x, o.y + spot.y, o.z + spot.z))
    }
}
