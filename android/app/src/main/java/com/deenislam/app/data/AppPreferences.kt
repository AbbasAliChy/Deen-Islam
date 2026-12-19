package com.deenislam.app.data

import android.content.Context

internal const val APP_PREFS_NAME = "deen_islam_prefs"

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class AppLocation(val lat: Double, val lng: Double)

data class TasbihState(
    val dhikrIndex: Int = 0,
    val count: Int = 0,
    val total: Int = 0,
    val target: Int = 33,
)

data class LastRead(val surahId: Int, val ayahNumber: Int)

fun quranBookmarkKey(surahId: Int, ayahNumber: Int): String = "$surahId:$ayahNumber"

fun parseQuranBookmark(key: String): LastRead? {
    val parts = key.split(":")
    if (parts.size != 2) return null
    val surahId = parts[0].toIntOrNull() ?: return null
    val ayah = parts[1].toIntOrNull() ?: return null
    if (surahId <= 0 || ayah <= 0) return null
    return LastRead(surahId, ayah)
}

/** Local, offline-only preferences. No account and no cloud sync. */
object AppPreferences {
    private const val KEY_THEME = "theme_mode"
    private const val KEY_PRAYER_METHOD = "prayer_method"
    private const val KEY_LOC_LAT = "loc_lat"
    private const val KEY_LOC_LNG = "loc_lng"
    private const val KEY_TASBIH_DHIKR = "tasbih_dhikr"
    private const val KEY_TASBIH_COUNT = "tasbih_count"
    private const val KEY_TASBIH_TOTAL = "tasbih_total"
    private const val KEY_TASBIH_TARGET = "tasbih_target"
    private const val KEY_QURAN_LAST_SURAH = "quran_last_surah"
    private const val KEY_QURAN_LAST_AYAH = "quran_last_ayah"
    private const val KEY_QURAN_BOOKMARKS = "quran_bookmarks"
    private const val KEY_QURAN_FONT_SCALE = "quran_font_scale"
    private const val KEY_DUA_FAVORITES = "dua_favorites"

    private fun prefs(context: Context) =
        context.getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)

    fun themeMode(context: Context): ThemeMode =
        ThemeMode.fromKey(prefs(context).getString(KEY_THEME, ThemeMode.SYSTEM.key))

    fun setThemeMode(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_THEME, mode.key).apply()
    }

    fun prayerMethod(context: Context): Int =
        prefs(context).getInt(KEY_PRAYER_METHOD, 1).takeIf { id -> PRAYER_METHODS.any { it.id == id } } ?: 1

    fun setPrayerMethod(context: Context, methodId: Int) {
        prefs(context).edit().putInt(KEY_PRAYER_METHOD, methodId).apply()
    }

    fun savedLocation(context: Context): AppLocation? {
        val prefs = prefs(context)
        if (!prefs.contains(KEY_LOC_LAT) || !prefs.contains(KEY_LOC_LNG)) return null
        val lat = prefs.getString(KEY_LOC_LAT, null)?.toDoubleOrNull() ?: return null
        val lng = prefs.getString(KEY_LOC_LNG, null)?.toDoubleOrNull() ?: return null
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        return AppLocation(lat, lng)
    }

    fun saveLocation(context: Context, lat: Double, lng: Double) {
        prefs(context).edit()
            .putString(KEY_LOC_LAT, lat.toString())
            .putString(KEY_LOC_LNG, lng.toString())
            .apply()
    }

    fun clearLocation(context: Context) {
        prefs(context).edit().remove(KEY_LOC_LAT).remove(KEY_LOC_LNG).apply()
    }

    fun tasbih(context: Context): TasbihState {
        val prefs = prefs(context)
        val target = prefs.getInt(KEY_TASBIH_TARGET, 33).let { if (it > 0) it else 33 }
        return TasbihState(
            dhikrIndex = prefs.getInt(KEY_TASBIH_DHIKR, 0).coerceAtLeast(0),
            count = prefs.getInt(KEY_TASBIH_COUNT, 0).coerceIn(0, target - 1),
            total = prefs.getInt(KEY_TASBIH_TOTAL, 0).coerceAtLeast(0),
            target = target,
        )
    }

    fun saveTasbih(context: Context, state: TasbihState) {
        prefs(context).edit()
            .putInt(KEY_TASBIH_DHIKR, state.dhikrIndex)
            .putInt(KEY_TASBIH_COUNT, state.count)
            .putInt(KEY_TASBIH_TOTAL, state.total)
            .putInt(KEY_TASBIH_TARGET, state.target)
            .apply()
    }

    fun lastRead(context: Context): LastRead? {
        val prefs = prefs(context)
        val surah = prefs.getInt(KEY_QURAN_LAST_SURAH, 0)
        val ayah = prefs.getInt(KEY_QURAN_LAST_AYAH, 0)
        if (surah <= 0 || ayah <= 0) return null
        return LastRead(surah, ayah)
    }

    fun saveLastRead(context: Context, surahId: Int, ayahNumber: Int) {
        prefs(context).edit()
            .putInt(KEY_QURAN_LAST_SURAH, surahId)
            .putInt(KEY_QURAN_LAST_AYAH, ayahNumber)
            .apply()
    }

    fun quranBookmarks(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_QURAN_BOOKMARKS, emptySet())?.toSet() ?: emptySet()

    /** Adds or removes the bookmark and returns true when it is now saved. */
    fun toggleQuranBookmark(context: Context, key: String): Boolean {
        val current = quranBookmarks(context).toMutableSet()
        val added = if (current.contains(key)) {
            current.remove(key)
            false
        } else {
            current.add(key)
            true
        }
        prefs(context).edit().putStringSet(KEY_QURAN_BOOKMARKS, current).apply()
        return added
    }

    fun quranFontScale(context: Context): Float =
        prefs(context).getFloat(KEY_QURAN_FONT_SCALE, 1f).coerceIn(MIN_QURAN_FONT_SCALE, MAX_QURAN_FONT_SCALE)

    fun setQuranFontScale(context: Context, scale: Float) {
        prefs(context).edit()
            .putFloat(KEY_QURAN_FONT_SCALE, scale.coerceIn(MIN_QURAN_FONT_SCALE, MAX_QURAN_FONT_SCALE))
            .apply()
    }

    fun duaFavorites(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_DUA_FAVORITES, emptySet())?.toSet() ?: emptySet()

    /** Adds or removes the favorite and returns true when it is now saved. */
    fun toggleDuaFavorite(context: Context, id: String): Boolean {
        val current = duaFavorites(context).toMutableSet()
        val added = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        prefs(context).edit().putStringSet(KEY_DUA_FAVORITES, current).apply()
        return added
    }

    const val MIN_QURAN_FONT_SCALE = 0.85f
    const val MAX_QURAN_FONT_SCALE = 1.35f
}
