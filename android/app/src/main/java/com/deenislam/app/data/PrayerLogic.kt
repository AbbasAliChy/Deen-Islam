package com.deenislam.app.data

import java.util.Locale

// Default: Chattogram, Bangladesh
const val PRAYER_DEFAULT_LAT = 22.3569
const val PRAYER_DEFAULT_LNG = 91.7832

data class PrayerTimesData(
    val fajr: String = "",
    val sunrise: String = "",
    val dhuhr: String = "",
    val asr: String = "",
    val maghrib: String = "",
    val isha: String = "",
)

data class PrayerMethod(val id: Int, val label: String)

val PRAYER_METHODS = listOf(
    PrayerMethod(1, "করাচি (বাংলাদেশ)"),
    PrayerMethod(2, "ISNA (উত্তর আমেরিকা)"),
    PrayerMethod(3, "মুসলিম ওয়ার্ল্ড লিগ"),
    PrayerMethod(4, "উম্মুল কুরা (মক্কা)"),
    PrayerMethod(5, "মিশরীয় সার্ভে"),
)

fun prayerMethodLabel(id: Int): String =
    PRAYER_METHODS.firstOrNull { it.id == id }?.label ?: PRAYER_METHODS.first().label

data class PrayerSlot(
    val key: String,
    val nameBn: String,
    val emoji: String,
    val rawTime: String,
    val seconds: Int,
)

data class NextPrayerInfo(
    val key: String,
    val nameBn: String,
    val emoji: String,
    val rawTime: String,
    val timeText: String,
    val remainingSeconds: Int,
    val elapsedFraction: Float,
) {
    val countdownText: String get() = formatCountdown(remainingSeconds)
}

private data class PrayerMeta(val key: String, val nameBn: String, val emoji: String)

private val PRAYER_META = listOf(
    PrayerMeta("Fajr", "ফজর", "🌅"),
    PrayerMeta("Dhuhr", "যোহর", "🏙️"),
    PrayerMeta("Asr", "আসর", "🌤️"),
    PrayerMeta("Maghrib", "মাগরিব", "🌇"),
    PrayerMeta("Isha", "এশা", "🌙"),
)

private val HIJRI_MONTHS_BN = listOf(
    "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল", "জমাদিউস সানি",
    "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ",
)

private const val SECONDS_PER_DAY = 86400

/** Converts ASCII digits in [value] to Bengali digits. */
fun toBengaliDigits(value: String): String = buildString(value.length) {
    for (ch in value) {
        append(if (ch in '0'..'9') '০' + (ch - '0') else ch)
    }
}

/** Removes suffixes such as " (BDT)" from an Aladhan time string. */
fun cleanTime(value: String): String = value.substringBefore(" (").trim().ifEmpty { value.trim() }

/** Parses "HH:mm" (or "H:mm") into seconds from midnight. Returns null if invalid. */
fun parseTimeSeconds(raw: String): Int? {
    val parts = cleanTime(raw).split(":")
    if (parts.size < 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 3600 + minute * 60
}

/** Formats a 24-hour time like "05:05" as a Bengali 12-hour label, e.g. "ভোর ৫:০৫". */
fun formatClock(raw: String): String {
    val seconds = parseTimeSeconds(raw) ?: return cleanTime(raw)
    val hour24 = seconds / 3600
    val minute = (seconds % 3600) / 60
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val period = when (hour24) {
        in 4..5 -> "ভোর"
        in 6..11 -> "সকাল"
        in 12..15 -> "দুপুর"
        in 16..17 -> "বিকাল"
        18 -> "সন্ধ্যা"
        else -> "রাত"
    }
    return "$period ${toBengaliDigits(String.format(Locale.US, "%d:%02d", hour12, minute))}"
}

/** Five daily prayers with valid times, sorted by time. */
fun prayerSlots(times: PrayerTimesData): List<PrayerSlot> {
    val raw = listOf(times.fajr, times.dhuhr, times.asr, times.maghrib, times.isha)
    return PRAYER_META.mapIndexedNotNull { index, meta ->
        val rawTime = cleanTime(raw[index])
        parseTimeSeconds(rawTime)?.let { PrayerSlot(meta.key, meta.nameBn, meta.emoji, rawTime, it) }
    }.sortedBy { it.seconds }
}

/**
 * Finds the next prayer for [nowSeconds] (seconds from midnight).
 * After Isha, it wraps to Fajr of the next day.
 */
fun findNextPrayer(times: PrayerTimesData, nowSeconds: Int): NextPrayerInfo? {
    val slots = prayerSlots(times)
    if (slots.isEmpty()) return null
    val now = ((nowSeconds % SECONDS_PER_DAY) + SECONDS_PER_DAY) % SECONDS_PER_DAY
    val nextIndex = slots.indexOfFirst { it.seconds > now }.let { if (it == -1) 0 else it }
    val next = slots[nextIndex]
    val nextSeconds = if (next.seconds > now) next.seconds else next.seconds + SECONDS_PER_DAY
    val prevSeconds = if (nextIndex > 0) slots[nextIndex - 1].seconds else slots.last().seconds - SECONDS_PER_DAY
    val total = (nextSeconds - prevSeconds).coerceAtLeast(1)
    val elapsed = (now - prevSeconds).coerceIn(0, total)
    return NextPrayerInfo(
        key = next.key,
        nameBn = next.nameBn,
        emoji = next.emoji,
        rawTime = next.rawTime,
        timeText = formatClock(next.rawTime),
        remainingSeconds = (nextSeconds - now).coerceAtLeast(0),
        elapsedFraction = (elapsed.toFloat() / total).coerceIn(0f, 1f),
    )
}

/** Formats a countdown as Bengali HH:MM:SS. */
fun formatCountdown(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return toBengaliDigits(String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, secs))
}

/** Formats an Aladhan Hijri date in Bengali, or returns "" when missing. */
fun formatHijri(hijri: PrayerTimesApi.HijriDate?): String {
    if (hijri == null) return ""
    val day = hijri.day?.takeIf { it.isNotBlank() } ?: return ""
    val month = HIJRI_MONTHS_BN.getOrNull((hijri.month?.number ?: 0) - 1)
        ?: hijri.month?.en.orEmpty()
    return toBengaliDigits("$day $month ${hijri.year} হিজরি".trim())
}
