package com.example

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class DataStoreManager(private val context: Context) {
    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "oryx_proxy_prefs")
        private val KEY_SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        private val KEY_FAVORITES = stringSetPreferencesKey("favorites")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_COSMIC_ACCENT = stringPreferencesKey("cosmic_accent")
        private val KEY_GALAXY_BG_ENABLED = booleanPreferencesKey("galaxy_bg_enabled")
        private val KEY_COMPACT_MODE = booleanPreferencesKey("compact_mode")
        private val KEY_TURBO_SCAN = booleanPreferencesKey("turbo_scan")
        private val KEY_AUTO_SCAN_ENABLED = booleanPreferencesKey("auto_scan_enabled")
        private val KEY_AUTO_SCAN_INTERVAL = intPreferencesKey("auto_scan_interval")
        private val KEY_BANNER_SLIDER_ENABLED = booleanPreferencesKey("banner_slider_enabled")
        private val KEY_CACHED_PROXIES = stringPreferencesKey("cached_proxies")
        private val KEY_CACHED_BANNERS = stringPreferencesKey("cached_banners")
    }

    val selectedLanguageFlow: Flow<String?> = context.dataStore.data.map { it[KEY_SELECTED_LANGUAGE] }
    val themeModeFlow: Flow<String> = context.dataStore.data.map { it[KEY_THEME_MODE] ?: "dark" }
    val cosmicAccentFlow: Flow<String> = context.dataStore.data.map { it[KEY_COSMIC_ACCENT] ?: "cyan" }
    val galaxyBgEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_GALAXY_BG_ENABLED] ?: true }
    val compactModeFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_COMPACT_MODE] ?: false }
    val turboScanFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_TURBO_SCAN] ?: true }
    val favoritesFlow: Flow<Set<String>> = context.dataStore.data.map { it[KEY_FAVORITES] ?: emptySet() }
    val autoScanEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_AUTO_SCAN_ENABLED] ?: false }
    val autoScanIntervalFlow: Flow<Int> = context.dataStore.data.map { it[KEY_AUTO_SCAN_INTERVAL] ?: 20 }
    val bannerSliderEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_BANNER_SLIDER_ENABLED] ?: true }

    suspend fun saveSelectedLanguage(v: String) { context.dataStore.edit { it[KEY_SELECTED_LANGUAGE] = v } }
    suspend fun saveThemeMode(v: String) { context.dataStore.edit { it[KEY_THEME_MODE] = v } }
    suspend fun saveCosmicAccent(v: String) { context.dataStore.edit { it[KEY_COSMIC_ACCENT] = v } }
    suspend fun saveGalaxyBgEnabled(v: Boolean) { context.dataStore.edit { it[KEY_GALAXY_BG_ENABLED] = v } }
    suspend fun saveCompactMode(v: Boolean) { context.dataStore.edit { it[KEY_COMPACT_MODE] = v } }
    suspend fun saveTurboScan(v: Boolean) { context.dataStore.edit { it[KEY_TURBO_SCAN] = v } }
    suspend fun saveAutoScanEnabled(v: Boolean) { context.dataStore.edit { it[KEY_AUTO_SCAN_ENABLED] = v } }
    suspend fun saveAutoScanInterval(v: Int) { context.dataStore.edit { it[KEY_AUTO_SCAN_INTERVAL] = v } }
    suspend fun saveBannerSliderEnabled(v: Boolean) { context.dataStore.edit { it[KEY_BANNER_SLIDER_ENABLED] = v } }
    suspend fun toggleFavorite(link: String) {
        context.dataStore.edit { p ->
            val cur = p[KEY_FAVORITES] ?: emptySet()
            p[KEY_FAVORITES] = if (cur.contains(link)) cur - link else cur + link
        }
    }
    suspend fun saveCachedProxies(v: String) { context.dataStore.edit { it[KEY_CACHED_PROXIES] = v } }
    suspend fun getCachedProxies(): String? = context.dataStore.data.firstOrNull()?.get(KEY_CACHED_PROXIES)
    suspend fun saveCachedBanners(v: String) { context.dataStore.edit { it[KEY_CACHED_BANNERS] = v } }
    suspend fun getCachedBanners(): String? = context.dataStore.data.firstOrNull()?.get(KEY_CACHED_BANNERS)
}
