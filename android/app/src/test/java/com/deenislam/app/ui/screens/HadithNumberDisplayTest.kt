package com.deenislam.app.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class HadithNumberDisplayTest {
    private fun hadith(
        hadithNumber: Int = 0,
        sourceNumber: String? = null,
        canonicalNumber: String? = null,
    ) = Hadith(
        id = "test",
        hadith_number = hadithNumber,
        source_number = sourceNumber,
        canonical_number = canonicalNumber,
    )

    @Test
    fun prefersCanonicalNumberWhenItDiffersFromSourceSequence() {
        // Sahih Muslim: sequence 93 carries the printed number 8 (sunnah.com/muslim:8).
        val row = hadith(hadithNumber = 93, sourceNumber = "93", canonicalNumber = "8")
        assertEquals("8", row.displayNumber())
    }

    @Test
    fun keepsFractionalSourceNumbers() {
        // Bukhari splits 402 into 402 and 402.2; both carry the same integer hadith_number.
        val row = hadith(hadithNumber = 402, sourceNumber = "402.2", canonicalNumber = "402.2")
        assertEquals("402.2", row.displayNumber())
    }

    @Test
    fun fallsBackToSourceNumberForRowsImportedBeforeCanonicalNumbers() {
        val row = hadith(hadithNumber = 93, sourceNumber = "93", canonicalNumber = null)
        assertEquals("93", row.displayNumber())
    }

    @Test
    fun fallsBackToIntegerNumberWhenNoSourceNumberExists() {
        val row = hadith(hadithNumber = 12)
        assertEquals("12", row.displayNumber())
    }

    @Test
    fun ignoresBlankCanonicalNumber() {
        val row = hadith(hadithNumber = 5, sourceNumber = "5", canonicalNumber = "   ")
        assertEquals("5", row.displayNumber())
    }
}
