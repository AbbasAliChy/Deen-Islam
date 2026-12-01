package com.deenislam.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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

// Default: Chattogram, Bangladesh
private const val DEFAULT_LAT = 22.3569
private const val DEFAULT_LNG = 91.7832

@Composable
fun PrayerTimesScreen() {
    val context = LocalContext.current
    var lat by remember { mutableStateOf(DEFAULT_LAT) }
    var lng by remember { mutableStateOf(DEFAULT_LNG) }
    var times by remember { mutableStateOf<PrayerTimesApi.Timings?>(null) }
    var hijri by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try {
                LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) { lat = loc.latitude; lng = loc.longitude }
                }
            } catch (_: SecurityException) { }
        }
    }

    LaunchedEffect(lat, lng) {
        loading = true
        try {
            val res = PrayerTimesApi.getTimes(lat, lng)
            times = res.data?.timings
            val h = res.data?.date?.hijri
            hijri = h?.let { "${it.day} ${it.month?.en ?: ""} ${it.year} হিজরি" }
            error = null
        } catch (e: Exception) {
            error = "সময় লোড করা যায়নি: ${e.message}"
        } finally { loading = false }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("নামাজের সময়", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("চট্টগ্রাম, বাংলাদেশ (ডিফল্ট) • ${hijri ?: ""}", style = MaterialTheme.typography.bodyMedium)
        if (loading) Text("লোড হচ্ছে...")
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        times?.let { t ->
            listOf("ফজর" to t.Fajr, "সূর্যোদয়" to t.Sunrise, "যোহর" to t.Dhuhr, "আসর" to t.Asr, "মাগরিব" to t.Maghrib, "এশা" to t.Isha).forEach { (name, time) ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("$name — $time", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
            }
        }
        Button(onClick = { locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION) }, modifier = Modifier.padding(top = 12.dp)) {
            Text("আমার লোকেশন ব্যবহার করুন")
        }
    }
}
