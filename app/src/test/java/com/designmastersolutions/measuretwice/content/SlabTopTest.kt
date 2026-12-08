package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SlabTopTest {
    private fun p(sem: String, y: Float, up: Boolean = true, w: Float = 1f, d: Float = 0.6f) = TopCandidate(sem, up, 0f, y, -1f, w, d)

    @Test fun floorCeilingAndUndersidesNeverWin() {
        assertNull(pickTop(listOf(p("FLOOR", 0f), p("CEILING", 2.6f, up = false), p("TABLE", 0.75f, up = false))))
        // The PICO Emulator living room side table: 17 x 17 cm at 75 cm.
        assertNull(pickTop(listOf(p("TABLE", 0.754f, w = 0.17f, d = 0.17f))))
    }

    @Test fun emulatorTableReportedDownwardStillCountsButCabinetUndersideDoesNot() {
        assertEquals(true, isTopFace("TABLE", "HORIZONTAL_DOWNWARD"))
        assertEquals(false, isTopFace("CABINET", "HORIZONTAL_DOWNWARD"))
        assertEquals(false, isTopFace("CEILING", "VERTICAL"))
        assertEquals(true, isTopFace("UNKNOWN", "HORIZONTAL_UPWARD"))
    }

    @Test fun heightCountsFromTheDetectedFloor() {
        // Emulator room: floor plane at y = 0.40, a 44 x 43 cm table top at y = 1.10 -> 70 cm above the floor.
        val table = p("TABLE", 1.104f, w = 0.44f, d = 0.43f)
        val top = pickTop(listOf(p("FLOOR", 0.40f, w = 4.9f, d = 2.9f), table, p("BED", 0.866f)))!!
        assertEquals(table.y, top.y, 1e-6f)
        assertEquals(0.704f, top.aboveFloor, 1e-3f)
    }

    @Test fun tableBeatsOtherLabelAtCounterHeightThenClosestToVanity() {
        val bed = p("BED", 0.86f)
        val low = p("TABLE", 0.72f)
        val vanity = p("CABINET", 0.85f)
        assertEquals(vanity, pickTop(listOf(bed, low, vanity)))
        assertEquals(low, pickTop(listOf(bed, low)))
        assertEquals(bed, pickTop(listOf(bed, p("SOFA", 0.45f))))
    }

    @Test fun slabLongSideFollowsThePlaneLongEdge() {
        assertEquals(0f, slabYawDeg(1f, 0f, 1.2f, 0.6f), 1e-3f)       // plane X = Stage X, long along X
        assertEquals(-90f, slabYawDeg(1f, 0f, 0.6f, 1.2f), 1e-3f)     // long across X -> quarter turn
        assertEquals(30f, slabYawDeg(0.866f, -0.5f, 1.2f, 0.6f), 1e-2f) // plane turned 30 deg (X toward -Z)
        assertEquals(30f, slabYawDeg(-0.866f, 0.5f, 1.2f, 0.6f), 1e-2f) // same edge, axis flipped: symmetric slab
        assertEquals(-60f, slabYawDeg(0.866f, -0.5f, 0.6f, 1.2f), 1e-2f)
        assertEquals(0f, slabYawDeg(0f, 0f, 1f, 2f), 1e-6f)           // degenerate axis keeps the fixed heading
    }
}
