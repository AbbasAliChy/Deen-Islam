package com.deenislam.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerLogicTest {
    private val times = PrayerTimesData(
        fajr = "05:05 (BDT)",
        sunrise = "06:20 (BDT)",
        dhuhr = "12:05 (BDT)",
        asr = "16:30 (BDT)",
        maghrib = "18:10 (BDT)",
        isha = "19:30 (BDT)",
    )

    @Test
    fun parseTimeSeconds_handlesSuffixAndInvalidValues() {
        assertEquals(5 * 3600 + 5 * 60, parseTimeSeconds("05:05 (BDT)"))
        assertEquals(12 * 3600, parseTimeSeconds("12:00"))
        assertNull(parseTimeSeconds("not-a-time"))
        assertNull(parseTimeSeconds("25:00"))
        assertNull(parseTimeSeconds("12:75"))
    }

    @Test
    fun nextPrayer_beforeFajr_isFajrToday() {
        val next = findNextPrayer(times, 4 * 3600)!!
        assertEquals("Fajr", next.key)
        assertEquals("ফজর", next.nameBn)
        assertEquals(3900, next.remainingSeconds)
        assertEquals("০১:০৫:০০", next.countdownText)
        assertEquals("ভোর ৫:০৫", next.timeText)
        assertTrue(next.elapsedFraction in 0f..1f)
    }

    @Test
    fun nextPrayer_betweenFajrAndDhuhr_isDhuhr() {
        val now = 9 * 3600
        val next = findNextPrayer(times, now)!!
        assertEquals("Dhuhr", next.key)
        assertEquals((12 * 3600 + 5 * 60) - now, next.remainingSeconds)
    }

    @Test
    fun nextPrayer_atExactPrayerTime_movesToFollowingPrayer() {
        val next = findNextPrayer(times, 12 * 3600 + 5 * 60)!!
        assertEquals("Asr", next.key)
    }

    @Test
    fun nextPrayer_afterIsha_wrapsToNextDayFajr() {
        val now = 23 * 3600
        val next = findNextPrayer(times, now)!!
        assertEquals("Fajr", next.key)
        assertEquals(24 * 3600 + 5 * 3600 + 5 * 60 - now, next.remainingSeconds)
        assertTrue(next.remainingSeconds > 6 * 3600)
    }

    @Test
    fun nextPrayer_fractionStaysWithinBoundsAcrossWholeDay() {
        var seconds = 0
        while (seconds < 86400) {
            val next = findNextPrayer(times, seconds)!!
            assertTrue("remaining at $seconds", next.remainingSeconds in 1..86400)
            assertTrue("fraction at $seconds", next.elapsedFraction in 0f..1f)
            seconds += 300
        }
    }

    @Test
    fun nextPrayer_returnsNullForEmptyTimes() {
        assertNull(findNextPrayer(PrayerTimesData(), 3600))
    }

    @Test
    fun prayerSlots_areSortedByTimeAndSkipInvalid() {
        val slots = prayerSlots(
            PrayerTimesData(
                fajr = "05:00",
                dhuhr = "bad",
                asr = "16:00",
                maghrib = "18:00",
                isha = "19:30",
            ),
        )
        assertEquals(listOf("Fajr", "Asr", "Maghrib", "Isha"), slots.map { it.key })
    }

    @Test
    fun formatClock_usesBengaliPeriodAndDigits() {
        assertEquals("ভোর ৫:০৫", formatClock("05:05"))
        assertEquals("সকাল ৯:০০", formatClock("09:00"))
        assertEquals("দুপুর ১২:০৫", formatClock("12:05"))
        assertEquals("দুপুর ৩:০০", formatClock("15:00"))
        assertEquals("বিকাল ৪:৩০", formatClock("16:30"))
        assertEquals("সন্ধ্যা ৬:১০", formatClock("18:10"))
        assertEquals("রাত ৭:৩০", formatClock("19:30"))
        assertEquals("রাত ১২:১০", formatClock("00:10"))
        assertEquals("অজানা", formatClock("অজানা"))
    }

    @Test
    fun formatCountdown_usesBengaliDigits() {
        assertEquals("০০:০০:০০", formatCountdown(0))
        assertEquals("০১:০৫:০০", formatCountdown(3900))
        assertEquals("২৩:৫৯:৫৯", formatCountdown(86399))
    }

    @Test
    fun formatHijri_formatsBengaliDateAndHandlesMissing() {
        val hijri = PrayerTimesApi.HijriDate(
            day = "12",
            month = PrayerTimesApi.HijriMonth(en = "Ramadan", number = 9),
            year = "1447",
        )
        assertEquals("১২ রমজান ১৪৪৭ হিজরি", formatHijri(hijri))
        assertEquals("", formatHijri(null))
        val fallback = PrayerTimesApi.HijriDate(
            day = "3",
            month = PrayerTimesApi.HijriMonth(en = "Unknown", number = 0),
            year = "1447",
        )
        assertEquals("৩ Unknown ১৪৪৭ হিজরি", formatHijri(fallback))
    }

    @Test
    fun prayerMethodLabel_returnsDefaultForUnknownId() {
        assertEquals("করাচি (বাংলাদেশ)", prayerMethodLabel(1))
        assertEquals("করাচি (বাংলাদেশ)", prayerMethodLabel(999))
    }

    @Test
    fun toBengaliDigits_convertsOnlyAsciiDigits() {
        assertEquals("০১২৩৪৫৬৭৮৯", toBengaliDigits("0123456789"))
        assertEquals("abc ১২", toBengaliDigits("abc 12"))
    }
}
