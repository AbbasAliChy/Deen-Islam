package com.deenislam.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DHIKRS = listOf("সুবহানাল্লাহ", "আলহামদুলিল্লাহ", "আল্লাহু আকবার", "লা ইলাহা ইল্লাল্লাহ", "আস্তাগফিরুল্লাহ")

@Composable
fun TasbihScreen() {
    var dhikrIndex by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    val target = 33

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("তাসবিহ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(DHIKRS[dhikrIndex], style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 8.dp))
        Box(
            Modifier.size(220.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).clickable {
                count++; total++
                if (count >= target) { count = 0; dhikrIndex = (dhikrIndex + 1) % DHIKRS.size }
            },
            contentAlignment = Alignment.Center
        ) {
            Text("$count / $target", color = MaterialTheme.colorScheme.onPrimary, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        }
        Text("মোট: $total", modifier = Modifier.padding(top = 12.dp))
        Button(onClick = { count = 0; total = 0 }, modifier = Modifier.padding(top = 8.dp)) { Text("রিসেট") }
        Text("টিপ: বৃত্তে ট্যাপ করুন", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
    }
}
