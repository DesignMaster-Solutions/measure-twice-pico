package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Oval card against a real catalog sink: Kohler K-2210 Caxton, whose spec sheet says
// "Fits standard 14- x 17-inch countertop cutout" (https://resources.kohler.com/webassets/kpna/catalog/pdf/en/K-2210_spec.pdf).
// Rectangle card against the Kraus KCU-241 template (below).
class RealSinkTest {
    private val oval = SINKS[0]
    private val inch = 2.54

    @Test fun ovalCardIsTheKohlerK2210Cutout() {
        assertEquals(17 * inch, oval.w, 0.5)
        assertEquals(14 * inch, oval.h, 0.5)
    }

    @Test fun k2210CenteredOnA22InchTopClearsTheShopMinimum() {
        val p = startPosition(oval)
        val r = railsFor(oval, p.x, p.z)
        assertEquals(10.0, r.front, 1e-6)
        assertEquals(10.0, r.back, 1e-6)
        assertTrue(r.front >= SHOP_MIN_DEFAULT && r.back >= SHOP_MIN_DEFAULT)
    }

    // Rectangle card against Kraus KCU-241 Elavo: the cut line of the manufacturer template DXF
    // (linked on kraususa.com) is 455 x 295 mm with 9 mm corners; the template asks for at least
    // 4.5 in (11.43 cm) from the wall for faucet clearance before cutting.
    private val rect = SINKS[1]

    @Test fun rectangleCardIsTheKrausKcu241CutLine() {
        assertEquals(45.5, rect.w, 1e-6)
        assertEquals(29.5, rect.h, 1e-6)
        assertEquals(0.9, rect.radius, 1e-6)
    }

    @Test fun kcu241CenteredOnA22InchTopLeavesTheTemplateFaucetClearance() {
        val p = startPosition(rect)
        val r = railsFor(rect, p.x, p.z)
        assertEquals(13.25, r.back, 1e-6)
        assertTrue(r.back >= 4.5 * inch && r.front >= SHOP_MIN_DEFAULT)
    }

    @Test fun cardLabelKeepsTheHalfCentimetre() = assertEquals("45.5 x 29.5 cm", sizeLabel(rect))

    // Large rectangle card against Kraus KCU-251: the cut line of the manufacturer template DXF
    // (https://images.salsify.com/raw/upload/s--O1qkmJFe--/iwzzgkywswhchba88fzc.dxf, linked on kraususa.com)
    // is 506 x 342 mm with 9 mm corners; the same 4.5 in (11.43 cm) faucet clearance from the wall.
    private val large = SINKS[2]

    @Test fun largeRectangleCardIsTheKrausKcu251CutLine() {
        assertEquals(50.6, large.w, 1e-6)
        assertEquals(34.2, large.h, 1e-6)
        assertEquals(0.9, large.radius, 1e-6)
        assertEquals("50.6 x 34.2 cm", sizeLabel(large))
    }

    // Centered on a 22-inch top the back rail is 10.9 cm, under the template clearance:
    // one 1 cm nudge toward the front fixes it and the front rail still clears the shop minimum.
    @Test fun kcu251CenteredMissesTheTemplateClearanceAndOneNudgeFixesIt() {
        val p = startPosition(large)
        val centered = railsFor(large, p.x, p.z)
        assertEquals(10.9, centered.back, 1e-6)
        assertTrue(centered.back < 4.5 * inch)
        val nudged = railsFor(large, p.x, p.z + 1.0)
        assertTrue(nudged.back >= 4.5 * inch)
        assertTrue(canLock(nudged, SHOP_MIN_DEFAULT))
    }

    // The app now says it too: the back rail under the template clearance gets a note with the nudge that fixes it.
    @Test fun appWarnsWhenTheBackRailMissesTheTemplateFaucetClearance() {
        val p = startPosition(large)
        val note = faucetClearanceNote(large, railsFor(large, p.x, p.z))
        assertEquals("Back rail 10.9 cm is under the 11.4 cm faucet clearance on the sink template: move 1 cm toward the front", note)
        assertNull(faucetClearanceNote(large, railsFor(large, p.x, p.z + 1.0)))
    }

    @Test fun noClearanceNoteWhenTheTemplateIsMetOrSilent() {
        val r = startPosition(rect)
        assertNull(faucetClearanceNote(rect, railsFor(rect, r.x, r.z)))
        val o = startPosition(oval)
        assertNull(oval.faucetClearance) // the K-2210 spec sheet gives no wall clearance
        assertNull(faucetClearanceNote(oval, railsFor(oval, o.x, o.z)))
    }
}
