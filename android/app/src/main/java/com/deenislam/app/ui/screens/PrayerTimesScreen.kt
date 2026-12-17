package com.deenislam.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.deenislam.app.data.PrayerTimesApi
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

// Default: Chattogram, Bangladesh
private const val DEFAULT_LAT = 22.3569
private const val DEFAULT_LNG = 91.7832
private const val PREFS_NAME = "deen_islam_prefs"
private const val CACHE_KEY = "prayer_times_cache"

private val HIJRI_MONTHS_BN = listOf(
    "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল", "জমাদিউস সানি",
    "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ",
)

@Serializable
private data class PrayerCache(
    val date: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val fajr: String = "",
    val sunrise: String = "",
    val dhuhr: String = "",
    val asr: String = "",
    val maghrib: String = "",
    val isha: String = "",
    val hijri: String = "",
)

private val cacheJson = Json { ignoreUnknownKeys = true }

private fun loadPrayerCache(context: Context): PrayerCache? {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(CACHE_KEY, null) ?: return null
    return try {
        cacheJson.decodeFromString<PrayerCache>(raw)
    } catch (_: Exception) {
        null
    }
}

private fun savePrayerCache(context: Context, cache: PrayerCache) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(CACHE_KEY, cacheJson.encodeToString(cache))
        .apply()
}

private fun cleanTime(value: String): String = value.substringBefore(" (").trim()

private fun formatHijri(hijri: PrayerTimesApi.HijriDate?): String {
    if (hijri == null) return ""
    val month = hijri.month?.number?.let { number -> HIJRI_MONTHS_BN.getOrNull(number - 1) }
        ?: hijri.month?.en.orEmpty()
    return "${hijri.day} $month ${hijri.year} হিজরি".trim()
}

@Composable
fun PrayerTimesScreen() {
    val context = LocalContext.current
    val today = remember { LocalDate.now().toString() }
    val cached = remember { loadPrayerCache(context)?.takeIf { it.date == today } }

    var lat by remember { mutableStateOf(cached?.lat?.takeIf { it != 0.0 } ?: DEFAULT_LAT) }
    var lng by remember { mutableStateOf(cached?.lng?.takeIf { it != 0.0 } ?: DEFAULT_LNG) }
    var times by remember {
        mutableStateOf(
            cached?.let {
                PrayerTimesApi.Timings(
                    Fajr = it.fajr,
                    Sunrise = it.sunrise,
                    Dhuhr = it.dhuhr,
                    Asr = it.asr,
                    Maghrib = it.maghrib,
                    Isha = it.isha,
                )
            }
        )
    }
    var hijri by remember { mutableStateOf(cached?.hijri?.takeIf { it.isNotBlank() }) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(times == null) }
    var usingSavedTimes by remember { mutableStateOf(times != null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    fun applyDeviceLocation() {
        try {
            @Suppress("MissingPermission")
            val locationClient = LocationServices.getFusedLocationProviderClient(context)
            locationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    lat = location.latitude
                    lng = location.longitude
                }
            }
        } catch (_: SecurityException) {
        }
    }

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) applyDeviceLocation()
    }

    LaunchedEffect(lat, lng, reloadToken) {
        loading = true
        try {
            val response = PrayerTimesApi.getTimes(lat, lng)
            val timings = response.data?.timings
            if (timings == null) {
                if (times == null) {
                    error = "নামাজের সময় আনা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                } else {
                    usingSavedTimes = true
                }
            } else {
                times = timings
                hijri = formatHijri(response.data?.date?.hijri)
                usingSavedTimes = false
                error = null
                savePrayerCache(
                    context,
                    PrayerCache(
                        date = today,
                        lat = lat,
                        lng = lng,
                        fajr = timings.Fajr,
                        sunrise = timings.Sunrise,
                        dhuhr = timings.Dhuhr,
                        asr = timings.Asr,
                        maghrib = timings.Maghrib,
                        isha = timings.Isha,
                        hijri = hijri.orEmpty(),
                    ),
                )
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            if (times == null) {
                error = "নামাজের সময় আনা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
            } else {
                usingSavedTimes = true
            }
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            applyDeviceLocation()
        } else {
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val usingDefaultLocation = lat == DEFAULT_LAT && lng == DEFAULT_LNG

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        Text("নামাজের সময়", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            (if (usingDefaultLocation) "চট্টগ্রাম, বাংলাদেশ (ডিফল্ট)" else "আপনার লোকেশন অনুযায়ী") +
                (hijri?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (loading) {
            Text("লোড হচ্ছে…", modifier = Modifier.padding(vertical = 8.dp))
        }
        if (usingSavedTimes) {
            Text(
                "অফলাইনে সংরক্ষিত সময় দেখানো হচ্ছে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            Button(onClick = { reloadToken++ }, modifier = Modifier.padding(bottom = 8.dp)) {
                Text("আবার চেষ্টা করুন")
            }
        }
        times?.let { t ->
            listOf(
                "ফজর" to t.Fajr,
                "সূর্যোদয়" to t.Sunrise,
                "যোহর" to t.Dhuhr,
                "আসর" to t.Asr,
                "মাগরিব" to t.Maghrib,
                "এশা" to t.Isha,
            ).forEach { (name, time) ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        "$name — ${cleanTime(time)}",
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Button(
            onClick = { locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text("আমার লোকেশন ব্যবহার করুন")
        }
        Text(
            "সময়ের হিসাব আল-আধান (Aladhan) ফ্রি API থেকে আনা হয় এবং একই দিনের জন্য ফোনে সংরক্ষিত থাকে। করাচি (Karachi) হিসাব পদ্ধতি ব্যবহার করা হয়।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
