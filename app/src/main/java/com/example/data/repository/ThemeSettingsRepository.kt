package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.data.local.melTiViDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Доступные варианты оформления интерфейса.
 * [storageValue] — то, что хранится в DataStore (стабильные значения, не зависят от порядка enum).
 */
enum class ThemeMode(val storageValue: String) {
    TEAL("TEAL"),
    DARK("DARK"),
    LIGHT("LIGHT");

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: TEAL
    }
}

/**
 * Текущие настройки внешнего вида.
 *
 * @param themeMode выбранная тема, по умолчанию бирюзовая [ThemeMode.TEAL].
 * @param transparency непрозрачность интерфейса: 0.2f (максимально прозрачный) .. 1.0f (непрозрачный).
 */
data class ThemeSettings(
    val themeMode: ThemeMode = ThemeMode.TEAL,
    val transparency: Float = 1.0f
)

/**
 * Хранилище настроек темы и прозрачности на базе Jetpack Preferences DataStore.
 * Использует общий DataStore приложения (тот же файл, что и [com.example.data.local.PlaybackPreferences]).
 */
class ThemeSettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("themeMode")
        val TRANSPARENCY = floatPreferencesKey("transparency")
    }

    /**
     * Текущие настройки. Значения вне допустимого диапазона прозрачности подрезаются.
     */
    val settings: Flow<ThemeSettings> = context.melTiViDataStore.data.map { prefs ->
        ThemeSettings(
            themeMode = ThemeMode.fromStorage(prefs[Keys.THEME_MODE]),
            transparency = (prefs[Keys.TRANSPARENCY] ?: MAX_TRANSPARENCY)
                .coerceIn(MIN_TRANSPARENCY, MAX_TRANSPARENCY)
        )
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.storageValue
        }
    }

    suspend fun saveTransparency(value: Float) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.TRANSPARENCY] = value.coerceIn(MIN_TRANSPARENCY, MAX_TRANSPARENCY)
        }
    }

    suspend fun save(settings: ThemeSettings) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = settings.themeMode.storageValue
            prefs[Keys.TRANSPARENCY] = settings.transparency.coerceIn(MIN_TRANSPARENCY, MAX_TRANSPARENCY)
        }
    }

    companion object {
        /** Максимальная прозрачность интерфейса (минимальная непрозрачность). */
        const val MIN_TRANSPARENCY = 0.2f

        /** Полностью непрозрачный интерфейс. */
        const val MAX_TRANSPARENCY = 1.0f
    }
}
