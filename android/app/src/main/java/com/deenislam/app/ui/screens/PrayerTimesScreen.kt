package com.deenislam.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.deenislam.app.data.PrayerTimesApi
import com.deenislam.app.ui.components.IconTile
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldSoft
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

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

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun findNextPrayer(times: PrayerTimesApi.Timings): String? {
    val now = LocalTime.now()
    val prayers = listOf(
        "Fajr" to times.Fajr,
        "Dhuhr" to times.Dhuhr,
        "Asr" to times.Asr,
        "Maghrib" to times.Maghrib,
        "Isha" to times.Isha,
    )
    return prayers.firstOrNull { (_, raw) ->
        try {
            LocalTime.parse(cleanTime(raw), timeFormatter).isAfter(now)
        } catch (_: Exception) {
            false
        }
    }?.first
}

private data class PrayerRow(
    val key: String,
    val name: String,
    val emoji: String,
    val accent: Color,
    val time: String,
)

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

    fun onFetchFailed() {
        if (times == null) {
            error = "নামাজের সময় আনা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
        } else {
            usingSavedTimes = true
        }
    }

    LaunchedEffect(lat, lng, reloadToken) {
        loading = true
        try {
            val response = PrayerTimesApi.getTimes(lat, lng)
            val timings = response.data?.timings
            if (timings == null) {
                onFetchFailed()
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
            onFetchFailed()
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
    val nextPrayer = remember(times) { times?.let { findNextPrayer(it) } }
    val prayerRows = times?.let { t ->
        listOf(
            PrayerRow("Fajr", "ফজর", "🌅", Color(0xFF2D7FB8), cleanTime(t.Fajr)),
            PrayerRow("Sunrise", "সূর্যোদয়", "☀️", GoldAccent, cleanTime(t.Sunrise)),
            PrayerRow("Dhuhr", "যোহর", "🏙️", EmeraldRich, cleanTime(t.Dhuhr)),
            PrayerRow("Asr", "আসর", "🌤️", Color(0xFFD07A2D), cleanTime(t.Asr)),
            PrayerRow("Maghrib", "মাগরিব", "🌇", Color(0xFFC0567A), cleanTime(t.Maghrib)),
            PrayerRow("Isha", "এশা", "🌙", Color(0xFF4A5BA8), cleanTime(t.Isha)),
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHero(
            title = "নামাজের সময়",
            subtitle = (if (usingDefaultLocation) "চট্টগ্রাম, বাংলাদেশ (ডিফল্ট)" else "আপনার লোকেশন অনুযায়ী") +
                (hijri?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""),
            arabic = "الصلاة",
            modifier = Modifier.padding(bottom = 4.dp),
        ) {
            if (nextPrayer != null) {
                val nextName = prayerRows?.firstOrNull { it.key == nextPrayer }?.let { "${it.name} — ${it.time}" }
                if (nextName != null) {
                    Row(Modifier.padding(top = 12.dp)) {
                        Pill("পরবর্তী: $nextName", GoldSoft, EmeraldDeep)
                    }
                }
            }
        }

        if (loading) {
            Text(
                "লোড হচ্ছে…",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        if (usingSavedTimes) {
            NoteCard("অফলাইনে সংরক্ষিত সময় দেখানো হচ্ছে।")
        }
        error?.let {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(it, color = MaterialTheme.colorScheme.onErrorContainer)
                    Button(onClick = { reloadToken++ }, modifier = Modifier.padding(top = 8.dp)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }

        prayerRows?.forEach { row ->
            val isNext = row.key == nextPrayer
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNext) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = if (isNext) BorderStroke(1.5.dp, GoldAccent) else null,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(emoji = row.emoji, accent = row.accent, size = 42.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            row.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (isNext) {
                            Text(
                                "পরবর্তী ওয়াক্ত",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDeep,
                            )
                        }
                    }
                    Text(
                        row.time,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        FilledTonalButton(
            onClick = { locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
            Text("📍 আমার লোকেশন ব্যবহার করুন")
        }
        NoteCard(
            "সময়ের হিসাব আল-আধান (Aladhan) ফ্রি API থেকে আনা হয় এবং একই দিনের জন্য ফোনে সংরক্ষিত থাকে। করাচি (Karachi) হিসাব পদ্ধতি ব্যবহার করা হয়।",
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}
