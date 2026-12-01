package com.deenislam.app.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Prayer times via Aladhan API (free, no key required).
 * Docs: https://aladhan.com/prayer-times-api
 * Method 1 = University of Islamic Sciences, Karachi (common in BD)
 */
object PrayerTimesApi {
    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
    }

    @Serializable
    data class Timings(
        val Fajr: String = "", val Sunrise: String = "", val Dhuhr: String = "",
        val Asr: String = "", val Maghrib: String = "", val Isha: String = ""
    )

    @Serializable
    data class HijriDate(val day: String = "", val month: HijriMonth? = null, val year: String = "")

    @Serializable
    data class HijriMonth(val en: String = "", val number: Int = 0)

    @Serializable
    data class DateInfo(val hijri: HijriDate? = null, val gregorian: GregorianDate? = null)

    @Serializable
    data class GregorianDate(val day: String = "", val month: GregorianMonth? = null, val year: String = "")

    @Serializable
    data class GregorianMonth(val en: String = "", val number: Int = 0)

    @Serializable
    data class Data(val timings: Timings? = null, val date: DateInfo? = null)

    @Serializable
    data class Response(val code: Int = 0, val status: String = "", val data: Data? = null)

    suspend fun getTimes(lat: Double, lng: Double, method: Int = 1): Response {
        val url = "https://api.aladhan.com/v1/timings?latitude=$lat&longitude=$lng&method=$method"
        return client.get(url).body<Response>()
    }
}
