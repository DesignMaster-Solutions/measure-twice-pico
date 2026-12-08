package com.designmastersolutions.measuretwice.content

import kotlin.math.abs
import kotlin.math.atan2

/** A detected plane reduced to what choosing the vanity top needs (Stage space, meters). */
data class TopCandidate(val semantic: String, val upward: Boolean, val x: Float, val y: Float, val z: Float, val w: Float, val d: Float, val aboveFloor: Float = y, val yawDeg: Float = 0f)

/**
 * Upward horizontal face, or a table reported horizontal either way: PICO Emulator 6.3.0 sends its table top as
 * HORIZONTAL_DOWNWARD (and its ceiling as VERTICAL), and a table has no underside worth a slab.
 */
fun isTopFace(semantic: String, orientation: String) =
    orientation == "HORIZONTAL_UPWARD" || (semantic == "TABLE" && orientation == "HORIZONTAL_DOWNWARD")

const val VANITY_HEIGHT = 0.86f
private val WORK_TOPS = setOf("TABLE", "CABINET")

/**
 * The surface the slab sits on: an upward horizontal plane at counter height (50-120 cm), a table/cabinet before
 * any other label, at least 40 x 30 cm (a side table is not a vanity), then the one closest to the 86 cm vanity height, then the larger one. Null = keep the fixed spot.
 * Height counts from the largest detected FLOOR plane: the PICO Emulator living room reports its floor at y = 0.40 m.
 */
fun pickTop(planes: Collection<TopCandidate>): TopCandidate? {
    val floor = planes.filter { it.semantic == "FLOOR" }.maxByOrNull { it.w * it.d }?.y ?: 0f
    return planes.map { it.copy(aboveFloor = it.y - floor) }
        .filter { it.upward && it.aboveFloor in 0.5f..1.2f && maxOf(it.w, it.d) >= 0.4f && minOf(it.w, it.d) >= 0.3f }
        .minWithOrNull(compareBy<TopCandidate>({ it.semantic !in WORK_TOPS }, { abs(it.aboveFloor - VANITY_HEIGHT) }, { -it.w * it.d }))
}

/**
 * Yaw (degrees about +Y, X toward -Z) that lays the slab's long side (its X) along the plane's long edge.
 * (ax, az) = the plane's local X axis in Stage space, projected on the floor; w is measured along it, d across it.
 * The slab is symmetric, so the result is folded into [-90, 90).
 */
fun slabYawDeg(ax: Float, az: Float, w: Float, d: Float): Float {
    if (ax == 0f && az == 0f) return 0f
    var deg = Math.toDegrees(atan2(-az, ax).toDouble()).toFloat() + if (d > w) 90f else 0f
    deg = ((deg + 90f) % 180f + 180f) % 180f - 90f
    return deg
}
