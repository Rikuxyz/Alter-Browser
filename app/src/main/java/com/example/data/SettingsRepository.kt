package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AeroAccent
import com.example.core.AeroWallpaper
import com.example.core.BrowserConstants
import com.example.core.BubbleMotion
import com.example.core.SearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.browserSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "alter_browser_settings"
)

data class BrowserSettings(
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val shieldEnabled: Boolean = true,
    val javaScriptEnabled: Boolean = true,
    val loadImages: Boolean = true,
    val desktopMode: Boolean = false,
    val doNotTrack: Boolean = true,
    val reducedMotion: Boolean = false,
    val textZoom: Int = BrowserConstants.DEFAULT_TEXT_ZOOM,
    val totalBlockedEver: Int = 0,
    // Frutiger Aero Customize preferences
    val wallpaper: AeroWallpaper = AeroWallpaper.CLASSIC_MEADOW,
    val accent: AeroAccent = AeroAccent.AERO_BLUE,
    val bubbleMotion: BubbleMotion = BubbleMotion.ANIMATED,
    val glassOpacity: Float = BrowserConstants.DEFAULT_GLASS_OPACITY,
    val showHeroBanner: Boolean = true,
    val showStatusPills: Boolean = true,
    val showQuickAccess: Boolean = true,
    val showRecentHistory: Boolean = true,
    // Built-in Extensions
    val bypassAiBridgeEnabled: Boolean = true,
    val bypassAiBridgeAllSites: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val SHIELD_ENABLED = booleanPreferencesKey("shield_enabled")
        val JS_ENABLED = booleanPreferencesKey("js_enabled")
        val LOAD_IMAGES = booleanPreferencesKey("load_images")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val DO_NOT_TRACK = booleanPreferencesKey("do_not_track")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val TEXT_ZOOM = intPreferencesKey("text_zoom")
        val TOTAL_BLOCKED = intPreferencesKey("total_blocked")
        val WALLPAPER = stringPreferencesKey("aero_wallpaper")
        val ACCENT = stringPreferencesKey("aero_accent")
        val BUBBLE_MOTION = stringPreferencesKey("bubble_motion")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val SHOW_HERO_BANNER = booleanPreferencesKey("show_hero_banner")
        val SHOW_STATUS_PILLS = booleanPreferencesKey("show_status_pills")
        val SHOW_QUICK_ACCESS = booleanPreferencesKey("show_quick_access")
        val SHOW_RECENT_HISTORY = booleanPreferencesKey("show_recent_history")
        val BYPASS_AI_BRIDGE_ENABLED = booleanPreferencesKey("ext_bypass_ai_bridge_enabled")
        val BYPASS_AI_BRIDGE_ALL_SITES = booleanPreferencesKey("ext_bypass_ai_bridge_all_sites")
    }

    val settings: Flow<BrowserSettings> = context.browserSettingsDataStore.data.map { prefs ->
        BrowserSettings(
            searchEngine = SearchEngine.fromId(prefs[Keys.SEARCH_ENGINE] ?: SearchEngine.DUCKDUCKGO.id),
            shieldEnabled = prefs[Keys.SHIELD_ENABLED] ?: true,
            javaScriptEnabled = prefs[Keys.JS_ENABLED] ?: true,
            loadImages = prefs[Keys.LOAD_IMAGES] ?: true,
            desktopMode = prefs[Keys.DESKTOP_MODE] ?: false,
            doNotTrack = prefs[Keys.DO_NOT_TRACK] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            textZoom = (prefs[Keys.TEXT_ZOOM] ?: BrowserConstants.DEFAULT_TEXT_ZOOM)
                .coerceIn(BrowserConstants.MIN_TEXT_ZOOM, BrowserConstants.MAX_TEXT_ZOOM),
            totalBlockedEver = prefs[Keys.TOTAL_BLOCKED] ?: 0,
            wallpaper = AeroWallpaper.fromId(prefs[Keys.WALLPAPER] ?: AeroWallpaper.CLASSIC_MEADOW.id),
            accent = AeroAccent.fromId(prefs[Keys.ACCENT] ?: AeroAccent.AERO_BLUE.id),
            bubbleMotion = BubbleMotion.fromId(prefs[Keys.BUBBLE_MOTION] ?: BubbleMotion.ANIMATED.id),
            glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: BrowserConstants.DEFAULT_GLASS_OPACITY)
                .coerceIn(BrowserConstants.MIN_GLASS_OPACITY, BrowserConstants.MAX_GLASS_OPACITY),
            showHeroBanner = prefs[Keys.SHOW_HERO_BANNER] ?: true,
            showStatusPills = prefs[Keys.SHOW_STATUS_PILLS] ?: true,
            showQuickAccess = prefs[Keys.SHOW_QUICK_ACCESS] ?: true,
            showRecentHistory = prefs[Keys.SHOW_RECENT_HISTORY] ?: true,
            bypassAiBridgeEnabled = prefs[Keys.BYPASS_AI_BRIDGE_ENABLED] ?: true,
            bypassAiBridgeAllSites = prefs[Keys.BYPASS_AI_BRIDGE_ALL_SITES] ?: false
        )
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.browserSettingsDataStore.edit { it[Keys.SEARCH_ENGINE] = engine.id }
    }

    suspend fun setShieldEnabled(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.SHIELD_ENABLED] = enabled }
    }

    suspend fun setJavaScriptEnabled(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.JS_ENABLED] = enabled }
    }

    suspend fun setLoadImages(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.LOAD_IMAGES] = enabled }
    }

    suspend fun setDesktopMode(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.DESKTOP_MODE] = enabled }
    }

    suspend fun setDoNotTrack(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.DO_NOT_TRACK] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setTextZoom(zoom: Int) {
        context.browserSettingsDataStore.edit {
            it[Keys.TEXT_ZOOM] = zoom.coerceIn(BrowserConstants.MIN_TEXT_ZOOM, BrowserConstants.MAX_TEXT_ZOOM)
        }
    }

    suspend fun setWallpaper(wallpaper: AeroWallpaper) {
        context.browserSettingsDataStore.edit { it[Keys.WALLPAPER] = wallpaper.id }
    }

    suspend fun setAccent(accent: AeroAccent) {
        context.browserSettingsDataStore.edit { it[Keys.ACCENT] = accent.id }
    }

    suspend fun setBubbleMotion(motion: BubbleMotion) {
        context.browserSettingsDataStore.edit { it[Keys.BUBBLE_MOTION] = motion.id }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.browserSettingsDataStore.edit {
            it[Keys.GLASS_OPACITY] = opacity.coerceIn(
                BrowserConstants.MIN_GLASS_OPACITY,
                BrowserConstants.MAX_GLASS_OPACITY
            )
        }
    }

    suspend fun setShowHeroBanner(show: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.SHOW_HERO_BANNER] = show }
    }

    suspend fun setShowStatusPills(show: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.SHOW_STATUS_PILLS] = show }
    }

    suspend fun setShowQuickAccess(show: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.SHOW_QUICK_ACCESS] = show }
    }

    suspend fun setShowRecentHistory(show: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.SHOW_RECENT_HISTORY] = show }
    }

    suspend fun setBypassAiBridgeEnabled(enabled: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.BYPASS_AI_BRIDGE_ENABLED] = enabled }
    }

    suspend fun setBypassAiBridgeAllSites(allSites: Boolean) {
        context.browserSettingsDataStore.edit { it[Keys.BYPASS_AI_BRIDGE_ALL_SITES] = allSites }
    }

    suspend fun resetAppearanceDefaults() {
        context.browserSettingsDataStore.edit {
            it[Keys.WALLPAPER] = AeroWallpaper.CLASSIC_MEADOW.id
            it[Keys.ACCENT] = AeroAccent.AERO_BLUE.id
            it[Keys.BUBBLE_MOTION] = BubbleMotion.ANIMATED.id
            it[Keys.GLASS_OPACITY] = BrowserConstants.DEFAULT_GLASS_OPACITY
            it[Keys.SHOW_HERO_BANNER] = true
            it[Keys.SHOW_STATUS_PILLS] = true
            it[Keys.SHOW_QUICK_ACCESS] = true
            it[Keys.SHOW_RECENT_HISTORY] = true
        }
    }

    suspend fun incrementTotalBlocked(delta: Int = 1) {
        if (delta <= 0) return
        context.browserSettingsDataStore.edit {
            val current = it[Keys.TOTAL_BLOCKED] ?: 0
            it[Keys.TOTAL_BLOCKED] = current + delta
        }
    }

    suspend fun resetBlockedCounter() {
        context.browserSettingsDataStore.edit { it[Keys.TOTAL_BLOCKED] = 0 }
    }
}
