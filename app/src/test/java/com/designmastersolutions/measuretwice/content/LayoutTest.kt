package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Same checks as layoutSelfCheck() in the SPECS Lens (MeasureTwiceLayout.ts).
class LayoutTest {
    private val big = SINKS[2]

    @Test fun startIsCenteredAndRailsAddUp() {
        val p = startPosition(big)
        val r = railsFor(big, p.x, p.z)
        assertEquals(r.left, r.right, 1e-6)
        assertEquals(SLAB_D, r.front + r.back + big.h, 1e-6)
        assertEquals(SLAB_W, r.left + r.right + big.w, 1e-6)
    }

    @Test fun clampKeepsCutoutAndFaucetOnSlab() {
        val c = clampPosition(big, 999.0, 999.0)
        assertEquals(0.0, railsFor(big, c.x, c.z).right, 1e-6)
        assertEquals(0.0, railsFor(big, c.x, c.z).front, 1e-6)
        val cb = clampPosition(big, 0.0, -999.0)
        assertEquals(-SLAB_D / 2, cb.z - faucetOffset(big) - FAUCET_DIAMETER / 2, 1e-6)
    }

    @Test fun ovalHasFiveMarks() = assertEquals(5, markPoints(SINKS[0]).size)

    @Test fun summaryFormat() = assertEquals(
        "Front 9.0 cm · Back 11.0 cm · Centered · 5 marks",
        summaryFor(Rails(9.0, 11.0, 30.0, 30.0), true, 5),
    )

    @Test fun thinFrontRailBlocksLock() {
        val front = clampPosition(big, 0.0, 999.0)
        assertFalse(canLock(railsFor(big, front.x, front.z), SHOP_MIN_DEFAULT))
        val p = startPosition(big)
        assertTrue(canLock(railsFor(big, p.x, p.z), 0.0))
    }
}
