package com.deenislam.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// Kaaba coordinates
private const val KAABA_LAT = 21.4225
private const val KAABA_LNG = 39.8262

// Default: Chattogram, Bangladesh
private const val DEFAULT_LAT = 22.3569
private const val DEFAULT_LNG = 91.7832

fun qiblaAngle(lat: Double, lng: Double): Double {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(KAABA_LAT)
    val deltaLambda = Math.toRadians(KAABA_LNG - lng)
    val y = sin(deltaLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
    return (Math.toDegrees(atan2(y, x)) + 360) % 360
}

@Composable
fun QiblaScreen() {
    val context = LocalContext.current
    val sensorManager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val rotationSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    val hasSensor = rotationSensor != null
    var heading by remember { mutableFloatStateOf(0f) }
    var lat by remember { mutableStateOf(DEFAULT_LAT) }
    var lng by remember { mutableStateOf(DEFAULT_LNG) }
    var useDeviceLocation by remember { mutableStateOf(false) }
    val qibla = remember(lat, lng) { qiblaAngle(lat, lng) }

    fun applyDeviceLocation() {
        try {
            @Suppress("MissingPermission")
            val locationClient = LocationServices.getFusedLocationProviderClient(context)
            locationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    lat = location.latitude
                    lng = location.longitude
                    useDeviceLocation = true
                }
            }
        } catch (_: SecurityException) {
        }
    }

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) applyDeviceLocation()
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            applyDeviceLocation()
        }
    }

    DisposableEffect(sensorManager, rotationSensor) {
        if (rotationSensor == null) return@DisposableEffect onDispose {}
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    val remap = FloatArray(9)
                    val rotationMatrix = FloatArray(9)
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_X, SensorManager.AXIS_Z, remap)
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(remap, orientation)
                    heading = Math.toDegrees(orientation[0].toDouble()).toFloat().let { if (it < 0) it + 360 else it }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val relativeAngle = (((qibla - heading) % 360) + 360) % 360

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("কিবলা কম্পাস", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 16.dp)) {
            Text(
                "⬆",
                fontSize = 110.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.rotate(relativeAngle.toFloat()),
            )
        }
        Text("কাবার দিক: ${"%.1f".format(qibla)}°", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("ফোনের দিক: ${"%.0f".format(heading)}°", style = MaterialTheme.typography.bodyLarge)
        Text(
            if (useDeviceLocation) "আপনার অবস্থানের ভিত্তিতে হিসাব করা হয়েছে।"
            else "ডিফল্ট অবস্থান: চট্টগ্রাম (আনুমানিক হিসাব)।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (!hasSensor) {
            Text(
                "এই ডিভাইসে কম্পাস সেন্সর নেই। কাবার দিকের কোণ দেখানো হচ্ছে, তবে ফোনের দিক মাপা যাচ্ছে না।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Button(
            onClick = { locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text("আমার লোকেশন ব্যবহার করুন")
        }
        Text(
            "তীরটি কাবার দিকে ঘোরে। ফোন সোজা ধরে রাখুন। ম্যাগনেটিক সেন্সরের কারণে ধাতব বস্তু থেকে দূরে থাকুন এবং ফোন ৮-আকারে ঘুরিয়ে ক্যালিব্রেট করুন।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
