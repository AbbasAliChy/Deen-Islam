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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldPrimary
import com.deenislam.app.ui.theme.EmeraldSoft
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldSoft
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
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHero(
            title = "কিবলা কম্পাস",
            subtitle = "কাবার দিক নির্ণয় — ফোন সোজা ধরে রাখুন",
            arabic = "القبلة",
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            val ringColor = MaterialTheme.colorScheme.surface
            val tickColor = EmeraldDeep
            Canvas(Modifier.size(268.dp)) {
                val radius = size.minDimension / 2f
                drawCircle(color = ringColor, radius = radius)
                drawCircle(
                    color = GoldAccent.copy(alpha = 0.45f),
                    radius = radius - 6.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = EmeraldPrimary,
                    radius = radius,
                    style = Stroke(width = 8.dp.toPx()),
                )
                for (i in 0 until 72) {
                    rotate(i * 5f) {
                        val longTick = i % 9 == 0
                        val start = radius - (if (longTick) 26.dp.toPx() else 18.dp.toPx())
                        drawLine(
                            color = if (longTick) GoldAccent else tickColor.copy(alpha = 0.35f),
                            start = Offset(size.width / 2f, size.height / 2f - start),
                            end = Offset(size.width / 2f, size.height / 2f - radius + 14.dp.toPx()),
                            strokeWidth = (if (longTick) 2.dp.toPx() else 1.dp.toPx()),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            // Needle pointing to the Qibla
            Canvas(Modifier.size(268.dp).rotate(relativeAngle.toFloat())) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val tip = cy - size.minDimension * 0.34f
                val base = cy + size.minDimension * 0.06f
                val half = size.minDimension * 0.055f
                val arrow = Path().apply {
                    moveTo(cx, tip)
                    lineTo(cx + half, base)
                    lineTo(cx, base - half * 0.8f)
                    lineTo(cx - half, base)
                    close()
                }
                drawPath(arrow, GoldAccent)
                val tail = Path().apply {
                    moveTo(cx, cy + size.minDimension * 0.34f)
                    lineTo(cx + half * 0.75f, cy + size.minDimension * 0.08f)
                    lineTo(cx, cy + size.minDimension * 0.14f)
                    lineTo(cx - half * 0.75f, cy + size.minDimension * 0.08f)
                    close()
                }
                drawPath(tail, EmeraldSoft)
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.size(82.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🕋", fontSize = 36.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompassStat(
                        label = "কাবার দিক",
                        value = "${"%.1f".format(qibla)}°",
                        background = GoldSoft,
                        valueColor = EmeraldDeep,
                        modifier = Modifier.weight(1f),
                    )
                    CompassStat(
                        label = "ফোনের দিক",
                        value = "${"%.0f".format(heading)}°",
                        background = EmeraldSoft,
                        valueColor = EmeraldDeep,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    if (useDeviceLocation) "আপনার অবস্থানের ভিত্তিতে হিসাব করা হয়েছে।"
                    else "ডিফল্ট অবস্থান: চট্টগ্রাম (আনুমানিক হিসাব)।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        if (!hasSensor) {
            NoteCard(
                "এই ডিভাইসে কম্পাস সেন্সর নেই। কাবার দিকের কোণ দেখানো হচ্ছে, তবে ফোনের দিক মাপা যাচ্ছে না।",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        }

        FilledTonalButton(
            onClick = { locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("📍 আমার লোকেশন ব্যবহার করুন")
        }
        NoteCard(
            "তীরটি কাবার দিকে ঘোরে। ফোন সোজা ধরে রাখুন। ম্যাগনেটিক সেন্সরের কারণে ধাতব বস্তু থেকে দূরে থাকুন এবং ফোন ৮-আকারে ঘুরিয়ে ক্যালিব্রেট করুন।",
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

@Composable
private fun CompassStat(
    label: String,
    value: String,
    background: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(background, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
        )
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.Center,
        )
    }
}
