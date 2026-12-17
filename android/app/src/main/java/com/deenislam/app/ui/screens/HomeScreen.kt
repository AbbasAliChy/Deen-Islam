package com.deenislam.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.deenislam.app.ui.DuasRoute
import com.deenislam.app.ui.IslamicBasicsRoute
import com.deenislam.app.ui.NamazShikshaRoute
import com.deenislam.app.ui.PrayerRoute
import com.deenislam.app.ui.QiblaRoute
import com.deenislam.app.ui.QuranRoute
import com.deenislam.app.ui.TasbihRoute

private data class Feature(val title: String, val subtitle: String, val emoji: String, val route: Any)

@Composable
fun HomeScreen(navController: NavController) {
    val features = listOf(
        Feature("কুরআন", "১১৪ সূরা • বাংলা অনুবাদ", "📖", QuranRoute),
        Feature("নামাজ শিক্ষা", "ওজু • নিয়ম • দোয়া", "🕌", NamazShikshaRoute),
        Feature("নামাজের সময়", "লোকেশন অনুযায়ী সময়", "⏰", PrayerRoute),
        Feature("কিবলা", "কাবার দিক নির্ণয়", "🧭", QiblaRoute),
        Feature("তাসবিহ", "জিকর কাউন্টার", "📿", TasbihRoute),
        Feature("দোয়া ও যিকর", "সকাল • সন্ধ্যা • দৈনন্দিন", "🤲", DuasRoute),
        Feature("ইসলামিক শিক্ষা", "ঈমান • রোজা • যাকাত", "📘", IslamicBasicsRoute),
    )

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("আসসালামু আলাইকুম", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("দ্বীন ইসলাম — আপনার অফলাইন দৈনন্দিন সঙ্গী", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(features) { feature ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate(feature.route) },
                    elevation = CardDefaults.cardElevation(2.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(feature.emoji, style = MaterialTheme.typography.headlineLarge)
                        Text(feature.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(feature.subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
