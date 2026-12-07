package com.designmastersolutions.measuretwice.content

import kotlin.math.abs

/** A detected plane reduced to what choosing the vanity top needs (Stage space, meters). */
data class TopCandidate(val semantic: String, val upward: Boolean, val x: Float, val y: Float, val z: Float, val w: Float, val d: Float, val aboveFloor: Float = y)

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
