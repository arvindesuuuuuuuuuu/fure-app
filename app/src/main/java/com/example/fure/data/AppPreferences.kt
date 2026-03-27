package com.example.fure.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    SUNSET,
    FOREST,
    OCEAN,
    ROSE,
    MIDNIGHT,
    CUSTOM
}

data class CustomThemeConfig(
    val accentColor: Int,
    val backgroundUri: String?
)

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            KEY_THEME_MODE -> _themeMode.value = readThemeMode()
            KEY_CUSTOM_ACCENT_COLOR, KEY_CUSTOM_BACKGROUND_URI -> _customTheme.value = readCustomTheme()
            KEY_FAVORITE_IDS -> _favoriteIds.value = readFavoriteIds()
            KEY_PLAYLISTS -> _playlists.value = readPlaylists()
            KEY_BIT_PERFECT_ENABLED -> _bitPerfectEnabled.value = readBoolean(KEY_BIT_PERFECT_ENABLED)
            KEY_TIDAL_ENABLED -> _tidalEnabled.value = readBoolean(KEY_TIDAL_ENABLED)
            KEY_QOBUZ_ENABLED -> _qobuzEnabled.value = readBoolean(KEY_QOBUZ_ENABLED)
        }
    }

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _customTheme = MutableStateFlow(readCustomTheme())
    val customTheme: StateFlow<CustomThemeConfig> = _customTheme.asStateFlow()

    private val _favoriteIds = MutableStateFlow(readFavoriteIds())
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds.asStateFlow()

    private val _playlists = MutableStateFlow(readPlaylists())
    val playlists: StateFlow<Map<String, Set<Long>>> = _playlists.asStateFlow()

    private val _bitPerfectEnabled = MutableStateFlow(readBoolean(KEY_BIT_PERFECT_ENABLED))
    val bitPerfectEnabled: StateFlow<Boolean> = _bitPerfectEnabled.asStateFlow()

    private val _tidalEnabled = MutableStateFlow(readBoolean(KEY_TIDAL_ENABLED))
    val tidalEnabled: StateFlow<Boolean> = _tidalEnabled.asStateFlow()

    private val _qobuzEnabled = MutableStateFlow(readBoolean(KEY_QOBUZ_ENABLED))
    val qobuzEnabled: StateFlow<Boolean> = _qobuzEnabled.asStateFlow()

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceListener)
    }

    fun getThemeMode(): ThemeMode = _themeMode.value

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun getCustomTheme(): CustomThemeConfig = _customTheme.value

    fun setCustomAccentColor(color: Int) {
        prefs.edit().putInt(KEY_CUSTOM_ACCENT_COLOR, color).apply()
        _customTheme.value = _customTheme.value.copy(accentColor = color)
    }

    fun setCustomBackgroundUri(uri: String?) {
        prefs.edit().putString(KEY_CUSTOM_BACKGROUND_URI, uri).apply()
        _customTheme.value = _customTheme.value.copy(backgroundUri = uri)
    }

    fun setBitPerfectEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIT_PERFECT_ENABLED, enabled).apply()
        _bitPerfectEnabled.value = enabled
    }

    fun setTidalEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TIDAL_ENABLED, enabled).apply()
        _tidalEnabled.value = enabled
    }

    fun setQobuzEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_QOBUZ_ENABLED, enabled).apply()
        _qobuzEnabled.value = enabled
    }

    fun getFavoriteIds(): Set<Long> = _favoriteIds.value

    fun setFavoriteIds(ids: Set<Long>) {
        prefs.edit()
            .putStringSet(KEY_FAVORITE_IDS, ids.map(Long::toString).toSet())
            .apply()
        _favoriteIds.value = ids
    }

    fun toggleFavoriteId(songId: Long) {
        val updated = _favoriteIds.value.toMutableSet().apply {
            if (contains(songId)) remove(songId) else add(songId)
        }.toSet()
        setFavoriteIds(updated)
    }

    fun isFavorite(songId: Long): Boolean = _favoriteIds.value.contains(songId)

    fun getPlaylists(): Map<String, Set<Long>> = _playlists.value

    fun createPlaylist(name: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val updated = _playlists.value.toMutableMap()
        if (!updated.containsKey(cleanName)) {
            updated[cleanName] = emptySet()
            savePlaylists(updated)
        }
    }

    fun deletePlaylist(name: String) {
        if (!_playlists.value.containsKey(name)) return
        val updated = _playlists.value.toMutableMap()
        updated.remove(name)
        savePlaylists(updated)
    }

    fun renamePlaylist(oldName: String, newName: String) {
        val cleanNewName = newName.trim()
        if (oldName !in _playlists.value || cleanNewName.isEmpty()) return
        if (oldName == cleanNewName) return

        val updated = linkedMapOf<String, Set<Long>>()
        _playlists.value.forEach { (name, ids) ->
            when (name) {
                oldName -> updated[cleanNewName] = ids
                cleanNewName -> Unit
                else -> updated[name] = ids
            }
        }
        savePlaylists(updated)
    }

    fun addSongToPlaylist(name: String, songId: Long) {
        val playlist = _playlists.value[name] ?: return
        val updated = _playlists.value.toMutableMap()
        updated[name] = playlist.toMutableSet().apply { add(songId) }
        savePlaylists(updated)
    }

    fun removeSongFromPlaylist(name: String, songId: Long) {
        val playlist = _playlists.value[name] ?: return
        val updated = _playlists.value.toMutableMap()
        updated[name] = playlist.toMutableSet().apply { remove(songId) }
        savePlaylists(updated)
    }

    private fun savePlaylists(playlists: Map<String, Set<Long>>) {
        prefs.edit().putString(KEY_PLAYLISTS, playlistsToJson(playlists)).apply()
        _playlists.value = playlists.toMap()
    }

    private fun readThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    private fun readCustomTheme(): CustomThemeConfig {
        return CustomThemeConfig(
            accentColor = prefs.getInt(KEY_CUSTOM_ACCENT_COLOR, DEFAULT_CUSTOM_ACCENT_COLOR),
            backgroundUri = prefs.getString(KEY_CUSTOM_BACKGROUND_URI, null)
        )
    }

    private fun readFavoriteIds(): Set<Long> {
        return prefs.getStringSet(KEY_FAVORITE_IDS, emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    private fun readPlaylists(): Map<String, Set<Long>> {
        val raw = prefs.getString(KEY_PLAYLISTS, null) ?: return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            buildMap {
                json.keys().forEach { playlistName ->
                    val array = json.optJSONArray(playlistName) ?: JSONArray()
                    val ids = linkedSetOf<Long>()
                    for (i in 0 until array.length()) {
                        val id = array.optLong(i, Long.MIN_VALUE)
                        if (id != Long.MIN_VALUE) ids.add(id)
                    }
                    put(playlistName, ids)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun playlistsToJson(playlists: Map<String, Set<Long>>): String {
        val json = JSONObject()
        playlists.forEach { (name, ids) ->
            val array = JSONArray()
            ids.forEach { array.put(it) }
            json.put(name, array)
        }
        return json.toString()
    }

    private fun readBoolean(key: String): Boolean = prefs.getBoolean(key, false)

    companion object {
        private const val PREFS_NAME = "fure_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FAVORITE_IDS = "favorite_ids"
        private const val KEY_PLAYLISTS = "playlists"
        private const val KEY_CUSTOM_ACCENT_COLOR = "custom_accent_color"
        private const val KEY_CUSTOM_BACKGROUND_URI = "custom_background_uri"
        private const val KEY_BIT_PERFECT_ENABLED = "bit_perfect_enabled"
        private const val KEY_TIDAL_ENABLED = "tidal_enabled"
        private const val KEY_QOBUZ_ENABLED = "qobuz_enabled"
        private const val DEFAULT_CUSTOM_ACCENT_COLOR = -10793473
    }
}
