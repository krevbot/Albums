package com.calmapps.calmmusic.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseYearParsingTest {

    @Test
    fun parsesBareFourDigitYear() {
        assertEquals(2001, extractReleaseYear(listOf("2001")))
    }

    @Test
    fun parsesIsoFullDate() {
        assertEquals(2001, extractReleaseYear(listOf("2001-07-17")))
    }

    @Test
    fun parsesAlternateDateFormats() {
        assertEquals(2001, extractReleaseYear(listOf("2001/07/17")))
        assertEquals(2001, extractReleaseYear(listOf("2001.07.17")))
        assertEquals(2001, extractReleaseYear(listOf("2001-07")))
        assertEquals(2001, extractReleaseYear(listOf("2001-07-17T12:30:00Z")))
    }

    @Test
    fun trimsWhitespaceAroundYearAndDate() {
        assertEquals(2001, extractReleaseYear(listOf("  2001  ")))
        assertEquals(2001, extractReleaseYear(listOf("  2001-07-17  ")))
    }

    @Test
    fun examinesAllValuesUntilAValidReleaseYearIsFound() {
        assertEquals(2001, extractReleaseYear(listOf("", "not-a-date", "2001-07-17", "2001")))
        assertEquals(2001, extractReleaseYear(listOf("not-a-date", "2001")))
    }

    @Test
    fun ignoresMissingInvalidAndOriginalYearStyleValues() {
        assertEquals(null, extractReleaseYear(listOf(null, "", " ", "unknown", "abc-07-17", "001-07-17")))
        assertEquals(null, extractReleaseYear(listOf("1999 original release")))
        assertEquals(null, extractReleaseYear(listOf("2001abc")))
    }

    @Test
    fun doesNotInventYearFromAnUnrelatedNumber() {
        assertEquals(null, extractReleaseYear(listOf("track 2001")))
        assertEquals(null, extractReleaseYear(listOf("2001abc")))
    }
}
