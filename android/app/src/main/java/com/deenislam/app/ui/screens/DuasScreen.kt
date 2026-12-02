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
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable

@Serializable
data class Dua(
    val id: String = "",
    val category: String = "",
    val title_bn: String = "",
    val title_en: String = "",
    val arabic_text: String = "",
    val bangla_translation: String? = null,
    val english_translation: String? = null,
    val reference: String = "",
)

@Composable
fun DuasScreen() {
    var duas by remember { mutableStateOf<List<Dua>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            duas = SupabaseClient.client.from("duas").select {
                order("category", Order.ASCENDING)
            }.decodeList()
        } catch (e: Exception) {
            error = "দোয়া লোড করা যায়নি: ${e.message}"
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("দোয়া ও যিকর", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("হিসনুল মুসলিম • ২৭৪টি দোয়া ও নোট", style = MaterialTheme.typography.bodySmall)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        LazyColumn {
            items(duas, key = { it.id }) { dua ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${dua.category} • ${dua.title_bn}", fontWeight = FontWeight.Bold)
                        if (dua.arabic_text.isNotBlank()) {
                            Text(dua.arabic_text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                        } else {
                            Text("ব্যাখ্যামূলক নোট", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
                        }
                        dua.bangla_translation?.takeIf { it.isNotBlank() }?.let {
                            Text(it, modifier = Modifier.padding(top = 8.dp))
                        }
                        dua.english_translation?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                        }
                        if (dua.reference.isNotBlank()) {
                            Text("সূত্র: ${dua.reference}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
