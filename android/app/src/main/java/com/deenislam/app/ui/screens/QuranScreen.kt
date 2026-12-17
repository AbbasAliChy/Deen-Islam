package com.deenislam.app.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class QuranAyah(
    val number: Int = 0,
    val arabic: String = "",
    val bangla: String = "",
)

@Serializable
data class QuranSurah(
    val id: Int = 0,
    @SerialName("name_ar") val nameAr: String = "",
    @SerialName("name_bn") val nameBn: String = "",
    @SerialName("name_en") val nameEn: String = "",
    @SerialName("meaning_bn") val meaningBn: String = "",
    val revelation: String = "",
    @SerialName("total_ayahs") val totalAyahs: Int = 0,
    val ayahs: List<QuranAyah> = emptyList(),
)

@Serializable
private data class QuranAsset(val surahs: List<QuranSurah> = emptyList())

private val quranJson = Json { ignoreUnknownKeys = true }

private suspend fun loadQuran(context: Context): List<QuranSurah> = withContext(Dispatchers.IO) {
    context.assets.open("quran_bn.json").bufferedReader(Charsets.UTF_8).use { reader ->
        quranJson.decodeFromString<QuranAsset>(reader.readText()).surahs
    }
}

@Composable
fun QuranScreen() {
    val context = LocalContext.current
    var surahs by remember { mutableStateOf<List<QuranSurah>>(emptyList()) }
    var selectedSurahId by remember { mutableStateOf<Int?>(null) }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(context, reloadToken) {
        loading = true
        error = null
        try {
            surahs = loadQuran(context)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = "কুরআনের ডেটা পড়া যায়নি। আবার চেষ্টা করুন।"
        } finally {
            loading = false
        }
    }

    val selectedSurah = remember(surahs, selectedSurahId) { surahs.firstOrNull { it.id == selectedSurahId } }
    val visibleSurahs = remember(surahs, query) {
        val term = query.trim()
        if (term.isEmpty()) surahs
        else surahs.filter { surah ->
            surah.id.toString() == term ||
                surah.nameBn.contains(term, ignoreCase = true) ||
                surah.nameEn.contains(term, ignoreCase = true) ||
                surah.meaningBn.contains(term, ignoreCase = true)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        if (selectedSurah == null) {
            Text(
                "কুরআন — ১১৪ সূরা",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                "আরবি ও বাংলা অনুবাদ — সম্পূর্ণ অফলাইনে",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                singleLine = true,
                label = { Text("সূরার নাম বা নম্বর খুঁজুন") },
            )
        } else {
            TextButton(
                onClick = { selectedSurahId = null },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
            ) { Text("← সূরা তালিকায় ফিরুন") }
            Text(
                "${selectedSurah.id}. ${selectedSurah.nameBn} (${selectedSurah.nameEn})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "${selectedSurah.nameAr} • ${selectedSurah.meaningBn} • ${selectedSurah.revelation} • ${selectedSurah.totalAyahs} আয়াত",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }

        error?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                    Button(onClick = { reloadToken++ }, modifier = Modifier.padding(top = 8.dp)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }
        if (loading) {
            Text("লোড হচ্ছে…", modifier = Modifier.padding(vertical = 8.dp))
        }

        if (selectedSurah == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(visibleSurahs, key = { it.id }) { surah ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedSurahId = surah.id },
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "${surah.id}. ${surah.nameBn} — ${surah.nameEn}",
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "${surah.nameAr} • ${surah.meaningBn} • ${surah.totalAyahs} আয়াত • ${surah.revelation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (!loading && error == null && visibleSurahs.isEmpty()) {
                    item {
                        Text(
                            "এই খোঁজে কোনো সূরা পাওয়া যায়নি।",
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(selectedSurah.ayahs, key = { it.number }) { ayah ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                ayah.arabic,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, lineHeight = 42.sp),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                "(${selectedSurah.id}:${ayah.number}) ${ayah.bangla}",
                                modifier = Modifier.padding(top = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
