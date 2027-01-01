package com.abyanmengaji.yukngaji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataTest {
    @Test
    fun lettersComplete() {
        assertEquals(30, Letters.size)
        assertEquals(30, Letters.map { it.slug }.toSet().size)
        assertEquals("alif", Letters.first().slug)
        assertEquals("ya", Letters.last().slug)
        assertTrue(Letters.any { it.slug == "ha" })
        assertTrue(Letters.any { it.slug == "ha2" })
        assertTrue(Letters.any { it.slug == "hamzah" })
        // Urutan persis gambar conk: Nun, Wau, Ha, Lam Alif, Hamzah, Ya
        assertEquals(
            listOf("nun", "wau", "ha2", "lamalif", "hamzah", "ya"),
            Letters.takeLast(6).map { it.slug }
        )
        assertEquals(
            listOf("Alif", "Ba", "Ta", "Tsa", "Jim", "Ha", "Kha", "Dal", "Dzal", "Ra",
                "Zai", "Sin", "Syin", "Shad", "Dhad", "Tha", "Zha", "'Ain", "Ghain", "Fa",
                "Qof", "Kaf", "Lam", "Mim", "Nun", "Wau", "Ha", "Lam Alif", "Hamzah", "Ya"),
            Letters.map { it.name }
        )
    }

    @Test
    fun doaComplete() {
        assertEquals(4, DoaList.size)
        assertEquals(4, DoaList.map { it.slug }.toSet().size)
    }
    @Test
    fun jilidComplete() {
        assertEquals(6, JilidList.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), JilidList.map { it.number })
        assertTrue(JilidList.all { it.examples.size == it.slugs.size })
        assertEquals(84, JilidList.sumOf { it.slugs.size })
        assertEquals(84, JilidList.flatMap { it.slugs }.toSet().size)
        assertEquals("j1_01", JilidList[0].slugs.first())
        assertEquals("j6_08", JilidList[5].slugs.last())
    }
}
