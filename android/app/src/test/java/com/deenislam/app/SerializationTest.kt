package com.deenislam.app

import com.deenislam.app.data.PrayerCache
import com.deenislam.app.data.decodePrayerCache
import com.deenislam.app.data.encodePrayerCache
import com.deenislam.app.data.parseQuranBookmark
import com.deenislam.app.data.quranBookmarkKey
import com.deenislam.app.ui.screens.Dua
import com.deenislam.app.ui.screens.QuranSurah
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SerializationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun prayerCache_roundTripKeepsMethodAndTimes() {
        val cache = PrayerCache(
            date = "2026-12-19",
            lat = 22.3569,
            lng = 91.7832,
            method = 3,
            fajr = "05:05",
            sunrise = "06:20",
            dhuhr = "12:05",
            asr = "16:30",
            maghrib = "18:10",
            isha = "19:30",
            hijri = "৭ রজব ১৪৪৮ হিজরি",
        )
        assertEquals(cache, decodePrayerCache(encodePrayerCache(cache)))
    }

    @Test
    fun prayerCache_corruptOrOldJsonFallsBackSafely() {
        assertNull(decodePrayerCache("not json"))
        val old = decodePrayerCache("""{"date":"2026-12-19","fajr":"05:00"}""")
        assertNotNull(old)
        assertEquals(1, old!!.method)
        assertEquals("05:00", old.fajr)
        assertEquals("", old.isha)
    }

    @Test
    fun dua_deserializesAssetShape() {
        val dua = json.decodeFromString<Dua>(
            """{"id":"1","category":"সকাল - সন্ধ্যা","title_bn":"যিকরের ফযীলত","chapter":"None","tags":"জিকির","arabic_text":"فَاذْكُرُونِي","bangla_translation":"অতএব তোমরা আমাকে স্মরণ কর","transliteration":"None","reference":"সূরা আল-বাকারাহ - ২:১৫২"}""",
        )
        assertEquals("1", dua.id)
        assertEquals("সকাল - সন্ধ্যা", dua.category)
        assertTrue(dua.arabic_text!!.isNotBlank())
        assertEquals("None", dua.transliteration)
    }

    @Test
    fun quranSurah_deserializesSnakeCaseFields() {
        val surah = json.decodeFromString<QuranSurah>(
            """{"id":1,"name_ar":"الفاتحة","name_bn":"আল-ফাতিহা","name_en":"Al-Fatihah","meaning_bn":"সূচনা","revelation":"মাক্কী","total_ayahs":7,"ayahs":[{"number":1,"arabic":"بِسْمِ","bangla":"শুরু করছি"}]}""",
        )
        assertEquals(1, surah.id)
        assertEquals("আল-ফাতিহা", surah.nameBn)
        assertEquals("الفاتحة", surah.nameAr)
        assertEquals(7, surah.totalAyahs)
        assertEquals(1, surah.ayahs.size)
        assertEquals("শুরু করছি", surah.ayahs.first().bangla)
    }

    @Test
    fun bookmarkKeys_roundTripAndRejectInvalid() {
        val key = quranBookmarkKey(2, 255)
        assertEquals("2:255", key)
        assertEquals(2, parseQuranBookmark(key)?.surahId)
        assertEquals(255, parseQuranBookmark(key)?.ayahNumber)
        assertNull(parseQuranBookmark("bad"))
        assertNull(parseQuranBookmark("0:1"))
        assertNull(parseQuranBookmark("1:-2"))
        assertNull(parseQuranBookmark("1:2:3"))
    }
}
