package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.melTiViDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "meltivi_preferences"
)

/**
 * Сохранённое состояние последнего открытого плейлиста и канала.
 */
data class LastPlaybackState(
    val lastPlaylistId: Long? = null,
    val lastChannelId: Long? = null
)

/**
 * Хранилище локальных настроек воспроизведения на базе Jetpack DataStore.
 */
class PlaybackPreferences(private val context: Context) {

    companion object {
        const val DEFAULT_EPG_REFRESH_INTERVAL_HOURS = 6
        const val DEFAULT_TV_FONT_SCALE = 1.0f
    }

    private object Keys {
        val LAST_PLAYLIST_ID = longPreferencesKey("last_playlist_id")
        val LAST_CHANNEL_ID = longPreferencesKey("last_channel_id")
        val EPG_REFRESH_INTERVAL_HOURS = intPreferencesKey("epg_refresh_interval_hours")
        val TV_FONT_SCALE = floatPreferencesKey("tv_font_scale")
    }

    val lastPlaybackState: Flow<LastPlaybackState> = context.melTiViDataStore.data.map { prefs ->
        LastPlaybackState(
            lastPlaylistId = prefs[Keys.LAST_PLAYLIST_ID]?.takeIf { it > 0L },
            lastChannelId = prefs[Keys.LAST_CHANNEL_ID]?.takeIf { it > 0L }
        )
    }

    suspend fun saveLastPlaylist(playlistId: Long) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.LAST_PLAYLIST_ID] = playlistId
        }
    }

    suspend fun saveLastChannel(playlistId: Long, channelId: Long) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.LAST_PLAYLIST_ID] = playlistId
            prefs[Keys.LAST_CHANNEL_ID] = channelId
        }
    }

    suspend fun clearLastChannel() {
        context.melTiViDataStore.edit { prefs ->
            prefs.remove(Keys.LAST_CHANNEL_ID)
        }
    }

    suspend fun clearLastIfPlaylistDeleted(deletedPlaylistId: Long) {
        context.melTiViDataStore.edit { prefs ->
            if (prefs[Keys.LAST_PLAYLIST_ID] == deletedPlaylistId) {
                prefs.remove(Keys.LAST_PLAYLIST_ID)
                prefs.remove(Keys.LAST_CHANNEL_ID)
            }
        }
    }

    /**
     * Интервал автоматического обновления EPG в часах (0 — отключено).
     */
    val epgRefreshIntervalHours: Flow<Int> = context.melTiViDataStore.data.map { prefs ->
        prefs[Keys.EPG_REFRESH_INTERVAL_HOURS] ?: DEFAULT_EPG_REFRESH_INTERVAL_HOURS
    }

    suspend fun saveEpgRefreshIntervalHours(hours: Int) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.EPG_REFRESH_INTERVAL_HOURS] = hours.coerceAtLeast(0)
        }
    }

    /**
     * Масштаб шрифта ТВ-интерфейса каналов (0.85 — мелкий, 1.0 — средний, 1.3 — очень крупный).
     */
    val tvFontScale: Flow<Float> = context.melTiViDataStore.data.map { prefs ->
        prefs[Keys.TV_FONT_SCALE] ?: DEFAULT_TV_FONT_SCALE
    }

    suspend fun saveTvFontScale(scale: Float) {
        context.melTiViDataStore.edit { prefs ->
            prefs[Keys.TV_FONT_SCALE] = scale.coerceIn(0.85f, 1.3f)
        }
    }
}
