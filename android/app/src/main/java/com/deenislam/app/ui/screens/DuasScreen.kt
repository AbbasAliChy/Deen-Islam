package com.deenislam.app.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.toBengaliDigits
import com.deenislam.app.ui.components.ArabicPanel
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.components.shareText
import com.deenislam.app.ui.theme.GoldAccent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class Dua(
    val id: String = "",
    val category: String = "",
    val title_bn: String = "",
    val chapter: String? = null,
    val tags: String? = null,
    val arabic_text: String? = null,
    val bangla_translation: String? = null,
    val transliteration: String? = null,
    val reference: String? = null,
)

private val duaJson = Json { ignoreUnknownKeys = true }

private suspend fun fetchDuas(context: Context): List<Dua> = withContext(Dispatchers.IO) {
    context.assets.open("duas_bn.json").bufferedReader(Charsets.UTF_8).use { reader ->
        duaJson.decodeFromString<List<Dua>>(reader.readText())
    }
}

/** Treats scraper placeholder values such as "None" as missing content. */
private fun String?.cleanValue(): String? = this?.trim()?.takeIf {
    it.isNotEmpty() && !it.equals("None", ignoreCase = true) && !it.equals("null", ignoreCase = true)
}

private fun duaShareText(dua: Dua): String = buildString {
    append(dua.title_bn).append("\n")
    dua.arabic_text.cleanValue()?.let { append("\n").append(it).append("\n") }
    dua.transliteration.cleanValue()?.let { append("\nউচ্চারণ: ").append(it).append("\n") }
    dua.bangla_translation.cleanValue()?.let { append("\n").append(it).append("\n") }
    dua.reference.cleanValue()?.let { append("\nসূত্র: ").append(it).append("\n") }
    append("\n— দ্বীন ইসলাম অ্যাপ")
}

@Composable
fun DuasScreen() {
    val context = LocalContext.current
    var duas by remember { mutableStateOf<List<Dua>>(emptyList()) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(AppPreferences.duaFavorites(context)) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(context, reloadToken) {
        loading = true
        error = null
        try {
            duas = fetchDuas(context)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("DuasScreen", "Failed to load dua asset", exception)
            error = "দোয়ার তালিকা পড়া যায়নি। আবার চেষ্টা করুন।"
        } finally {
            loading = false
        }
    }

    fun toggleFavorite(id: String) {
        AppPreferences.toggleDuaFavorite(context, id)
        favorites = AppPreferences.duaFavorites(context)
    }

    val categories = remember(duas) { duas.map { it.category }.distinct().sorted() }
    val visibleDuas = remember(duas, query, selectedCategory, favoritesOnly, favorites) {
        duas.filter { dua ->
            val matchesFilter = if (favoritesOnly) {
                favorites.contains(dua.id)
            } else {
                selectedCategory == null || dua.category == selectedCategory
            }
            val term = query.trim()
            val matchesQuery = term.isEmpty() || listOfNotNull(
                dua.category,
                dua.title_bn,
                dua.chapter,
                dua.tags,
                dua.arabic_text,
                dua.transliteration.cleanValue(),
                dua.bangla_translation,
                dua.reference,
            ).any { it.contains(term, ignoreCase = true) }
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ScreenHero(
            title = "দোয়া ও যিকির",
            subtitle = "${toBengaliDigits(duas.size.toString())}টি দোয়া ও যিকির • অফলাইনে সংরক্ষিত",
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("সকাল • সন্ধ্যা", Color.White.copy(alpha = 0.16f), Color.White)
                Pill("দৈনন্দিন", Color.White.copy(alpha = 0.16f), Color.White)
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("দোয়া, বিষয় বা সূত্র খুঁজুন") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        NoteCard("দোয়ার তথ্য DeenOne Dua API ডেটাসেট থেকে নেওয়া; কিছু পাঠে বাংলা অর্থ বা উচ্চারণ নেই। প্রতিটি পাঠের সূত্র মিলিয়ে দেখুন।")

        if (categories.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null && !favoritesOnly,
                    onClick = {
                        selectedCategory = null
                        favoritesOnly = false
                    },
                    label = { Text("সব") },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                FilterChip(
                    selected = favoritesOnly,
                    onClick = {
                        favoritesOnly = !favoritesOnly
                        selectedCategory = null
                    },
                    label = {
                        Text(
                            if (favorites.isEmpty()) "প্রিয়"
                            else "প্রিয় (${toBengaliDigits(favorites.size.toString())})",
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (favoritesOnly) MaterialTheme.colorScheme.onSecondaryContainer else GoldAccent,
                        )
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                categories.forEach { category ->
                    FilterChip(
                        selected = !favoritesOnly && selectedCategory == category,
                        onClick = {
                            favoritesOnly = false
                            selectedCategory = if (selectedCategory == category) null else category
                        },
                        label = { Text(category) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                if (loading && duas.isEmpty()) "দোয়া আনা হচ্ছে…"
                else "${toBengaliDigits(visibleDuas.size.toString())}টি দেখানো হচ্ছে",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (loading) CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
        }

        error?.let { message ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                    Button(onClick = { reloadToken++ }, modifier = Modifier.padding(top = 8.dp)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }

        if (!loading && duas.isEmpty() && error == null) {
            Text("এখন কোনো দোয়া পাওয়া যায়নি। একটু পরে আবার চেষ্টা করুন।")
        } else if (!loading && visibleDuas.isEmpty() && error == null) {
            Text(
                if (favoritesOnly && query.isBlank()) "এখনো কোনো দোয়া প্রিয় তালিকায় যোগ করা হয়নি। দোয়ার পাশের ★ চিহ্নে ট্যাপ করুন।"
                else "এই খোঁজে কোনো ফল পাওয়া যায়নি। অন্য শব্দ দিয়ে চেষ্টা করুন।",
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(visibleDuas, key = { it.id }) { dua ->
                DuaCard(
                    dua = dua,
                    favorite = favorites.contains(dua.id),
                    onToggleFavorite = { toggleFavorite(dua.id) },
                    onShare = { shareText(context, duaShareText(dua)) },
                )
            }
        }
    }
}

@Composable
private fun DuaCard(
    dua: Dua,
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Pill(
                    text = dua.category,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    dua.title_bn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                )
                IconButton(onClick = onShare) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "দোয়া শেয়ার করুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = if (favorite) "প্রিয় তালিকা থেকে সরান" else "প্রিয় তালিকায় যোগ করুন",
                        tint = if (favorite) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    )
                }
            }
            SelectionContainer {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val arabic = dua.arabic_text.cleanValue()
                    if (arabic != null) {
                        ArabicPanel(text = arabic, fontSize = 27, lineHeight = 46)
                    } else {
                        Text(
                            "ব্যাখ্যামূলক নোট — আরবি পাঠ নেই",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    dua.transliteration.cleanValue()?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    val translation = dua.bangla_translation.cleanValue()
                    if (translation != null) {
                        Text(translation, style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Text(
                            "এই পাঠের বাংলা অর্থ সংযুক্ত নেই।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val source = dua.reference.cleanValue()
                    Text(
                        source?.let { "✦ সূত্র: $it" } ?: "✦ এই পাঠে সূত্র উল্লেখ নেই।",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                    )
                }
            }
        }
    }
}
