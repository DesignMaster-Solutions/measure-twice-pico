package com.designmastersolutions.measuretwice.content

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter

private const val VIEW_W_DP = 852f
private const val TOP_LIFT = 0.002f

private fun unlit(r: Float, g: Float, b: Float) = UnlitMaterial.create().apply { setBaseColor(Color4(r, g, b, 1f)) }

private fun Entity.place(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float) {
    components[TransformComponent::class.java]?.apply {
        setPosition(Vector3(x, y, z))
        setScaleVector(Vector3(sx, sy, sz))
    }
}

internal class SlabScene(tiltDeg: Float = 40f) {
    val stone = unlit(0.91f, 0.89f, 0.86f)
    val blue = unlit(0.12f, 0.44f, 0.92f)
    val markMats = List(5) { unlit(0f, 0f, 0f) }
    val box = MeshResource.createBox(Vector3(1f), 0f)
    val disc = MeshResource.createCylinder(1f, 1f) // unit size; scaled per sink so argument order does not matter
    val ball = MeshResource.createSphere(1f)
    val root = Entity()
    val slab = ModelEntity(box, stone)
    val cutRect = ModelEntity(box, blue)
    val cutOval = ModelEntity(disc, blue)
    val faucet = ModelEntity(disc, blue)
    val marks = markMats.map { ModelEntity(ball, it) }

    init {
        listOf(slab, cutRect, cutOval, faucet).forEach(root::addChild)
        marks.forEach(root::addChild)
        // Tip the top toward the viewer so the cutout reads as a plan on stone, not an edge.
        root.components[TransformComponent::class.java]?.setEulerAngles(EulerAngles(tiltDeg, 0f, 0f)) // degrees (radians gave ~1 deg in the emulator)
    }

    /** Makes the five marks pinchable. The target is 3x the drawn ball: a 3 cm ball alone is hard to aim at by eye. */
    fun makeMarksPinchable() = marks.forEach {
        it.components.set(CollisionComponent(listOf(ShapeResource.createSphere(3f)), PhysicsMaterialResource()))
        it.components.set(InteractableComponent())
    }

    fun update(s: Double, sink: Sink, pos: Point2, walk: Walk) {
        val m = { cm: Double -> (cm / 100 * s).toFloat() }
        val t = m(SLAB_THICKNESS)
        val top = t / 2 + TOP_LIFT
        slab.place(0f, 0f, 0f, m(SLAB_W), t, m(SLAB_D))
        val oval = sink.shape == SinkShape.OVAL
        cutRect.components[ModelComponent::class.java]?.isVisible = !oval
        cutOval.components[ModelComponent::class.java]?.isVisible = oval
        if (oval) cutOval.place(m(pos.x), top, m(pos.z), m(sink.w / 2), TOP_LIFT, m(sink.h / 2))
        else cutRect.place(m(pos.x), top, m(pos.z), m(sink.w), TOP_LIFT, m(sink.h))
        val fr = m(FAUCET_DIAMETER / 2)
        faucet.place(m(pos.x), top, m(pos.z - faucetOffset(sink)), fr, TOP_LIFT, fr)
        val r = m(MARK_RADIUS)
        markPoints(sink).forEachIndexed { i, p ->
            val state = markState(walk, i)
            val k = if (state == MarkState.CURRENT) r * 1.8f else r
            marks[i].place(m(pos.x + p.x), top + k / 2, m(pos.z + p.z), k, k, k)
            val c = when (state) {
                MarkState.DONE -> Color4(0.08f, 0.5f, 0.24f, 1f)
                MarkState.CURRENT -> Color4(0.85f, 0.47f, 0.02f, 1f) // amber: the 2D yellow vanishes on light stone in 3D
                MarkState.PENDING -> Color4(0.1f, 0.1f, 0.1f, 1f)
            }
            markMats[i].setBaseColor(c)
        }
    }
}

/** The same layout as the plan above, as a scaled 3D slab inside the window (emulator fallback for the real slab). */
@Composable
fun Slab3D(sink: Sink, pos: Point2, walk: Walk) {
    val widthM = LocalPhysicalLengthConverter.current.dpToLength(VIEW_W_DP.dp, LengthUnit.Meters).toDouble()
    // shortcut: emulator showed the slab ~1.7x the converter width (perspective + depth offset); fill tuned to 0.35 by eye, recheck on a headset.
    val scale = sceneScale(widthM, fill = 0.35)
    val scene = remember { SlabScene() }
    DisposableEffect(Unit) { onDispose { scene.root.destroy() } }
    SpatialView(
        modifier = Modifier.fillMaxWidth().height(300.dp),
        update = { _, _ -> scene.update(scale, sink, pos, walk) },
    ) { content, _ ->
        scene.update(scale, sink, pos, walk)
        content.addEntity(scene.root)
    }
}
