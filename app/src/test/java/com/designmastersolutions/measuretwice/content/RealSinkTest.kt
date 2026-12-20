package com.designmastersolutions.measuretwice.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Oval card against a real catalog sink: Kohler K-2210 Caxton, whose spec sheet says
// "Fits standard 14- x 17-inch countertop cutout" (https://resources.kohler.com/webassets/kpna/catalog/pdf/en/K-2210_spec.pdf).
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
}
