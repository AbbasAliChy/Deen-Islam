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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.data.LastRead
import com.deenislam.app.data.parseQuranBookmark
import com.deenislam.app.data.quranBookmarkKey
import com.deenislam.app.data.toBengaliDigits
import com.deenislam.app.ui.components.ArabicPanel
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.components.shareText
import com.deenislam.app.ui.theme.AmiriFamily
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldSoft
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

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

private const val MAX_SEARCH_RESULTS = 100

private data class AyahMatch(val surah: QuranSurah, val ayah: QuranAyah)

private suspend fun loadQuran(context: Context): List<QuranSurah> = withContext(Dispatchers.IO) {
    context.assets.open("quran_bn.json").bufferedReader(Charsets.UTF_8).use { reader ->
        quranJson.decodeFromString<QuranAsset>(reader.readText()).surahs
    }
}

private fun ayahShareText(surah: QuranSurah, ayah: QuranAyah): String = buildString {
    append("সূরা ${surah.nameBn} (${surah.id}:${ayah.number})\n\n")
    append(ayah.arabic).append("\n\n")
    append(ayah.bangla).append("\n\n— দ্বীন ইসলাম অ্যাপ")
}

@Composable
fun QuranScreen() {
    val context = LocalContext.current
    var surahs by remember { mutableStateOf<List<QuranSurah>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var selectedSurahId by rememberSaveable { mutableIntStateOf(0) }
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var pendingScrollAyah by remember { mutableStateOf<Int?>(null) }
    var bookmarks by remember { mutableStateOf(AppPreferences.quranBookmarks(context)) }
    var lastRead by remember { mutableStateOf(AppPreferences.lastRead(context)) }
    var fontScale by rememberSaveable { mutableFloatStateOf(AppPreferences.quranFontScale(context)) }
    var surahMatches by remember { mutableStateOf<List<QuranSurah>>(emptyList()) }
    var ayahMatches by remember { mutableStateOf<List<AyahMatch>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }

    LaunchedEffect(context, reloadToken) {
        loading = true
        error = null
        try {
            surahs = loadQuran(context)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            error = "কুরআনের ডেটা পড়া যায়নি। আবার চেষ্টা করুন।"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(surahs, query) {
        val term = query.trim()
        if (term.isEmpty() || surahs.isEmpty()) {
            surahMatches = emptyList()
            ayahMatches = emptyList()
            searching = false
            return@LaunchedEffect
        }
        searching = true
        delay(250)
        val result = withContext(Dispatchers.Default) {
            val numberTerm = term.toIntOrNull()
            val matchedSurahs = surahs.filter { surah ->
                (numberTerm != null && surah.id == numberTerm) ||
                    surah.nameBn.contains(term, ignoreCase = true) ||
                    surah.nameEn.contains(term, ignoreCase = true) ||
                    surah.meaningBn.contains(term, ignoreCase = true)
            }
            val matchedAyahs = ArrayList<AyahMatch>()
            for (surah in surahs) {
                for (ayah in surah.ayahs) {
                    if (ayah.bangla.contains(term, ignoreCase = true) || ayah.arabic.contains(term)) {
                        matchedAyahs.add(AyahMatch(surah, ayah))
                        if (matchedAyahs.size >= MAX_SEARCH_RESULTS) break
                    }
                }
                if (matchedAyahs.size >= MAX_SEARCH_RESULTS) break
            }
            matchedSurahs to matchedAyahs
        }
        surahMatches = result.first
        ayahMatches = result.second
        searching = false
    }

    val selectedSurah = remember(surahs, selectedSurahId) { surahs.firstOrNull { it.id == selectedSurahId } }

    fun openSurah(surahId: Int, ayahNumber: Int? = null) {
        pendingScrollAyah = ayahNumber
        selectedSurahId = surahId
        showBookmarks = false
        query = ""
    }

    fun toggleBookmark(surahId: Int, ayahNumber: Int) {
        AppPreferences.toggleQuranBookmark(context, quranBookmarkKey(surahId, ayahNumber))
        bookmarks = AppPreferences.quranBookmarks(context)
    }

    fun updateFontScale(delta: Float) {
        val newScale = (((fontScale + delta) * 100).roundToInt() / 100f)
            .coerceIn(AppPreferences.MIN_QURAN_FONT_SCALE, AppPreferences.MAX_QURAN_FONT_SCALE)
        fontScale = newScale
        AppPreferences.setQuranFontScale(context, newScale)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        when {
            selectedSurah != null -> {
                SurahDetailView(
                    surah = selectedSurah,
                    bookmarks = bookmarks,
                    fontScale = fontScale,
                    pendingAyah = pendingScrollAyah,
                    onScrollHandled = { pendingScrollAyah = null },
                    onBack = { selectedSurahId = 0 },
                    onToggleBookmark = { ayah -> toggleBookmark(selectedSurah.id, ayah.number) },
                    onShare = { ayah -> shareText(context, ayahShareText(selectedSurah, ayah)) },
                    onFontScaleChange = { delta -> updateFontScale(delta) },
                    onLastRead = { ayahNumber ->
                        lastRead = LastRead(selectedSurah.id, ayahNumber)
                        AppPreferences.saveLastRead(context, selectedSurah.id, ayahNumber)
                    },
                )
            }
            showBookmarks -> {
                BookmarksView(
                    surahs = surahs,
                    bookmarks = bookmarks,
                    onBack = { showBookmarks = false },
                    onOpen = { surahId, ayah -> openSurah(surahId, ayah) },
                    onToggleBookmark = { surahId, ayahNumber -> toggleBookmark(surahId, ayahNumber) },
                    onShare = { surah, ayah -> shareText(context, ayahShareText(surah, ayah)) },
                )
            }
            else -> {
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
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "খোঁজ মুছুন")
                            }
                        }
                    },
                    placeholder = { Text("সূরার নাম, নম্বর বা বাংলা অর্থ খুঁজুন") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )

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
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(
                            "কুরআন লোড হচ্ছে…",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                val searchTerm = query.trim()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (searchTerm.isEmpty()) {
                        lastRead?.let { saved ->
                            val surah = surahs.firstOrNull { it.id == saved.surahId }
                            if (surah != null) {
                                item(key = "continue") {
                                    ContinueReadingCard(
                                        surah = surah,
                                        lastRead = saved,
                                        onClick = { openSurah(surah.id, saved.ayahNumber) },
                                    )
                                }
                            }
                        }
                        if (bookmarks.isNotEmpty()) {
                            item(key = "bookmarks-entry") {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            onClickLabel = "বুকমার্ক করা আয়াত দেখুন",
                                            role = Role.Button,
                                        ) { showBookmarks = true },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                        )
                                        Text(
                                            "বুকমার্ক করা আয়াত",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            "${toBengaliDigits(bookmarks.size.toString())}টি",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text("›", color = GoldAccent, style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                            }
                        }
                        items(surahs, key = { it.id }) { surah ->
                            SurahCard(surah = surah, onClick = { openSurah(surah.id) })
                        }
                    } else if (searching) {
                        item(key = "searching") {
                            Text(
                                "খোঁজা হচ্ছে…",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                    } else {
                        if (surahMatches.isEmpty() && ayahMatches.isEmpty()) {
                            item(key = "no-results") {
                                Text(
                                    "এই খোঁজে কোনো সূরা বা আয়াত পাওয়া যায়নি। অন্য শব্দ দিয়ে চেষ্টা করুন।",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 12.dp),
                                )
                            }
                        }
                        if (surahMatches.isNotEmpty()) {
                            item(key = "surah-header") {
                                Text(
                                    "সূরা (${toBengaliDigits(surahMatches.size.toString())}টি)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            items(surahMatches, key = { "s-${it.id}" }) { surah ->
                                SurahCard(surah = surah, onClick = { openSurah(surah.id) })
                            }
                        }
                        if (ayahMatches.isNotEmpty()) {
                            item(key = "ayah-header") {
                                Text(
                                    "আয়াত (${toBengaliDigits(ayahMatches.size.toString())}টি${if (ayahMatches.size >= MAX_SEARCH_RESULTS) " পর্যন্ত" else ""})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            items(ayahMatches, key = { "a-${it.surah.id}-${it.ayah.number}" }) { match ->
                                AyahMatchCard(
                                    match = match,
                                    onClick = { openSurah(match.surah.id, match.ayah.number) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahCard(surah: QuranSurah, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(
            onClickLabel = "${surah.nameBn} খুলুন",
            role = Role.Button,
            onClick = onClick,
        ),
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
                    toBengaliDigits(surah.id.toString()),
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
                    "${surah.meaningBn} • ${toBengaliDigits(surah.totalAyahs.toString())} আয়াত • ${surah.revelation}",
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

@Composable
private fun ContinueReadingCard(surah: QuranSurah, lastRead: LastRead, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(
            onClickLabel = "পড়া চালিয়ে যান",
            role = Role.Button,
            onClick = onClick,
        ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("📖", style = MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "পড়া চালিয়ে যান",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
                Text(
                    "${surah.nameBn} • আয়াত ${toBengaliDigits(lastRead.ayahNumber.toString())}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(
                "→",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun AyahMatchCard(match: AyahMatch, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(
            onClickLabel = "আয়াত খুলুন",
            role = Role.Button,
            onClick = onClick,
        ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "${match.surah.nameBn} • ${toBengaliDigits(match.surah.id.toString())}:${toBengaliDigits(match.ayah.number.toString())}",
                style = MaterialTheme.typography.labelLarge,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
            )
            if (match.ayah.arabic.isNotBlank()) {
                Text(
                    match.ayah.arabic,
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = AmiriFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                match.ayah.bangla,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SurahDetailView(
    surah: QuranSurah,
    bookmarks: Set<String>,
    fontScale: Float,
    pendingAyah: Int?,
    onScrollHandled: () -> Unit,
    onBack: () -> Unit,
    onToggleBookmark: (QuranAyah) -> Unit,
    onShare: (QuranAyah) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onLastRead: (Int) -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(surah.id, pendingAyah) {
        val target = pendingAyah?.let { ayah -> surah.ayahs.indexOfFirst { it.number == ayah } } ?: -1
        if (target >= 0) {
            listState.scrollToItem(target)
            onScrollHandled()
        }
    }

    LaunchedEffect(surah.id, listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            surah.ayahs.getOrNull(index)?.let { onLastRead(it.number) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        TextButton(
            onClick = onBack,
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 6.dp),
        ) { Text("← সূরা তালিকায় ফিরুন") }
        ScreenHero(
            title = "${toBengaliDigits(surah.id.toString())}. ${surah.nameBn}",
            subtitle = "${surah.nameEn} • ${surah.meaningBn}",
            arabic = surah.nameAr,
        ) {
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(surah.revelation, GoldSoft, EmeraldDeep)
                Pill(
                    "${toBengaliDigits(surah.totalAyahs.toString())} আয়াত",
                    Color.White.copy(alpha = 0.16f),
                    Color.White,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                "লেখার আকার",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { onFontScaleChange(-0.1f) }) { Text("অ−") }
            Text(
                toBengaliDigits(((fontScale * 100).roundToInt()).toString()) + "%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { onFontScaleChange(0.1f) }) { Text("অ+") }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(surah.ayahs, key = { _, ayah -> ayah.number }) { _, ayah ->
                AyahCard(
                    surah = surah,
                    ayah = ayah,
                    bookmarked = bookmarks.contains(quranBookmarkKey(surah.id, ayah.number)),
                    fontScale = fontScale,
                    onToggleBookmark = { onToggleBookmark(ayah) },
                    onShare = { onShare(ayah) },
                )
            }
        }
    }
}

@Composable
private fun BookmarksView(
    surahs: List<QuranSurah>,
    bookmarks: Set<String>,
    onBack: () -> Unit,
    onOpen: (surahId: Int, ayahNumber: Int) -> Unit,
    onToggleBookmark: (surahId: Int, ayahNumber: Int) -> Unit,
    onShare: (QuranSurah, QuranAyah) -> Unit,
) {
    val entries = remember(surahs, bookmarks) {
        bookmarks.mapNotNull { key -> parseQuranBookmark(key) }
            .mapNotNull { saved ->
                val surah = surahs.firstOrNull { it.id == saved.surahId } ?: return@mapNotNull null
                val ayah = surah.ayahs.firstOrNull { it.number == saved.ayahNumber } ?: return@mapNotNull null
                AyahMatch(surah, ayah)
            }
            .sortedWith(compareBy({ it.surah.id }, { it.ayah.number }))
    }

    Column(Modifier.fillMaxSize()) {
        TextButton(
            onClick = onBack,
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 6.dp),
        ) { Text("← সূরা তালিকায় ফিরুন") }
        Text(
            "বুকমার্ক করা আয়াত",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            "${toBengaliDigits(entries.size.toString())}টি আয়াত সংরক্ষিত আছে",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        if (entries.isEmpty()) {
            Text(
                "এখনো কোনো আয়াত বুকমার্ক করা হয়নি। আয়াতের পাশের ★ চিহ্নে ট্যাপ করে বুকমার্ক করুন।",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(entries, key = { "${it.surah.id}:${it.ayah.number}" }) { match ->
                    AyahCard(
                        surah = match.surah,
                        ayah = match.ayah,
                        bookmarked = true,
                        fontScale = 1f,
                        onToggleBookmark = { onToggleBookmark(match.surah.id, match.ayah.number) },
                        onShare = { onShare(match.surah, match.ayah) },
                        onClick = { onOpen(match.surah.id, match.ayah.number) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    surah: QuranSurah,
    ayah: QuranAyah,
    bookmarked: Boolean,
    fontScale: Float,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onClick: (() -> Unit)? = null,
) {
    val cardModifier = if (onClick != null) {
        Modifier.fillMaxWidth().clickable(
            onClickLabel = "আয়াত খুলুন",
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier.fillMaxWidth()
    }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(GoldSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        toBengaliDigits(ayah.number.toString()),
                        color = EmeraldDeep,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Text(
                    "${surah.nameBn} • ${toBengaliDigits(surah.id.toString())}:${toBengaliDigits(ayah.number.toString())}",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onShare) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "আয়াত শেয়ার করুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = if (bookmarked) "বুকমার্ক সরান" else "বুকমার্ক করুন",
                        tint = if (bookmarked) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ArabicPanel(
                    text = ayah.arabic,
                    fontSize = (26 * fontScale).roundToInt(),
                    lineHeight = (44 * fontScale).roundToInt(),
                )
                Text(
                    ayah.bangla,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = (16 * fontScale).sp,
                        lineHeight = (24 * fontScale).sp,
                    ),
                )
            }
        }
    }
}
