package com.deenislam.app.ui

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationRoutesSerializationTest {
    private val json = Json

    @Test
    fun everyTypedNavigationRouteCanBeSerialized() {
        assertRoundTrip(HomeRoute.serializer(), HomeRoute)
        assertRoundTrip(QuranRoute.serializer(), QuranRoute)
        assertRoundTrip(NamazShikshaRoute.serializer(), NamazShikshaRoute)
        assertRoundTrip(IslamicBasicsRoute.serializer(), IslamicBasicsRoute)
        assertRoundTrip(PrayerRoute.serializer(), PrayerRoute)
        assertRoundTrip(QiblaRoute.serializer(), QiblaRoute)
        assertRoundTrip(TasbihRoute.serializer(), TasbihRoute)
        assertRoundTrip(DuasRoute.serializer(), DuasRoute)
        assertRoundTrip(SettingsRoute.serializer(), SettingsRoute)
    }

    private fun <T> assertRoundTrip(serializer: KSerializer<T>, value: T) {
        val encoded = json.encodeToString(serializer, value)
        assertEquals(value, json.decodeFromString(serializer, encoded))
    }
}
