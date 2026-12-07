package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Test

/** The window and the 1:1 Stage read one Plan, so a sink change must reset what was laid out for the old sink. */
class PlanTest {
    @Test fun changingTheSinkResetsPositionAndWalk() {
        val p = Plan().copy(pos = Point2(5.0, 3.0)).selectSink(0)
        assertEquals(0, p.sinkIndex)
        assertEquals(startPosition(SINKS[0]), p.pos)
        assertEquals(Walk(), p.walk)
    }

    @Test fun sinkIsFrozenWhileTracing() {
        val start = Plan()
        val r = railsFor(start.sink, start.pos.x, start.pos.z)
        val tracing = start.copy(walk = start.walk.lock(r, true, SHOP_MIN_DEFAULT).marked())
        assertEquals(tracing, tracing.selectSink(0))
    }
}
