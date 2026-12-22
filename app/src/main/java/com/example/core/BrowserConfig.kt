package com.example.core

/**
 * Search engine presets supported by Alter Browser.
 */
enum class SearchEngine(
    val id: String,
    val label: String,
    val queryUrlTemplate: String,
    val homeUrl: String
) {
    DUCKDUCKGO(
        id = "duckduckgo",
        label = "DuckDuckGo",
        queryUrlTemplate = "https://duckduckgo.com/?q=%s",
        homeUrl = "https://duckduckgo.com"
    ),
    GOOGLE(
        id = "google",
        label = "Google",
        queryUrlTemplate = "https://www.google.com/search?q=%s",
        homeUrl = "https://www.google.com"
    ),
    BING(
        id = "bing",
        label = "Bing",
        queryUrlTemplate = "https://www.bing.com/search?q=%s",
        homeUrl = "https://www.bing.com"
    ),
    STARTPAGE(
        id = "startpage",
        label = "Startpage",
        queryUrlTemplate = "https://www.startpage.com/do/search?q=%s",
        homeUrl = "https://www.startpage.com"
    ),
    ECOSIA(
        id = "ecosia",
        label = "Ecosia",
        queryUrlTemplate = "https://www.ecosia.org/search?q=%s",
        homeUrl = "https://www.ecosia.org"
    );

    companion object {
        fun fromId(id: String): SearchEngine = entries.find { it.id == id } ?: DUCKDUCKGO
    }
}

/**
 * Frutiger Aero wallpaper / daylight sky scene presets selectable in Customize.
 */
enum class AeroWallpaper(
    val id: String,
    val label: String,
    val description: String
) {
    CLASSIC_MEADOW("classic_meadow", "Classic Meadow", "Sky, bokeh & green hills"),
    WATER_SPLASH("water_splash", "Water Splash", "Crystal arc over grass"),
    AQUA_AURORA("aqua_aurora", "Aqua Aurora", "Luminous cyan hills"),
    MINT_HORIZON("mint_horizon", "Mint Horizon", "Spring teal rolling meadow"),
    GOLDEN_DAYLIGHT("golden_daylight", "Golden Sky", "Warm sunlight over hills");

    companion object {
        fun fromId(id: String): AeroWallpaper = entries.find { it.id == id } ?: CLASSIC_MEADOW
    }
}

/**
 * Frutiger Aero window title bar & glossy accent color presets.
 */
enum class AeroAccent(
    val id: String,
    val label: String,
    val topHex: Long,
    val upperMidHex: Long,
    val lowerMidHex: Long,
    val bottomHex: Long,
    val borderHex: Long
) {
    AERO_BLUE(
        id = "aero_blue",
        label = "Aero Blue",
        topHex = 0xFF6DC0FF,
        upperMidHex = 0xFF2F8FE8,
        lowerMidHex = 0xFF0F63BD,
        bottomHex = 0xFF094B97,
        borderHex = 0xFF0A4382
    ),
    EMERALD(
        id = "emerald",
        label = "Emerald",
        topHex = 0xFF8BE272,
        upperMidHex = 0xFF3FB82D,
        lowerMidHex = 0xFF228818,
        bottomHex = 0xFF16610D,
        borderHex = 0xFF12500B
    ),
    AQUA_TEAL(
        id = "aqua_teal",
        label = "Aqua Teal",
        topHex = 0xFF5EE0D6,
        upperMidHex = 0xFF1CAEA2,
        lowerMidHex = 0xFF0D7D75,
        bottomHex = 0xFF085A55,
        borderHex = 0xFF064642
    ),
    SAPPHIRE(
        id = "sapphire",
        label = "Sapphire",
        topHex = 0xFF88AFFF,
        upperMidHex = 0xFF3D70DE,
        lowerMidHex = 0xFF1E4BB5,
        bottomHex = 0xFF133387,
        borderHex = 0xFF0E2769
    );

    companion object {
        fun fromId(id: String): AeroAccent = entries.find { it.id == id } ?: AERO_BLUE
    }
}

/**
 * Ambient water bubble animation preference.
 */
enum class BubbleMotion(
    val id: String,
    val label: String
) {
    ANIMATED("animated", "Animated"),
    SUBTLE("subtle", "Subtle"),
    STATIC("static", "Static");

    companion object {
        fun fromId(id: String): BubbleMotion = entries.find { it.id == id } ?: ANIMATED
    }
}

/**
 * Browser configuration constants.
 */
object BrowserConstants {
    const val NEW_TAB_URL = "alter://home"
    const val MAX_HISTORY_ITEMS = 500
    const val MIN_TEXT_ZOOM = 75
    const val MAX_TEXT_ZOOM = 160
    const val DEFAULT_TEXT_ZOOM = 100
    const val MIN_GLASS_OPACITY = 0.68f
    const val MAX_GLASS_OPACITY = 0.96f
    const val DEFAULT_GLASS_OPACITY = 0.87f
    const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"
}

data class QuickDialPreset(
    val title: String,
    val url: String,
    val shortCode: String,
    val accentHex: Long
)

val DEFAULT_QUICK_DIALS = listOf(
    QuickDialPreset("Wikipedia", "https://en.wikipedia.org", "W", 0xFF3973A6),
    QuickDialPreset("DuckDuckGo", "https://duckduckgo.com", "DD", 0xFFDE5833),
    QuickDialPreset("MDN Web Docs", "https://developer.mozilla.org", "MD", 0xFF0B62B8),
    QuickDialPreset("OpenStreetMap", "https://www.openstreetmap.org", "OM", 0xFF2E9938),
    QuickDialPreset("GitHub", "https://github.com", "GH", 0xFF1F4E79),
    QuickDialPreset("Stack Overflow", "https://stackoverflow.com", "SO", 0xFFE67E22),
    QuickDialPreset("Internet Archive", "https://archive.org", "IA", 0xFF2C7A7B),
    QuickDialPreset("Reuters", "https://www.reuters.com", "RT", 0xFF0E7490)
)
