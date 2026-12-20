package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Test

// Same flow as DC6/DC7 in the SPECS Lens LEAF scenarios: lock, five Marked taps, summary of the locked values.
class WalkTest {
    private val big = SINKS[2]

    @Test fun lockThenFiveMarksEndsWithLockedSummary() {
        val p = startPosition(big)
        val r = railsFor(big, p.x, p.z)
        var w = Walk().lock(r, true, SHOP_MIN_DEFAULT)
        assertEquals(Phase.TRACING, w.phase)
        repeat(4) { w = w.marked() }
        assertEquals(Phase.TRACING, w.phase)
        assertEquals(4, w.markIndex) // 5th target is the faucet hole
        w = w.marked()
        assertEquals(Phase.DONE, w.phase)
        assertEquals(summaryFor(r, true, 5), w.summary())
        assertEquals(w, w.marked()) // no marks after done
    }

    @Test fun thinRailCannotLockAndUnlockResets() {
        val f = clampPosition(big, 0.0, 999.0)
        assertEquals(Phase.POSITIONING, Walk().lock(railsFor(big, f.x, f.z), true, SHOP_MIN_DEFAULT).phase)
        val p = startPosition(big)
        val w = Walk().lock(railsFor(big, p.x, p.z), true, SHOP_MIN_DEFAULT).marked().unlock()
        assertEquals(Walk(), w)
    }

    @Test fun pinchCountsOnlyOnTheCurrentMark() {
        val p = startPosition(big)
        assertEquals(Walk(), Walk().markedAt(0)) // not locked yet: pinching the stone does nothing
        var w = Walk().lock(railsFor(big, p.x, p.z), true, SHOP_MIN_DEFAULT)
        assertEquals(w, w.markedAt(1)) // wrong corner
        assertEquals(w, w.markedAt(-1)) // an entity that is not a mark
        repeat(5) { w = w.markedAt(it) }
        assertEquals(Phase.DONE, w.phase)
    }

    @Test fun stoneNoteNamesTheMarkToPinch() {
        val plan = Plan()
        assertEquals("Lock the layout in the window to start marking", stoneNote(plan))
        val w = plan.walk.lock(railsFor(plan.sink, plan.pos.x, plan.pos.z), true, SHOP_MIN_DEFAULT).markedAt(0)
        assertEquals("Pencil mark 2 of 5: front-right corner, then pinch it", stoneNote(plan.copy(walk = w)))
    }
}
