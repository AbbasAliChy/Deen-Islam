package com.deenislam.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class GuideEntry(
    val title: String = "",
    val arabic: String? = null,
    val pronunciation: String? = null,
    val meaning: String? = null,
    val text: String? = null,
    val steps: List<String>? = null,
)

@Serializable
data class GuideSection(
    val id: String = "",
    val title: String = "",
    val summary: String? = null,
    val entries: List<GuideEntry> = emptyList(),
)

private val guideJson = Json { ignoreUnknownKeys = true }

suspend fun loadGuide(context: Context, assetName: String): List<GuideSection> = withContext(Dispatchers.IO) {
    context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { reader ->
        guideJson.decodeFromString<List<GuideSection>>(reader.readText())
    }
}
