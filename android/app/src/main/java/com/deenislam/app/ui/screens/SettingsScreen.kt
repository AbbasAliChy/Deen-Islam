package com.deenislam.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.deenislam.app.BuildConfig
import com.deenislam.app.ui.DuasRoute
import com.deenislam.app.ui.HadithRoute
import com.deenislam.app.ui.QiblaRoute
import com.deenislam.app.ui.TasbihRoute

@Composable
fun SettingsScreen(navController: NavController) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("সেটিংস ও আরও", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Deen Islam v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
        Text("Supabase: eprpctflkquwapchlsnr", style = MaterialTheme.typography.bodySmall)
        Button(onClick = { navController.navigate(HadithRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) { Text("📚 হাদিস") }
        Button(onClick = { navController.navigate(QiblaRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("🧭 কিবলা কম্পাস") }
        Button(onClick = { navController.navigate(TasbihRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("📿 তাসবিহ") }
        Button(onClick = { navController.navigate(DuasRoute) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("🤲 দোয়া ও যিকর") }
        Text("© 2026 Abbas Ali — দ্বীন ইসলাম", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 24.dp))
    }
}
