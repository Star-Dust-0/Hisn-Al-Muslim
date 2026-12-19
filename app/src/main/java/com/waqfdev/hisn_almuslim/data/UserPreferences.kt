package com.waqfdev.hisn_almuslim.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Fixed accent palettes; the actual color schemes live in ui/theme/Theme.kt. */
enum class AccentPalette(val displayName: String) {
    EMERALD("زمردي"),
    TEAL("فيروزي"),
    BLUE("أزرق"),
    PURPLE("بنفسجي"),
    ROSE("وردي"),
    AMBER("ذهبي"),
    BROWN("بني")
}

enum class AzkarFont(val displayName: String) {
    AMIRI("الأميري"),
    SCHEHERAZADE("شهرزاد"),
    DROID_NASKH("درويد نسخ"),
    DROID_KUFI("درويد كوفي")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val accentPalette: AccentPalette = AccentPalette.EMERALD,
    val font: AzkarFont = AzkarFont.AMIRI,
    val textSizeSp: Float = 24f,
    val keepScreenOn: Boolean = true,
    // Haptics: master switch plus per-event switches.
    val hapticsEnabled: Boolean = true,
    val hapticsCounter: Boolean = true,
    val hapticsCompletion: Boolean = true,
    val hapticsUi: Boolean = true,
    // Native blur (RenderEffect, API 31+).
    val blurEnabled: Boolean = false,
    val blurRadiusDp: Float = 18f,
    // Background ornament style: 0 = none, 1..8 = geometric patterns.
    val ornamentStyle: Int = 1,
    val remindersEnabled: Boolean = false,
    val morningMinutes: Int = 6 * 60,   // 06:00
    val eveningMinutes: Int = 17 * 60   // 17:00
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val FONT = stringPreferencesKey("font")
        val TEXT_SIZE = floatPreferencesKey("text_size_sp")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        // Legacy single vibration switch; read once as the haptics master default.
        val VIBRATION = booleanPreferencesKey("vibration")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HAPTICS_COUNTER = booleanPreferencesKey("haptics_counter")
        val HAPTICS_COMPLETION = booleanPreferencesKey("haptics_completion")
        val HAPTICS_UI = booleanPreferencesKey("haptics_ui")
        val BLUR_ENABLED = booleanPreferencesKey("blur_enabled")
        val BLUR_RADIUS = floatPreferencesKey("blur_radius_dp")
        val ORNAMENT_STYLE = intPreferencesKey("ornament_style")
        val REMINDERS = booleanPreferencesKey("reminders_enabled")
        val MORNING_MINUTES = intPreferencesKey("morning_minutes")
        val EVENING_MINUTES = intPreferencesKey("evening_minutes")
        val BOOKMARKS = stringSetPreferencesKey("bookmarks")
        val RECENTS = stringPreferencesKey("recents")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            accentPalette = prefs[Keys.ACCENT_PALETTE]
                ?.let { runCatching { AccentPalette.valueOf(it) }.getOrNull() }
                ?: AccentPalette.EMERALD,
            font = prefs[Keys.FONT]
                ?.let { runCatching { AzkarFont.valueOf(it) }.getOrNull() }
                ?: AzkarFont.AMIRI,
            textSizeSp = prefs[Keys.TEXT_SIZE] ?: 24f,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED]
                ?: prefs[Keys.VIBRATION] ?: true,
            hapticsCounter = prefs[Keys.HAPTICS_COUNTER] ?: true,
            hapticsCompletion = prefs[Keys.HAPTICS_COMPLETION] ?: true,
            hapticsUi = prefs[Keys.HAPTICS_UI] ?: true,
            blurEnabled = prefs[Keys.BLUR_ENABLED] ?: false,
            blurRadiusDp = (prefs[Keys.BLUR_RADIUS] ?: 18f).coerceIn(4f, 32f),
            ornamentStyle = (prefs[Keys.ORNAMENT_STYLE] ?: 1).coerceIn(0, 8),
            remindersEnabled = prefs[Keys.REMINDERS] ?: false,
            morningMinutes = prefs[Keys.MORNING_MINUTES] ?: (6 * 60),
            eveningMinutes = prefs[Keys.EVENING_MINUTES] ?: (17 * 60)
        )
    }

    val bookmarks: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKS] ?: emptySet()
    }

    /** Most-recent-first category ids, capped at 10. */
    val recents: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECENTS]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    suspend fun setThemeMode(mode: ThemeMode) =
        edit { it[Keys.THEME_MODE] = mode.name }

    suspend fun setDynamicColor(enabled: Boolean) =
        edit { it[Keys.DYNAMIC_COLOR] = enabled }

    /**
     * Picking a fixed palette turns dynamic color off in the same edit, so
     * the chosen colors are what the user actually sees.
     */
    suspend fun setAccentPalette(palette: AccentPalette) = edit {
        it[Keys.ACCENT_PALETTE] = palette.name
        it[Keys.DYNAMIC_COLOR] = false
    }

    suspend fun setFont(font: AzkarFont) =
        edit { it[Keys.FONT] = font.name }

    suspend fun setTextSize(sp: Float) =
        edit { it[Keys.TEXT_SIZE] = sp.coerceIn(16f, 40f) }

    suspend fun setKeepScreenOn(enabled: Boolean) =
        edit { it[Keys.KEEP_SCREEN_ON] = enabled }

    suspend fun setHapticsEnabled(enabled: Boolean) =
        edit { it[Keys.HAPTICS_ENABLED] = enabled }

    suspend fun setHapticsCounter(enabled: Boolean) =
        edit { it[Keys.HAPTICS_COUNTER] = enabled }

    suspend fun setHapticsCompletion(enabled: Boolean) =
        edit { it[Keys.HAPTICS_COMPLETION] = enabled }

    suspend fun setHapticsUi(enabled: Boolean) =
        edit { it[Keys.HAPTICS_UI] = enabled }

    suspend fun setBlurEnabled(enabled: Boolean) =
        edit { it[Keys.BLUR_ENABLED] = enabled }

    suspend fun setBlurRadius(dp: Float) =
        edit { it[Keys.BLUR_RADIUS] = dp.coerceIn(4f, 32f) }

    suspend fun setOrnamentStyle(style: Int) =
        edit { it[Keys.ORNAMENT_STYLE] = style.coerceIn(0, 8) }

    suspend fun setRemindersEnabled(enabled: Boolean) =
        edit { it[Keys.REMINDERS] = enabled }

    suspend fun setMorningMinutes(minutes: Int) =
        edit { it[Keys.MORNING_MINUTES] = minutes }

    suspend fun setEveningMinutes(minutes: Int) =
        edit { it[Keys.EVENING_MINUTES] = minutes }

    suspend fun toggleBookmark(categoryId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS] ?: emptySet()
            prefs[Keys.BOOKMARKS] =
                if (categoryId in current) current - categoryId else current + categoryId
        }
    }

    suspend fun markRecent(categoryId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENTS]
                ?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
            val updated = (listOf(categoryId) + current.filter { it != categoryId }).take(10)
            prefs[Keys.RECENTS] = updated.joinToString(",")
        }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }
}
