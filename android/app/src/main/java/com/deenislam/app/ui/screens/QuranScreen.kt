package com.deenislam.app.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.ui.components.ArabicPanel
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.AmiriFamily
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldSoft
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
            ScreenHero(
                title = "কুরআন",
                subtitle = "আরবি ও বাংলা অনুবাদ — সম্পূর্ণ অফলাইনে",
                arabic = "القرآن الكريم",
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("১১৪ সূরা", GoldSoft, EmeraldDeep)
                    Pill("৬,২৩৬ আয়াত", Color.White.copy(alpha = 0.16f), Color.White)
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("সূরার নাম বা নম্বর খুঁজুন") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
            )
        } else {
            TextButton(
                onClick = { selectedSurahId = null },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 6.dp),
            ) { Text("← সূরা তালিকায় ফিরুন") }
            ScreenHero(
                title = "${selectedSurah.id}. ${selectedSurah.nameBn}",
                subtitle = "${selectedSurah.nameEn} • ${selectedSurah.meaningBn}",
                arabic = selectedSurah.nameAr,
            ) {
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(selectedSurah.revelation, GoldSoft, EmeraldDeep)
                    Pill("${selectedSurah.totalAyahs} আয়াত", Color.White.copy(alpha = 0.16f), Color.White)
                }
            }
        }

        error?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                    Button(onClick = { reloadToken++ }, modifier = Modifier.padding(top = 8.dp)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }
        if (loading) {
            Text(
                "লোড হচ্ছে…",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }

        if (selectedSurah == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visibleSurahs, key = { it.id }) { surah ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedSurahId = surah.id },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(GoldSoft, RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${surah.id}",
                                    color = EmeraldDeep,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "${surah.nameBn} — ${surah.nameEn}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "${surah.meaningBn} • ${surah.totalAyahs} আয়াত • ${surah.revelation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                surah.nameAr,
                                fontFamily = AmiriFamily,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.primary,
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
                contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(selectedSurah.ayahs, key = { it.number }) { ayah ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(GoldSoft, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "${ayah.number}",
                                        color = EmeraldDeep,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                ArabicPanel(text = ayah.arabic, modifier = Modifier.weight(1f))
                            }
                            Text(
                                "(${selectedSurah.id}:${ayah.number})",
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(top = 10.dp),
                            )
                            Text(
                                ayah.bangla,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
