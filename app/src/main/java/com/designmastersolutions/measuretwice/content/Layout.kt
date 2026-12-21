package com.designmastersolutions.measuretwice.content

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// Port of MeasureTwiceLayout.ts from the SPECS Lens: pure geometry, no scene access.
// Slab-top local, in cm: x right, z toward the user (front edge at +SLAB_D/2).

enum class SinkShape { OVAL, RECT }

data class Sink(val name: String, val shape: SinkShape, val w: Double, val h: Double, val radius: Double, val inches: String,
    /** Wall-to-cutout faucet clearance the sink template asks for, in cm; null when the spec sheet gives none. */
    val faucetClearance: Double? = null)

// Oval = Kohler K-2210 cutout, Rectangle = Kraus KCU-241 and Large rectangle = Kraus KCU-251 template cut lines (see RealSinkTest).
val SINKS = listOf(
    Sink("Oval", SinkShape.OVAL, 43.0, 36.0, 0.0, "17 x 14 in"),
    Sink("Rectangle", SinkShape.RECT, 45.5, 29.5, 0.9, "17.9 x 11.6 in", KRAUS_FAUCET_CLEARANCE),
    Sink("Large rectangle", SinkShape.RECT, 50.6, 34.2, 0.9, "19.9 x 13.5 in", KRAUS_FAUCET_CLEARANCE),
)

const val KRAUS_FAUCET_CLEARANCE = 4.5 * 2.54 // "4.5 in" on the KCU-241/KCU-251 templates

private fun cm(v: Double) = if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
fun sizeLabel(s: Sink) = "${cm(s.w)} x ${cm(s.h)} cm"

const val SLAB_W = 122.0
const val SLAB_D = 56.0
const val FAUCET_DIAMETER = 3.5
const val FAUCET_GAP = 5.0
const val SHOP_MIN_DEFAULT = 7.5 // sample shop rule for front/back rails

data class Rails(val front: Double, val back: Double, val left: Double, val right: Double)
data class Point2(val x: Double, val z: Double)

fun faucetOffset(s: Sink) = s.h / 2 + FAUCET_GAP + FAUCET_DIAMETER / 2

fun railsFor(s: Sink, x: Double, z: Double) = Rails(
    front = SLAB_D / 2 - (z + s.h / 2),
    back = z - s.h / 2 + SLAB_D / 2,
    left = x - s.w / 2 + SLAB_W / 2,
    right = SLAB_W / 2 - (x + s.w / 2),
)

/** Keeps the cutout and the faucet hole on the slab. */
fun clampPosition(s: Sink, x: Double, z: Double): Point2 {
    val maxX = SLAB_W / 2 - s.w / 2
    val minZ = -SLAB_D / 2 + faucetOffset(s) + FAUCET_DIAMETER / 2
    val maxZ = SLAB_D / 2 - s.h / 2
    return Point2(min(maxX, max(-maxX, x)), min(maxZ, max(minZ, z)))
}

fun startPosition(s: Sink) = clampPosition(s, 0.0, 0.0)

/** The five pencil marks in order: four corners (oval: front, right, back, left) then the faucet hole. */
fun markPoints(s: Sink): List<Point2> {
    val hw = s.w / 2
    val hh = s.h / 2
    val corners = if (s.shape == SinkShape.OVAL) {
        listOf(Point2(0.0, hh), Point2(hw, 0.0), Point2(0.0, -hh), Point2(-hw, 0.0))
    } else {
        listOf(Point2(-hw, hh), Point2(hw, hh), Point2(hw, -hh), Point2(-hw, -hh))
    }
    return corners + Point2(0.0, -faucetOffset(s))
}

fun fmt(v: Double): String = "%.1f".format(java.util.Locale.US, (v * 10).roundToInt() / 10.0)

fun isCentered(r: Rails, tolerance: Double) = abs(r.left - r.right) <= tolerance + 1e-6

/** Front/back rails thinner than the shop minimum block the lock, as in the Lens. */
fun canLock(r: Rails, shopMin: Double) = r.front >= shopMin - 1e-6 && r.back >= shopMin - 1e-6

/** The template faucet clearance is a warning, not a lock rule: the shop decides (the walk itself is unchanged). */
fun faucetClearanceNote(s: Sink, r: Rails): String? {
    val c = s.faucetClearance ?: return null
    if (r.back >= c - 1e-6) return null
    val move = kotlin.math.ceil(c - r.back - 1e-6).toInt()
    return "Back rail ${fmt(r.back)} cm is under the ${fmt(c)} cm faucet clearance on the sink template: move $move cm toward the front"
}

fun summaryFor(r: Rails, centered: Boolean, marks: Int): String {
    val lr = if (centered) "Centered" else "Off-center ${fmt(abs(r.left - r.right) / 2)} cm"
    return "Front ${fmt(r.front)} cm · Back ${fmt(r.back)} cm · $lr · $marks marks"
}

enum class Phase { POSITIONING, TRACING, DONE }

/** Lock / Marked / Unlock state machine from MeasureTwiceController.ts (no findSlab step: the slab is given). */
data class Walk(
    val phase: Phase = Phase.POSITIONING,
    val markIndex: Int = 0,
    val lockedRails: Rails? = null,
    val lockedCentered: Boolean = false,
) {
    fun lock(r: Rails, centered: Boolean, shopMin: Double) =
        if (phase == Phase.POSITIONING && canLock(r, shopMin)) Walk(Phase.TRACING, 0, r, centered) else this

    fun unlock() = if (phase == Phase.TRACING) Walk() else this

    fun marked(markCount: Int = 5): Walk {
        if (phase != Phase.TRACING) return this
        val next = markIndex + 1
        return copy(phase = if (next >= markCount) Phase.DONE else Phase.TRACING, markIndex = next)
    }

    /** A pinch on the stone counts only on the current mark, so a hand passing over another one never skips a step. */
    fun markedAt(i: Int) = if (i == markIndex) marked() else this

    fun summary() = lockedRails?.let { summaryFor(it, lockedCentered, markIndex) } ?: ""
}

// Order matches markPoints(): rect corners front-left, front-right, back-right, back-left; oval front, right, back, left.
private val MARK_NAMES = listOf(
    listOf("front-left corner", "front-right corner", "back-right corner", "back-left corner", "faucet hole"),
    listOf("front of the oval", "right of the oval", "back of the oval", "left of the oval", "faucet hole"),
)

fun currentMarkLabel(w: Walk, s: Sink) =
    "mark ${w.markIndex + 1} of 5: " + MARK_NAMES[if (s.shape == SinkShape.OVAL) 1 else 0][w.markIndex]

/** The note floating behind the 1:1 slab, so the walk never sends the installer back to the window. */
fun stoneNote(p: Plan) = when (p.walk.phase) {
    Phase.POSITIONING -> "Lock the layout in the window to start marking"
    Phase.TRACING -> "Pencil ${currentMarkLabel(p.walk, p.sink)}, then pinch it"
    Phase.DONE -> "Done · " + p.walk.summary()
}

// 3D view of the slab (Slab3D.kt).
const val SLAB_THICKNESS = 3.0
const val MARK_RADIUS = 1.6

/** Scene metres per real metre so the slab fills [fill] of the view width. */
fun sceneScale(viewWidthMeters: Double, fill: Double = 0.9) = viewWidthMeters * fill / (SLAB_W / 100)

enum class MarkState { PENDING, CURRENT, DONE }

/** Same colouring rule as the 2D plan: marks already made are done, the next one is current. */
fun markState(w: Walk, i: Int) = when {
    w.phase != Phase.POSITIONING && i < w.markIndex -> MarkState.DONE
    w.phase == Phase.TRACING && i == w.markIndex -> MarkState.CURRENT
    else -> MarkState.PENDING
}

/** Everything the window and the 1:1 Stage both draw. A sink change resets the layout, and is ignored mid-walk. */
data class Plan(val sinkIndex: Int = 2, val pos: Point2 = startPosition(SINKS[2]), val walk: Walk = Walk()) {
    val sink get() = SINKS[sinkIndex]
    fun selectSink(i: Int) = if (walk.phase != Phase.POSITIONING) this else Plan(i, startPosition(SINKS[i]), Walk())
}
