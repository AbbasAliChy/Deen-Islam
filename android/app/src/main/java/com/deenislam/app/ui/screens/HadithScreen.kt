package com.deenislam.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.deenislam.app.data.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable

@Serializable
data class HadithBook(
    val id: String = "",
    val slug: String = "",
    val name_bn: String = "",
    val name_en: String = "",
    val total_hadiths: Int = 0,
)

@Serializable
data class Hadith(
    val id: String = "",
    val book_id: String = "",
    val hadith_number: Int = 0,
    val source_number: String? = null,
    // Number printed in the source edition (e.g. sunnah.com/muslim:8). Older imports do not
    // have this column, so it stays null until the import is re-run (migration 007).
    val canonical_number: String? = null,
    val arabic_text: String = "",
    val bangla_translation: String = "",
    val english_translation: String = "",
    val narrator: String = "",
    val grade: String = "",
)

/**
 * The number a reader finds in a printed edition or on sunnah.com.
 * Falls back to the imported source sequence for rows without [Hadith.canonical_number].
 */
internal fun Hadith.displayNumber(): String =
    canonical_number?.takeIf { it.isNotBlank() }
        ?: source_number?.takeIf { it.isNotBlank() }
        ?: hadith_number.toString()

private const val PAGE_SIZE = 50L

@Composable
fun HadithScreen() {
    var books by remember { mutableStateOf<List<HadithBook>>(emptyList()) }
    var selectedBook by remember { mutableStateOf<HadithBook?>(null) }
    var hadiths by remember { mutableStateOf<List<Hadith>>(emptyList()) }
    // `page` is the page we want, `loadedPage` the last one that actually arrived. Keeping them
    // apart means a failed request can be retried without silently skipping a page.
    var page by remember { mutableStateOf(0L) }
    var loadedPage by remember { mutableIntStateOf(-1) }
    var retryToken by remember { mutableIntStateOf(0) }
    var hasMore by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            books = SupabaseClient.client.from("hadith_books").select {
                order("name_bn", Order.ASCENDING)
            }.decodeList()
            selectedBook = books.firstOrNull { it.slug == "bukhari" } ?: books.firstOrNull()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "হাদিসের বই লোড করা যায়নি: ${e.message}"
        }
    }

    LaunchedEffect(selectedBook, page, retryToken) {
        val book = selectedBook ?: return@LaunchedEffect
        loading = true
        error = null
        try {
            val offset = page * PAGE_SIZE
            val rows = SupabaseClient.client.from("hadiths").select {
                filter { eq("book_id", book.id) }
                // Deterministic order: hadith_number repeats (fractional source numbers such as
                // 402.2 collapse to 402), and unstable ordering makes offset paging skip or
                // duplicate rows — duplicated rows also crash LazyColumn's keyed items.
                order("hadith_number", Order.ASCENDING)
                order("source_number", Order.ASCENDING)
                order("id", Order.ASCENDING)
                range(offset..(offset + PAGE_SIZE - 1))
            }.decodeList<Hadith>()
            hadiths = if (page == 0L) rows else (hadiths + rows).distinctBy { it.id }
            hasMore = rows.size.toLong() >= PAGE_SIZE
            loadedPage = page.toInt()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "হাদিস লোড করা যায়নি: ${e.message}"
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("হাদিস গ্রন্থ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            books.forEach { book ->
                Card(
                    modifier = Modifier.padding(end = 8.dp, top = 8.dp, bottom = 8.dp)
                        .clickable {
                            if (selectedBook?.id != book.id) {
                                selectedBook = book
                                page = 0L
                                loadedPage = -1
                                hadiths = emptyList()
                                hasMore = false
                                error = null
                            }
                        },
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = if (selectedBook?.id == book.id)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(book.name_bn, fontWeight = FontWeight.Bold)
                        Text("${book.total_hadiths} হাদিস", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        selectedBook?.let { book ->
            Text(
                "${book.name_bn} — ${hadiths.size}/${book.total_hadiths}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp)) }

        if (selectedBook?.total_hadiths == 0 && !loading) {
            Text("এই সংগ্রহের হাদিসের পূর্ণ পাঠ এখনো আমদানি করা হয়নি।", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 12.dp))
        }

        LazyColumn(Modifier.weight(1f)) {
            items(hadiths, key = { it.id }) { hadith ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "হাদিস নং ${hadith.displayNumber()}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (hadith.narrator.isNotBlank()) {
                            Text("বর্ণনাকারী: ${hadith.narrator}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (hadith.arabic_text.isNotBlank()) {
                            Text(hadith.arabic_text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                        }
                        if (hadith.bangla_translation.isNotBlank()) {
                            Text(hadith.bangla_translation, modifier = Modifier.padding(top = 8.dp))
                        }
                        if (hadith.english_translation.isNotBlank()) {
                            Text(hadith.english_translation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                        }
                        if (hadith.grade.isNotBlank()) {
                            Text("মান: ${hadith.grade}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
            item {
                when {
                    loading -> Text("লোড হচ্ছে…", modifier = Modifier.padding(16.dp))
                    error != null -> Button(
                        onClick = { retryToken++ },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    ) { Text("আবার চেষ্টা করুন") }
                    hasMore -> Button(
                        onClick = { if (loadedPage == page.toInt()) page += 1 },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    ) { Text("আরও ${PAGE_SIZE.toInt()}টি হাদিস দেখুন") }
                    hadiths.isNotEmpty() -> Text("এই বইয়ের সব হাদিস দেখানো হয়েছে", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
