package com.abyanmengaji.yukngaji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataTest {
    @Test
    fun lettersComplete() {
        assertEquals(29, Letters.size)
        assertEquals(29, Letters.map { it.slug }.toSet().size)
        assertEquals("alif", Letters.first().slug)
        assertEquals("ya", Letters.last().slug)
        assertTrue(Letters.any { it.slug == "ha" })
        assertTrue(Letters.any { it.slug == "ha2" })
        assertTrue(Letters.any { it.slug == "hamzah" })
    }

    @Test
    fun doaComplete() {
        assertEquals(4, DoaList.size)
        assertEquals(4, DoaList.map { it.slug }.toSet().size)
    }
}
