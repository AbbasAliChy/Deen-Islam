package com.deenislam.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.deenislam.app.BuildConfig
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.PRAYER_METHODS
import com.deenislam.app.data.ThemeMode
import com.deenislam.app.data.toBengaliDigits
import com.deenislam.app.ui.DuasRoute
import com.deenislam.app.ui.IslamicBasicsRoute
import com.deenislam.app.ui.NamazShikshaRoute
import com.deenislam.app.ui.PrayerRoute
import com.deenislam.app.ui.QiblaRoute
import com.deenislam.app.ui.TasbihRoute
import com.deenislam.app.ui.components.IconTile
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent
import java.util.Locale

private data class MoreItem(val label: String, val emoji: String, val accent: Color, val route: Any)

@Composable
fun SettingsScreen(
    navController: NavController,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val context = LocalContext.current
    var prayerMethod by remember { mutableIntStateOf(AppPreferences.prayerMethod(context)) }
    val savedLocation = remember { AppPreferences.savedLocation(context) }

    val items = listOf(
        MoreItem("নামাজ শিক্ষা", "🕌", EmeraldRich, NamazShikshaRoute),
        MoreItem("ইসলামিক মৌলিক শিক্ষা", "📘", Color(0xFF2E8B8B), IslamicBasicsRoute),
        MoreItem("নামাজের সময়", "⏰", Color(0xFFD07A2D), PrayerRoute),
        MoreItem("কিবলা কম্পাস", "🧭", Color(0xFF2D7FB8), QiblaRoute),
        MoreItem("তাসবিহ", "📿", Color(0xFF8E5BB5), TasbihRoute),
        MoreItem("দোয়া ও যিকর", "🤲", Color(0xFFC0567A), DuasRoute),
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHero(
            title = "সেটিংস ও আরও",
            subtitle = "Deen Islam v${BuildConfig.VERSION_NAME} • অফলাইন সংস্করণ",
        )

        SectionTitle("থিম")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                ThemeMode.SYSTEM to "সিস্টেম",
                ThemeMode.LIGHT to "লাইট",
                ThemeMode.DARK to "ডার্ক",
            ).forEach { (mode, label) ->
                FilterChip(
                    selected = themeMode == mode,
                    onClick = { onThemeModeChange(mode) },
                    label = { Text(label, modifier = Modifier.padding(horizontal = 4.dp)) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = themeMode == mode,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }

        SectionTitle("নামাজের সময়ের হিসাব")
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(Modifier.fillMaxWidth()) {
                PRAYER_METHODS.forEachIndexed { index, method ->
                    val selected = prayerMethod == method.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = {
                                    AppPreferences.setPrayerMethod(context, method.id)
                                    prayerMethod = method.id
                                },
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Text(
                            method.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(start = 8.dp).weight(1f),
                        )
                    }
                    if (index != PRAYER_METHODS.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
        NoteCard("পদ্ধতি বদলালে নামাজের সময় নতুন করে আনা হবে। বাংলাদেশের জন্য 'করাচি' ডিফল্ট রাখা হয়েছে।")

        NoteCard(
            savedLocation?.let {
                "সংরক্ষিত লোকেশন: ${toBengaliDigits(String.format(Locale.US, "%.3f", it.lat))}, " +
                    "${toBengaliDigits(String.format(Locale.US, "%.3f", it.lng))}। নামাজের সময় বা কিবলা স্ক্রিন থেকে লোকেশন আপডেট করুন।"
            } ?: "লোকেশন এখনো সেট করা হয়নি — ডিফল্ট চট্টগ্রাম ব্যবহার হচ্ছে। নামাজের সময় বা কিবলা স্ক্রিন থেকে আপনার লোকেশন সেট করুন।",
        )

        SectionTitle("আরও ফিচার")
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                onClickLabel = "${item.label} খুলুন",
                                role = Role.Button,
                            ) { navController.navigate(item.route) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconTile(emoji = item.emoji, accent = item.accent, size = 40.dp)
                        Text(
                            item.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Text("›", color = GoldAccent, style = MaterialTheme.typography.titleLarge)
                    }
                    if (index != items.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconTile(emoji = "📦", accent = GoldAccent, size = 40.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "সব কনটেন্ট অফলাইনে",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        "কুরআন, দোয়া, নামাজ শিক্ষা ও ইসলামিক মৌলিক শিক্ষা অ্যাপের ভেতরেই সংরক্ষিত আছে — ইন্টারনেট ছাড়াই পড়া যায়। ইন্টারনেট শুধু নামাজের সময় আনার জন্য ব্যবহৃত হয়। কোনো অ্যাকাউন্ট, বিজ্ঞাপন বা অ্যানালিটিক্স নেই।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        Text(
            "সব তথ্য এই ডিভাইসেই সংরক্ষিত থাকে: থিম, পছন্দের দোয়া, কুরআনের বুকমার্ক, শেষ পড়ার স্থান ও তাসবিহ গণনা।\n\n" +
                "আরবি ফন্ট: Amiri (SIL Open Font License)। ধর্মীয় কনটেন্ট প্রকাশের আগে আলেম দিয়ে যাচাই করিয়ে নিন।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Text(
            "© 2026 Abbas Ali — দ্বীন ইসলাম",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
    )
}
