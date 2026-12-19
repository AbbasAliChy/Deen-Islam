package com.deenislam.app.ui.screens

import android.Manifest
import android.content.Context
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.PRAYER_DEFAULT_LAT
import com.deenislam.app.data.PRAYER_DEFAULT_LNG
import com.deenislam.app.data.fetchLastLocation
import com.deenislam.app.data.hasLocationPermission
import com.deenislam.app.data.openAppSettings
import com.deenislam.app.data.toBengaliDigits
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldSoft
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldSoft
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// Kaaba coordinates
private const val KAABA_LAT = 21.4225
private const val KAABA_LNG = 39.8262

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
    val accelerometer = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val magnetometer = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }
    val hasCompass = rotationSensor != null || (accelerometer != null && magnetometer != null)

    val savedLocation = remember { AppPreferences.savedLocation(context) }
    var heading by remember { mutableFloatStateOf(0f) }
    var hasHeading by remember { mutableStateOf(false) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var lat by rememberSaveable { mutableDoubleStateOf(savedLocation?.lat ?: PRAYER_DEFAULT_LAT) }
    var lng by rememberSaveable { mutableDoubleStateOf(savedLocation?.lng ?: PRAYER_DEFAULT_LNG) }
    var useDeviceLocation by rememberSaveable { mutableStateOf(savedLocation != null) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    val qibla = remember(lat, lng) { qiblaAngle(lat, lng) }

    fun applyDeviceLocation() {
        locationMessage = null
        fetchLastLocation(
            context = context,
            onResult = { newLat, newLng ->
                AppPreferences.saveLocation(context, newLat, newLng)
                lat = newLat
                lng = newLng
                useDeviceLocation = true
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

    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) applyDeviceLocation()
    }

    DisposableEffect(sensorManager, rotationSensor, accelerometer, magnetometer) {
        if (!hasCompass) return@DisposableEffect onDispose {}
        val listener = object : SensorEventListener {
            private val gravity = FloatArray(3)
            private val geomagnetic = FloatArray(3)
            private var hasGravity = false
            private var hasGeomagnetic = false

            override fun onSensorChanged(event: SensorEvent?) {
                val e = event ?: return
                var rawHeading: Float? = null
                when (e.sensor?.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotationMatrix = FloatArray(9)
                        val remap = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, e.values)
                        SensorManager.remapCoordinateSystem(
                            rotationMatrix,
                            SensorManager.AXIS_X,
                            SensorManager.AXIS_Z,
                            remap,
                        )
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(remap, orientation)
                        rawHeading = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(e.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(e.values, 0, geomagnetic, 0, 3)
                        hasGeomagnetic = true
                    }
                }
                if (rawHeading == null && rotationSensor == null && hasGravity && hasGeomagnetic) {
                    val rotationMatrix = FloatArray(9)
                    val inclinationMatrix = FloatArray(9)
                    if (SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        rawHeading = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    }
                }
                val raw = rawHeading ?: return
                val normalized = ((raw % 360f) + 360f) % 360f
                if (hasHeading) {
                    var delta = normalized - heading
                    if (delta > 180f) delta -= 360f
                    if (delta < -180f) delta += 360f
                    heading = ((heading + delta * 0.18f) % 360f + 360f) % 360f
                } else {
                    heading = normalized
                    hasHeading = true
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                sensorAccuracy = accuracy
            }
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magnetometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val relativeAngle = (((qibla - heading) % 360) + 360) % 360
    val qiblaText = toBengaliDigits(String.format(Locale.US, "%.1f", qibla))
    val headingText = toBengaliDigits(String.format(Locale.US, "%.0f", heading))
    val compassDescription = "কিবলা কম্পাস। কাবার দিক $qiblaText ডিগ্রি, ফোনের দিক $headingText ডিগ্রি"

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
            modifier = Modifier
                .padding(top = 4.dp)
                .semantics(mergeDescendants = true) { contentDescription = compassDescription },
        ) {
            val ringColor = MaterialTheme.colorScheme.surface
            val tickColor = MaterialTheme.colorScheme.primary
            val rimColor = MaterialTheme.colorScheme.primary
            Canvas(Modifier.size(268.dp)) {
                val radius = size.minDimension / 2f
                drawCircle(color = ringColor, radius = radius)
                drawCircle(
                    color = GoldAccent.copy(alpha = 0.45f),
                    radius = radius - 6.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = rimColor,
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
                        value = "$qiblaText°",
                        background = GoldSoft,
                        valueColor = EmeraldDeep,
                        modifier = Modifier.weight(1f),
                    )
                    CompassStat(
                        label = "ফোনের দিক",
                        value = "$headingText°",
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

        if (!hasCompass) {
            NoteCard(
                "এই ডিভাইসে কম্পাস সেন্সর নেই। কাবার দিকের কোণ দেখানো হচ্ছে, তবে ফোনের দিক মাপা যাচ্ছে না।",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        } else if (hasHeading && sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) {
            NoteCard(
                "কম্পাসের নির্ভুলতা কম। ধাতব বস্তু থেকে দূরে গিয়ে ফোন ৮-আকারে ঘুরিয়ে ক্যালিব্রেট করুন।",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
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
                "লোকেশন অনুমতি দেওয়া হয়নি। ডিফল্ট চট্টগ্রামের অবস্থান ব্যবহার করা হচ্ছে।",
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
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (permissionDenied) "লোকেশনের অনুমতি সেটিংসে দিন"
                else "📍 আমার লোকেশন ব্যবহার করুন",
            )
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
