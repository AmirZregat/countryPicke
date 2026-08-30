package com.amirzregat.countrypicker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountryCatalogueTest {

    @Test
    fun `an empty or blank query matches everything`() {
        assertEquals(CountryCatalogue.all.size, CountryCatalogue.search("").size)
        assertEquals(CountryCatalogue.all.size, CountryCatalogue.search("   ").size)
    }

    @Test
    fun `search matches the english name case-insensitively`() {
        val results = CountryCatalogue.search("jorDAN")
        assertEquals(1, results.size)
        assertEquals("JO", results[0].isoCode)
    }

    @Test
    fun `search matches the arabic name`() {
        assertTrue(CountryCatalogue.search("مصر").any { it.isoCode == "EG" })
    }

    @Test
    fun `search matches the dial code`() {
        assertTrue(CountryCatalogue.search("+962").any { it.isoCode == "JO" })
        // A bare fragment matches too, as a contains-check should.
        assertTrue(CountryCatalogue.search("962").any { it.isoCode == "JO" })
    }

    @Test
    fun `search preserves catalogue order`() {
        val results = CountryCatalogue.search("united")
        assertEquals(listOf("AE", "GB", "US"), results.map { it.isoCode })
    }

    @Test
    fun `a non-match returns nothing`() {
        assertTrue(CountryCatalogue.search("zzzzzz").isEmpty())
    }

    @Test
    fun `iso codes are unique`() {
        val codes = CountryCatalogue.all.map { it.isoCode }
        assertEquals(codes.size, codes.toSet().size)
    }

    @Test
    fun `the catalogue includes the countries whose iso codes are kotlin keywords`() {
        assertTrue(CountryCatalogue.all.any { it.isoCode == "IN" })
        assertTrue(CountryCatalogue.all.any { it.isoCode == "IS" })
    }

    @Test
    fun `matches is the predicate search uses`() {
        val jordan = CountryCatalogue.all.first { it.isoCode == "JO" }
        assertTrue(CountryCatalogue.matches(jordan, "jordan"))
        assertFalse(CountryCatalogue.matches(jordan, "egypt"))
    }
}
