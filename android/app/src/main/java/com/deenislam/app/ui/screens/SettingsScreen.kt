package com.deenislam.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import com.deenislam.app.ui.TasbihRoute

@Composable
fun SettingsScreen(navController: NavController) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        Text("সেটিংস ও আরও", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Deen Islam v1.1.0 • অফলাইন সংস্করণ", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        Text(
            "কুরআন, দোয়া, নামাজ শিক্ষা ও ইসলামিক মৌলিক শিক্ষা অ্যাপের ভেতরেই সংরক্ষিত আছে — ইন্টারনেট ছাড়াই পড়া যায়। ইন্টারনেট শুধু নামাজের সময় আনার জন্য ব্যবহৃত হয়।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )
        Button(onClick = { navController.navigate(NamazShikshaRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("🕌 নামাজ শিক্ষা") }
        Button(onClick = { navController.navigate(IslamicBasicsRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("📘 ইসলামিক মৌলিক শিক্ষা") }
        Button(onClick = { navController.navigate(PrayerRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("⏰ নামাজের সময়") }
        Button(onClick = { navController.navigate(QiblaRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("🧭 কিবলা কম্পাস") }
        Button(onClick = { navController.navigate(TasbihRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("📿 তাসবিহ") }
        Button(onClick = { navController.navigate(DuasRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("🤲 দোয়া ও যিকর") }
        Text(
            "© 2026 Abbas Ali — দ্বীন ইসলাম",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 24.dp),
        )
    }
}
