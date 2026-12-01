package com.deenislam.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deenislam.app.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class HadithBook(val id: String = "", val slug: String = "", val name_bn: String = "", val name_en: String = "", val total_hadiths: Int = 0)

@Serializable
data class Hadith(val id: String = "", val book_id: String = "", val hadith_number: Int = 0, val arabic_text: String = "", val bangla_translation: String = "", val narrator: String = "")

@Composable
fun HadithScreen() {
    var books by remember { mutableStateOf<List<HadithBook>>(emptyList()) }
    var hadiths by remember { mutableStateOf<List<Hadith>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            books = SupabaseClient.client.from("hadith_books").select().decodeList()
            val first = books.firstOrNull()
            if (first != null) {
                hadiths = SupabaseClient.client.from("hadiths").select {
                    filter { eq("book_id", first.id) }
                }.decodeList()
            }
        } catch (e: Exception) {
            error = "হাদিস লোড করা যায়নি: ${e.message}. ডাটা ইমপোর্ট করা বাকি থাকতে পারে।"
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("হাদিস গ্রন্থ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        books.forEach { b ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("${b.name_bn} (${b.name_en}) — ${b.total_hadiths} হাদিস", Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
        LazyColumn {
            items(hadiths) { h ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("হাদিস নং ${h.hadith_number}", fontWeight = FontWeight.Bold)
                        if (h.arabic_text.isNotBlank()) Text(h.arabic_text)
                        if (h.bangla_translation.isNotBlank()) Text(h.bangla_translation, modifier = Modifier.padding(top = 4.dp))
                        if (h.narrator.isNotBlank()) Text("— ${h.narrator}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
