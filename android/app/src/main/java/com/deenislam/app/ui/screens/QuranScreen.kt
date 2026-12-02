package com.deenislam.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deenislam.app.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable

@Serializable
data class Surah(
    val id: Int = 0,
    val name_ar: String = "",
    val name_bn: String = "",
    val name_en: String = "",
    val total_ayahs: Int = 0,
)

@Serializable
data class Ayah(
    val id: Long = 0,
    val surah_id: Int = 0,
    val ayah_number: Int = 0,
    val arabic_text: String = "",
    val bangla_translation: String = "",
    val english_translation: String = "",
)

@Composable
fun QuranScreen() {
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var selectedSurah by remember { mutableStateOf<Surah?>(null) }
    var ayahs by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        loading = true
        try {
            surahs = SupabaseClient.client.from("surahs").select {
                order("id", Order.ASCENDING)
            }.decodeList()
        } catch (e: Exception) {
            error = "সূরা তালিকা লোড করা যায়নি: ${e.message}"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(selectedSurah?.id) {
        val surah = selectedSurah ?: return@LaunchedEffect
        loading = true
        error = null
        try {
            ayahs = SupabaseClient.client.from("ayahs").select {
                filter { eq("surah_id", surah.id) }
                order("ayah_number", Order.ASCENDING)
            }.decodeList()
        } catch (e: Exception) {
            error = "আয়াত লোড করা যায়নি: ${e.message}"
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        if (selectedSurah == null) {
            Text("কুরআন — ১১৪ সূরা", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        } else {
            TextButton(onClick = {
                selectedSurah = null
                ayahs = emptyList()
                error = null
            }) { Text("← সূরা তালিকায় ফিরুন") }
            Text(
                "${selectedSurah?.name_bn} (${selectedSurah?.name_en})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text("${selectedSurah?.name_ar} • ${selectedSurah?.total_ayahs} আয়াত", style = MaterialTheme.typography.bodySmall)
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp)) }
        if (loading) Text("লোড হচ্ছে…", modifier = Modifier.padding(vertical = 8.dp))

        if (selectedSurah == null) {
            LazyColumn {
                items(surahs, key = { it.id }) { surah ->
                    Card(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            .clickable { selectedSurah = surah },
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${surah.id}. ${surah.name_bn} — ${surah.name_en}", fontWeight = FontWeight.Bold)
                            Text("${surah.name_ar} • ${surah.total_ayahs} আয়াত", style = MaterialTheme.typography.bodySmall)
                            Text("পড়ুন →", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        } else {
            LazyColumn {
                items(ayahs, key = { it.id }) { ayah ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                ayah.arabic_text,
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text("(${ayah.ayah_number}) ${ayah.bangla_translation}", modifier = Modifier.padding(top = 8.dp))
                            if (ayah.english_translation.isNotBlank()) {
                                Text(ayah.english_translation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
