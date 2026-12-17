package com.deenislam.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.deenislam.app.ui.DuasRoute
import com.deenislam.app.ui.IslamicBasicsRoute
import com.deenislam.app.ui.NamazShikshaRoute
import com.deenislam.app.ui.PrayerRoute
import com.deenislam.app.ui.QiblaRoute
import com.deenislam.app.ui.TasbihRoute
import com.deenislam.app.ui.components.IconTile
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent

private data class MoreItem(val label: String, val emoji: String, val accent: Color, val route: Any)

@Composable
fun SettingsScreen(navController: NavController) {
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
            subtitle = "Deen Islam v1.1.0 • অফলাইন সংস্করণ",
        )

        Text(
            "আরও ফিচার",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp),
        )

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
                            .clickable { navController.navigate(item.route) }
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
                        "কুরআন, দোয়া, নামাজ শিক্ষা ও ইসলামিক মৌলিক শিক্ষা অ্যাপের ভেতরেই সংরক্ষিত আছে — ইন্টারনেট ছাড়াই পড়া যায়। ইন্টারনেট শুধু নামাজের সময় আনার জন্য ব্যবহৃত হয়।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        Text(
            "© 2026 Abbas Ali — দ্বীন ইসলাম",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        )
    }
}
