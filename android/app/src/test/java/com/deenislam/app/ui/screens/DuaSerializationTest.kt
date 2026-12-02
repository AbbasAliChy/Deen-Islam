package com.deenislam.app.ui.screens

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DuaSerializationTest {
    @Test
    fun decodesCurrentSupabaseDuaRowWithNullableAndFutureFields() {
        val payload = """[
            {
              "id":"5e9cacb0-9b17-4699-b576-efcb575c1387",
              "category":"অসুস্থতা-মৃত্যু",
              "title_bn":"অসুস্থতা-মৃত্যু — দোয়া 139",
              "title_en":"When visiting the sick",
              "arabic_text":"لَا بَأْسَ طَهُورٌ إِنْ شَاءَ اللَّهُ.",
              "bangla_translation":null,
              "transliteration":null,
              "english_translation":"May it be a purification, if Allah wills.",
              "reference":"Al-Bukhaaree with Al-Fath 10/118",
              "source_number":"139",
              "source_id":"hisnul-49-1",
              "created_at":"2026-12-01T00:00:00Z"
            }
        ]""".trimIndent()

        val dua = Json { ignoreUnknownKeys = true }.decodeFromString<List<Dua>>(payload).single()

        assertEquals("5e9cacb0-9b17-4699-b576-efcb575c1387", dua.id)
        assertEquals("অসুস্থতা-মৃত্যু", dua.category)
        assertEquals("When visiting the sick", dua.title_en)
        assertEquals("139", dua.source_number)
        assertNull(dua.bangla_translation)
    }
}
