package com.dailychineseword.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class WidgetArtTest {

    @Test
    fun `the painting alternates with the slot`() {
        assertEquals(WidgetArt.Sun, artFor(0, 0))
        assertEquals(WidgetArt.Mist, artFor(1, 0))
        assertEquals(WidgetArt.Sun, artFor(2, 0))
    }

    @Test
    fun `Next flips the painting without waiting for the slot`() {
        assertNotEquals(artFor(40, 0), artFor(40, 1))
        assertEquals(artFor(40, 0), artFor(40, 2))
    }

    @Test
    fun `the same card keeps its painting`() {
        assertEquals(artFor(7, 0), artFor(7, 0))
        assertEquals(artFor(7, 3), artFor(9, 1))
    }

    @Test
    fun `slots before the epoch still alternate`() {
        assertEquals(WidgetArt.Sun, artFor(-2, 0))
        assertEquals(WidgetArt.Mist, artFor(-1, 0))
    }
}
