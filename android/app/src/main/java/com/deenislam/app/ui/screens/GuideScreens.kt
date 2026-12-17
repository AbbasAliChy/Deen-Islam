package com.deenislam.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.data.GuideEntry
import com.deenislam.app.data.GuideSection
import com.deenislam.app.data.loadGuide
import kotlinx.coroutines.CancellationException

@Composable
fun NamazShikshaScreen() {
    GuideContentScreen(
        title = "নামাজ শিক্ষা",
        subtitle = "ওজু, নামাজের নিয়ম ও দোয়াসমূহ — অফলাইনে",
        assetName = "namaz_shiksha.json",
    )
}

@Composable
fun IslamicBasicsScreen() {
    GuideContentScreen(
        title = "ইসলামিক মৌলিক শিক্ষা",
        subtitle = "ঈমান, কালিমা, রোজা, যাকাত ও হজ্জ — অফলাইনে",
        assetName = "islamic_basics.json",
    )
}

@Composable
private fun GuideContentScreen(title: String, subtitle: String, assetName: String) {
    val context = LocalContext.current
    var sections by remember { mutableStateOf<List<GuideSection>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(context, assetName, reloadToken) {
        loading = true
        error = null
        try {
            sections = loadGuide(context, assetName)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = "বিষয়বস্তু পড়া যায়নি। আবার চেষ্টা করুন।"
        } finally {
            loading = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (loading) {
            item { Text("লোড হচ্ছে…", style = MaterialTheme.typography.bodyMedium) }
        }
        error?.let { message ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                        Button(onClick = { reloadToken++ }, modifier = Modifier.padding(top = 8.dp)) {
                            Text("আবার চেষ্টা করুন")
                        }
                    }
                }
            }
        }
        items(sections, key = { it.id }) { section ->
            val expanded = expandedId == section.id
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    expandedId = if (expanded) null else section.id
                },
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            section.summary?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            if (expanded) "▲" else "▼",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (expanded) {
                        Spacer(Modifier.height(12.dp))
                        section.entries.forEach { entry ->
                            GuideEntryView(entry)
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }
            }
        }
        item {
            Text(
                "এই বিষয়বস্তু মৌলিক শিক্ষার সংক্ষিপ্তসার। আমলের আগে নির্ভরযোগ্য সূত্র যাচাই করুন।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GuideEntryView(entry: GuideEntry) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        entry.title.takeIf { it.isNotBlank() }?.let {
            Text(
                it,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        entry.arabic?.takeIf { it.isNotBlank() }?.let {
            Text(
                it,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, lineHeight = 40.sp),
            )
        }
        entry.pronunciation?.takeIf { it.isNotBlank() }?.let {
            Text("উচ্চারণ: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        entry.meaning?.takeIf { it.isNotBlank() }?.let {
            Text("অর্থ: $it", style = MaterialTheme.typography.bodyLarge)
        }
        entry.text?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
        entry.steps?.takeIf { it.isNotEmpty() }?.forEachIndexed { index, step ->
            Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
