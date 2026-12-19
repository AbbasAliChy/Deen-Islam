package com.deenislam.app.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PRAYER_CACHE_KEY = "prayer_times_cache"

private val cacheJson = Json { ignoreUnknownKeys = true }

/** Same-day prayer times and Hijri date saved on the device for offline use. */
@Serializable
data class PrayerCache(
    val date: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val method: Int = 1,
    val fajr: String = "",
    val sunrise: String = "",
    val dhuhr: String = "",
    val asr: String = "",
    val maghrib: String = "",
    val isha: String = "",
    val hijri: String = "",
)

fun PrayerCache.toTimesData() = PrayerTimesData(
    fajr = fajr,
    sunrise = sunrise,
    dhuhr = dhuhr,
    asr = asr,
    maghrib = maghrib,
    isha = isha,
)

fun loadPrayerCache(context: Context): PrayerCache? {
    val raw = context.getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)
        .getString(PRAYER_CACHE_KEY, null) ?: return null
    return decodePrayerCache(raw)
}

fun savePrayerCache(context: Context, cache: PrayerCache) {
    context.getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(PRAYER_CACHE_KEY, encodePrayerCache(cache))
        .apply()
}

/** Fetches prayer times from Aladhan, saves them for offline use and returns the cache entry. */
suspend fun fetchPrayerTimes(
    context: Context,
    date: String,
    lat: Double,
    lng: Double,
    method: Int,
): PrayerCache? {
    val data = PrayerTimesApi.getTimes(lat, lng, method).data
    val timings = data?.timings ?: return null
    val cache = PrayerCache(
        date = date,
        lat = lat,
        lng = lng,
        method = method,
        fajr = timings.Fajr,
        sunrise = timings.Sunrise,
        dhuhr = timings.Dhuhr,
        asr = timings.Asr,
        maghrib = timings.Maghrib,
        isha = timings.Isha,
        hijri = formatHijri(data.date?.hijri),
    )
    savePrayerCache(context, cache)
    return cache
}

internal fun encodePrayerCache(cache: PrayerCache): String = cacheJson.encodeToString(cache)

internal fun decodePrayerCache(raw: String): PrayerCache? = try {
    cacheJson.decodeFromString<PrayerCache>(raw)
} catch (_: Exception) {
    null
}
