package com.deenislam.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.PRAYER_DEFAULT_LAT
import com.deenislam.app.data.PRAYER_DEFAULT_LNG
import com.deenislam.app.data.cleanTime
import com.deenislam.app.data.fetchLastLocation
import com.deenislam.app.data.fetchPrayerTimes
import com.deenislam.app.data.findNextPrayer
import com.deenislam.app.data.formatClock
import com.deenislam.app.data.hasLocationPermission
import com.deenislam.app.data.loadPrayerCache
import com.deenislam.app.data.openAppSettings
import com.deenislam.app.data.prayerMethodLabel
import com.deenislam.app.data.toTimesData
import com.deenislam.app.ui.components.IconTile
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

private data class PrayerRowUi(
    val key: String,
    val name: String,
    val emoji: String,
    val accent: Color,
    val rawTime: String,
)

@Composable
fun PrayerTimesScreen() {
    val context = LocalContext.current
    val today = remember { LocalDate.now().toString() }
    val method = AppPreferences.prayerMethod(context)
    val savedLocation = remember { AppPreferences.savedLocation(context) }
    var lat by rememberSaveable { mutableDoubleStateOf(savedLocation?.lat ?: PRAYER_DEFAULT_LAT) }
    var lng by rememberSaveable { mutableDoubleStateOf(savedLocation?.lng ?: PRAYER_DEFAULT_LNG) }
    var hasCustomLocation by rememberSaveable { mutableStateOf(savedLocation != null) }
    val cached = remember {
        loadPrayerCache(context)?.takeIf {
            it.date == today && it.method == method && it.lat == lat && it.lng == lng
        }
    }
    var times by remember { mutableStateOf(cached?.toTimesData()) }
    var hijri by remember { mutableStateOf(cached?.hijri?.takeIf { it.isNotBlank() }) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(times == null) }
    var usingSavedTimes by remember { mutableStateOf(times != null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var nowSeconds by remember { mutableIntStateOf(LocalTime.now().toSecondOfDay()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowSeconds = LocalTime.now().toSecondOfDay()
            delay(1000)
        }
    }

    fun applyDeviceLocation() {
        locationMessage = null
        fetchLastLocation(
            context = context,
            onResult = { newLat, newLng ->
                AppPreferences.saveLocation(context, newLat, newLng)
                lat = newLat
                lng = newLng
                hasCustomLocation = true
                permissionDenied = false
            },
            onFailure = {
                locationMessage = "লোকেশন পাওয়া যায়নি। জিপিএস চালু করে আবার চেষ্টা করুন।"
            },
        )
    }

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) applyDeviceLocation() else permissionDenied = true
    }

    fun onFetchFailed() {
        if (times == null) {
            error = "নামাজের সময় আনা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
        } else {
            usingSavedTimes = true
        }
    }

    LaunchedEffect(lat, lng, method, reloadToken) {
        loading = true
        try {
            val entry = fetchPrayerTimes(context, today, lat, lng, method)
            if (entry == null) {
                onFetchFailed()
            } else {
                times = entry.toTimesData()
                hijri = entry.hijri.takeIf { it.isNotBlank() }
                usingSavedTimes = false
                error = null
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
        if (hasLocationPermission(context)) applyDeviceLocation()
    }

    val nextPrayer = times?.let { findNextPrayer(it, nowSeconds) }
    val prayerRows = times?.let { t ->
        listOf(
            PrayerRowUi("Fajr", "ফজর", "🌅", Color(0xFF2D7FB8), cleanTime(t.fajr)),
            PrayerRowUi("Sunrise", "সূর্যোদয়", "☀️", GoldAccent, cleanTime(t.sunrise)),
            PrayerRowUi("Dhuhr", "যোহর", "🏙️", EmeraldRich, cleanTime(t.dhuhr)),
            PrayerRowUi("Asr", "আসর", "🌤️", Color(0xFFD07A2D), cleanTime(t.asr)),
            PrayerRowUi("Maghrib", "মাগরিব", "🌇", Color(0xFFC0567A), cleanTime(t.maghrib)),
            PrayerRowUi("Isha", "এশা", "🌙", Color(0xFF4A5BA8), cleanTime(t.isha)),
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHero(
            title = "নামাজের সময়",
            subtitle = (if (hasCustomLocation) "আপনার লোকেশন অনুযায়ী" else "চট্টগ্রাম, বাংলাদেশ (ডিফল্ট)") +
                (hijri?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""),
            arabic = "الصلاة",
            modifier = Modifier.padding(bottom = 4.dp),
        ) {
            if (nextPrayer != null) {
                Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(
                        "পরবর্তী: ${nextPrayer.nameBn} — ${nextPrayer.timeText}",
                        Color.White.copy(alpha = 0.16f),
                        Color.White,
                    )
                    Text(
                        "বাকি ${nextPrayer.countdownText}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        if (loading) {
            Text(
                "সময় আনা হচ্ছে…",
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

        prayerRows?.let { rows ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                rows.forEachIndexed { index, row ->
                    val isNext = row.key == nextPrayer?.key
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isNext) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            )
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconTile(emoji = row.emoji, accent = row.accent, size = 40.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                row.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            if (isNext) {
                                Text(
                                    "পরবর্তী ওয়াক্ত • বাকি ${nextPrayer?.countdownText.orEmpty()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Text(
                            formatClock(row.rawTime),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (index < rows.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }

        if (usingSavedTimes && error == null) {
            TextButton(
                onClick = { reloadToken++ },
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text("আবার চেষ্টা করুন")
            }
        }

        locationMessage?.let { message ->
            NoteCard(
                message,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
        if (permissionDenied) {
            NoteCard(
                "লোকেশন অনুমতি দেওয়া হয়নি। ডিফল্ট চট্টগ্রামের সময় দেখানো হচ্ছে।",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        }

        FilledTonalButton(
            onClick = {
                when {
                    hasLocationPermission(context) -> applyDeviceLocation()
                    permissionDenied -> openAppSettings(context)
                    else -> locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
            Text(
                if (permissionDenied) "লোকেশনের অনুমতি সেটিংসে দিন"
                else "📍 আমার লোকেশন ব্যবহার করুন",
            )
        }
        NoteCard(
            "সময়ের হিসাব আল-আধান (Aladhan) ফ্রি API থেকে আনা হয় এবং একই দিনের জন্য ফোনে সংরক্ষিত থাকে। হিসাব পদ্ধতি: ${prayerMethodLabel(method)} — সেটিংস থেকে বদলানো যায়।",
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}
