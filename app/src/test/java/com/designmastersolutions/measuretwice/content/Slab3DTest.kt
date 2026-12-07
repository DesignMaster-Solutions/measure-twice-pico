package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Slab3DTest {
    @Test fun scaledSlabAndEveryMarkFitTheView() {
        val view = 0.6
        val s = sceneScale(view)
        assertEquals(view * 0.9, SLAB_W / 100 * s, 1e-9)
        SINKS.forEach { sink ->
            val p = clampPosition(sink, 999.0, 999.0) // pushed to the corner
            markPoints(sink).forEach { m ->
                assertTrue(kotlin.math.abs((p.x + m.x + MARK_RADIUS) / 100 * s) <= view / 2)
            }
        }
    }

    @Test fun markColoursFollowTheWalk() {
        val r = railsFor(SINKS[2], 0.0, 0.0)
        var w = Walk().lock(r, true, SHOP_MIN_DEFAULT).marked().marked()
        assertEquals(listOf(MarkState.DONE, MarkState.DONE, MarkState.CURRENT, MarkState.PENDING, MarkState.PENDING),
            (0 until 5).map { markState(w, it) })
        repeat(3) { w = w.marked() }
        assertEquals(List(5) { MarkState.DONE }, (0 until 5).map { markState(w, it) })
        assertEquals(List(5) { MarkState.PENDING }, (0 until 5).map { markState(Walk(), it) })
    }
}
