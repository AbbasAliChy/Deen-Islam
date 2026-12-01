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
data class Dua(val id: String = "", val category: String = "", val title_bn: String = "", val arabic_text: String = "", val bangla_translation: String = "", val reference: String = "")

@Composable
fun DuasScreen() {
    var duas by remember { mutableStateOf<List<Dua>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            duas = SupabaseClient.client.from("duas").select().decodeList()
        } catch (e: Exception) {
            error = "দোয়া লোড করা যায়নি: ${e.message}"
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("দোয়া ও যিকর", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        LazyColumn {
            items(duas) { d ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${d.category} • ${d.title_bn}", fontWeight = FontWeight.Bold)
                        if (d.arabic_text.isNotBlank()) Text(d.arabic_text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
                        if (d.bangla_translation.isNotBlank()) Text(d.bangla_translation, modifier = Modifier.padding(top = 4.dp))
                        if (d.reference.isNotBlank()) Text("সূত্র: ${d.reference}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
