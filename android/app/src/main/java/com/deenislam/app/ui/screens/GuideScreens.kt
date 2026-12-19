package com.deenislam.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deenislam.app.data.GuideEntry
import com.deenislam.app.data.GuideSection
import com.deenislam.app.data.loadGuide
import com.deenislam.app.ui.components.ArabicPanel
import com.deenislam.app.ui.components.NoteCard
import com.deenislam.app.ui.components.Pill
import com.deenislam.app.ui.components.ScreenHero
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldSoft
import kotlinx.coroutines.CancellationException

@Composable
fun NamazShikshaScreen() {
    GuideContentScreen(
        title = "নামাজ শিক্ষা",
        subtitle = "ওজু, নামাজের নিয়ম ও দোয়াসমূহ — অফলাইনে",
        arabic = "الصلاة",
        assetName = "namaz_shiksha.json",
    )
}

@Composable
fun IslamicBasicsScreen() {
    GuideContentScreen(
        title = "ইসলামিক মৌলিক শিক্ষা",
        subtitle = "ঈমান, কালিমা, রোজা, যাকাত ও হজ্জ — অফলাইনে",
        arabic = "الإسلام",
        assetName = "islamic_basics.json",
    )
}

@Composable
private fun GuideContentScreen(title: String, subtitle: String, arabic: String, assetName: String) {
    val context = LocalContext.current
    var sections by remember { mutableStateOf<List<GuideSection>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(context, assetName, reloadToken) {
        loading = true
        error = null
        try {
            sections = loadGuide(context, assetName)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            error = "বিষয়বস্তু পড়া যায়নি। আবার চেষ্টা করুন।"
        } finally {
            loading = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHero(
                title = title,
                subtitle = subtitle,
                arabic = arabic,
            ) {
                if (sections.isNotEmpty()) {
                    Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("${sections.size}টি বিভাগ", GoldSoft, EmeraldDeep)
                        Pill("সম্পূর্ণ অফলাইনে", Color.White.copy(alpha = 0.16f), Color.White)
                    }
                }
            }
        }
        if (loading) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        "বিষয়বস্তু লোড হচ্ছে…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        error?.let { message ->
            item {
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
        }
        itemsIndexed(sections, key = { _, section -> section.id }) { index, section ->
            val expanded = expandedId == section.id
            Card(
                modifier = Modifier.fillMaxWidth().clickable(
                    onClickLabel = if (expanded) "বিভাগ বন্ধ করুন" else "বিভাগ খুলুন",
                    role = Role.Button,
                ) {
                    expandedId = if (expanded) null else section.id
                },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    if (expanded) MaterialTheme.colorScheme.primary else GoldSoft,
                                    RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${index + 1}",
                                color = if (expanded) Color.White else EmeraldDeep,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Column(
                            Modifier.weight(1f).padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            section.summary?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            if (expanded) "▲" else "▼",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Column {
                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            section.entries.forEachIndexed { entryIndex, entry ->
                                Spacer(Modifier.height(14.dp))
                                SelectionContainer(modifier = Modifier.fillMaxWidth()) {
                                    GuideEntryView(entry)
                                }
                                if (entryIndex != section.entries.lastIndex) {
                                    Spacer(Modifier.height(14.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            NoteCard("এই বিষয়বস্তু মৌলিক শিক্ষার সংক্ষিপ্তসার। আমলের আগে নির্ভরযোগ্য সূত্র যাচাই করুন।")
        }
    }
}

@Composable
private fun GuideEntryView(entry: GuideEntry) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        entry.title.takeIf { it.isNotBlank() }?.let {
            Text(
                it,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        entry.arabic?.takeIf { it.isNotBlank() }?.let {
            ArabicPanel(text = it, fontSize = 25, lineHeight = 42)
        }
        entry.pronunciation?.takeIf { it.isNotBlank() }?.let {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("উচ্চারণ:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }
        entry.meaning?.takeIf { it.isNotBlank() }?.let {
            Text("অর্থ: $it", style = MaterialTheme.typography.bodyLarge)
        }
        entry.text?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
        entry.steps?.takeIf { it.isNotEmpty() }?.forEachIndexed { index, step ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier.size(24.dp).background(GoldSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${index + 1}",
                        color = EmeraldDeep,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Text(step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
        }
    }
}
