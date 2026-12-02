package com.deenislam.app.ui.screens

import android.util.Log
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable

@Serializable
data class Dua(
    val id: String = "",
    val category: String = "",
    val title_bn: String = "",
    val title_en: String? = null,
    val arabic_text: String? = null,
    val bangla_translation: String? = null,
    val transliteration: String? = null,
    val english_translation: String? = null,
    val reference: String? = null,
    val source_number: String? = null,
)

private suspend fun fetchDuas(): List<Dua> =
    SupabaseClient.client.from("duas").select {
        order("category", Order.ASCENDING)
        order("source_number", Order.ASCENDING)
    }.decodeList<Dua>()

@Composable
fun DuasScreen() {
    var duas by remember { mutableStateOf<List<Dua>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadToken) {
        loading = true
        error = null
        try {
            duas = fetchDuas()
        } catch (exception: Exception) {
            Log.e("DuasScreen", "Failed to load dua page", exception)
            error = "দোয়া লোড করা যায়নি। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।"
        } finally {
            loading = false
        }
    }

    val categories = remember(duas) { duas.map { it.category }.distinct().sorted() }
    val visibleDuas = remember(duas, query, selectedCategory) {
        duas.filter { dua ->
            val matchesCategory = selectedCategory == null || dua.category == selectedCategory
            val term = query.trim()
            val matchesQuery = term.isEmpty() || listOfNotNull(
                dua.category,
                dua.title_bn,
                dua.title_en,
                dua.arabic_text,
                dua.transliteration,
                dua.bangla_translation,
                dua.english_translation,
                dua.reference,
                dua.source_number,
            ).any { it.contains(term, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("দোয়া ও যিকির", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("হিসনুল মুসলিম • ২৭৪টি পাঠ ও নোট", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (loading) CircularProgressIndicator()
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                "এই উৎসে বাংলা অনুবাদ বা উচ্চারণ-লিপ্যন্তর নেই। আরবি পাঠ ও ইংরেজি অর্থ দেখুন।",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("দোয়া, বিষয় বা সূত্র খুঁজুন") },
        )

        if (categories.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("সব") },
                )
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = if (selectedCategory == category) null else category },
                        label = { Text(category) },
                    )
                }
            }
        }

        error?.let { message ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                    Button(onClick = { reloadToken++ }, modifier = Modifier.padding(top = 8.dp)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }

        Text(
            if (loading && duas.isEmpty()) "দোয়া আনা হচ্ছে…" else "${visibleDuas.size}টি দেখানো হচ্ছে",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (!loading && duas.isEmpty() && error == null) {
            Text("এখন কোনো দোয়া পাওয়া যায়নি। একটু পরে আবার চেষ্টা করুন।")
        } else if (!loading && visibleDuas.isEmpty() && error == null) {
            Text("এই খোঁজে কোনো ফল পাওয়া যায়নি। অন্য শব্দ দিয়ে চেষ্টা করুন।")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(visibleDuas, key = { it.id }) { dua ->
                DuaCard(dua)
            }

        }
    }
}

@Composable
private fun DuaCard(dua: Dua) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(dua.category, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(dua.title_bn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            dua.title_en?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            val arabic = dua.arabic_text?.takeIf { it.isNotBlank() }
            if (arabic != null) {
                Text(
                    arabic,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp, lineHeight = 42.sp),
                )
            } else {
                Text("ব্যাখ্যামূলক নোট — আরবি পাঠ নেই", style = MaterialTheme.typography.labelMedium)
            }

            dua.transliteration?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            dua.bangla_translation?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyLarge)
            }
            dua.english_translation?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            val source = listOfNotNull(
                dua.source_number?.takeIf { it.isNotBlank() }?.let { "নং $it" },
                dua.reference?.takeIf { it.isNotBlank() },
            ).joinToString(" • ")
            if (source.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text("সূত্র: $source", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
