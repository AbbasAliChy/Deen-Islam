package com.deenislam.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.deenislam.app.ui.QuranRoute
import com.deenislam.app.ui.TasbihRoute
import com.deenislam.app.ui.components.FeatureCard
import com.deenislam.app.ui.components.OrnamentDivider
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldPrimary
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldLight

private data class Feature(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accent: Color,
    val route: Any,
)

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
            ScreenHero(
                title = "আসসালামু আলাইকুম",
                subtitle = "দ্বীন ইসলাম — আপনার অফলাইন দৈনন্দিন সঙ্গী",
                arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            ) {
                Row(
                    modifier = Modifier.padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Pill("অফলাইন সংস্করণ", GoldLight, EmeraldDeep)
                    Pill("কুরআন • দোয়া • নামাজ", Color.White.copy(alpha = 0.16f), Color.White)
                }
            }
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
            OrnamentDivider(Modifier.padding(vertical = 8.dp))
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                "সব কনটেন্ট অ্যাপের ভেতরে সংরক্ষিত। নামাজের সময় ছাড়া কোনো ইন্টারনেট লাগে না।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            )
        }
    }
}
