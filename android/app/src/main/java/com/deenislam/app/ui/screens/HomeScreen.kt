package com.deenislam.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.PRAYER_DEFAULT_LAT
import com.deenislam.app.data.PRAYER_DEFAULT_LNG
import com.deenislam.app.data.PrayerCache
import com.deenislam.app.data.fetchPrayerTimes
import com.deenislam.app.data.findNextPrayer
import com.deenislam.app.data.formatCountdown
import com.deenislam.app.data.loadPrayerCache
import com.deenislam.app.data.toTimesData
import com.deenislam.app.ui.DuasRoute
import com.deenislam.app.ui.IslamicBasicsRoute
import com.deenislam.app.ui.NamazShikshaRoute
import com.deenislam.app.ui.PrayerRoute
import com.deenislam.app.ui.QiblaRoute
import com.deenislam.app.ui.QuranRoute
import com.deenislam.app.ui.TasbihRoute
import com.deenislam.app.ui.components.FeatureCard
import com.deenislam.app.ui.components.HeroBrush
import com.deenislam.app.ui.components.IslamicPattern
import com.deenislam.app.ui.theme.EmeraldPrimary
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldLight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.time.LocalDateTime

private data class Feature(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accent: Color,
    val route: Any,
)

@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 7.dp.toPx()
        val inset = stroke / 2
        val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = Color.White.copy(alpha = 0.22f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = GoldLight,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun NextPrayerCard(onClick: () -> Unit) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var cache by remember { mutableStateOf<PrayerCache?>(null) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    val today = now.toLocalDate().toString()
    val method = AppPreferences.prayerMethod(context)
    val location = AppPreferences.savedLocation(context)
    val lat = location?.lat ?: PRAYER_DEFAULT_LAT
    val lng = location?.lng ?: PRAYER_DEFAULT_LNG

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }

    LaunchedEffect(today, method, lat, lng) {
        val saved = loadPrayerCache(context)?.takeIf {
            it.date == today && it.method == method && it.lat == lat && it.lng == lng
        }
        if (saved != null) {
            cache = saved
            loading = false
            failed = false
            return@LaunchedEffect
        }
        loading = true
        failed = false
        try {
            val entry = fetchPrayerTimes(context, today, lat, lng, method)
            cache = entry
            failed = entry == null
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            failed = true
        } finally {
            loading = false
        }
    }

    val currentCache = cache?.takeIf {
        it.date == today && it.method == method && it.lat == lat && it.lng == lng
    }
    val stale = cache != null && currentCache == null
    val showLoading = loading || (stale && !failed)
    val next = currentCache?.toTimesData()?.let { findNextPrayer(it, now.toLocalTime().toSecondOfDay()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(HeroBrush)
            .clickable(
                onClickLabel = "নামাজের সময় দেখুন",
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        IslamicPattern(Modifier.matchParentSize())
        when {
            showLoading -> Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text(
                    "নামাজের সময় আনা হচ্ছে…",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "এক মুহূর্ত অপেক্ষা করুন",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            next == null -> Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text(
                    if (failed) "আজকের সময় আনা যায়নি" else "নামাজের সময় এখনো সংরক্ষিত হয়নি",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "ইন্টারনেট চালু করে ট্যাপ করুন — নামাজের সময় স্ক্রিনে আবার চেষ্টা করা যাবে",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            else -> Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "পরবর্তী নামাজ",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Text(
                            next.nameBn,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            next.timeText,
                            color = GoldLight,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        "বাকি " + formatCountdown(next.remainingSeconds),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                Box(
                    modifier = Modifier.size(74.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ProgressRing(progress = next.elapsedFraction, modifier = Modifier.fillMaxSize())
                    Text(next.emoji, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    val features = listOf(
        Feature("কুরআন", "১১৪ সূরা • বাংলা অনুবাদ", "📖", EmeraldPrimary, QuranRoute),
        Feature("নামাজ শিক্ষা", "ওজু • নিয়ম • দোয়া", "🕌", EmeraldRich, NamazShikshaRoute),
        Feature("নামাজের সময়", "লোকেশন অনুযায়ী সময়", "⏰", Color(0xFFD07A2D), PrayerRoute),
        Feature("কিবলা", "কাবার দিক নির্ণয়", "🧭", Color(0xFF2D7FB8), QiblaRoute),
        Feature("তাসবিহ", "জিকর কাউন্টার", "📿", Color(0xFF8E5BB5), TasbihRoute),
        Feature("দোয়া ও যিকর", "সকাল • সন্ধ্যা • দৈনন্দিন", "🤲", Color(0xFFC0567A), DuasRoute),
        Feature("ইসলামিক শিক্ষা", "ঈমান • রোজা • যাকাত", "📘", Color(0xFF2E8B8B), IslamicBasicsRoute),
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    "আসসালামু আলাইকুম",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "দ্বীন ইসলাম — আপনার অফলাইন দৈনন্দিন সঙ্গী",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            NextPrayerCard(onClick = { navController.navigate(PrayerRoute) })
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Text("আপনার জন্য", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "যেকোনো সময়, ইন্টারনেট ছাড়াই",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(features) { feature ->
            FeatureCard(
                title = feature.title,
                subtitle = feature.subtitle,
                emoji = feature.emoji,
                accent = feature.accent,
                onClick = { navController.navigate(feature.route) },
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                "সব কনটেন্ট অ্যাপের ভেতরে সংরক্ষিত। নামাজের সময় ছাড়া কোনো ইন্টারনেট লাগে না।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
            )
        }
    }
}
