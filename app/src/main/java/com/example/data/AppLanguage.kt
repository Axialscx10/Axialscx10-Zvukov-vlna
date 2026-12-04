package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class ResolvedLanguage {
    SK, EN, DE, CS
}

enum class AppLanguage(val code: String, val displayName: String, val flag: String) {
    SYSTEM("SYSTEM", "Auto", "🌐"),
    ENGLISH("en", "English", "🇬🇧"),
    GERMAN("de", "Deutsch", "🇩🇪"),
    SLOVAK("sk", "Slovenčina", "🇸🇰"),
    CZECH("cs", "Čeština", "🇨🇿");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
    }
}

@Immutable
data class AppStringsBundle(
    val lang: ResolvedLanguage,

    // Bottom Navigation
    val navHome: String,
    val navExplore: String,
    val navLibrary: String,
    val navSettings: String,

    // Now Playing Screen
    val nowPlayingTitle: String,
    val playingFrom: String,
    val tabUpcoming: String,
    val tabLyrics: String,
    val tabSimilar: String,
    val emptyLyrics: String,
    val noTrackPlaying: String,

    // Settings Screen
    val settingsTitle: String,
    val sectionLanguage: String,
    val sectionTheme: String,
    val sectionStreaming: String,
    val sectionOffline: String,
    val sectionAbout: String,
    val simpleModeTitle: String,
    val simpleModeSubtitle: String,
    val wifiStreamingTitle: String,
    val cellularStreamingTitle: String,
    val serverLogoutButton: String,
    val serverConnected: String,
    val serverDisconnected: String,

    // General & Dialogs
    val searchPlaceholder: String,
    val quickPicks: String,
    val playAll: String,
    val favoriteTracks: String,
    val recentHistory: String,
    val offlineCacheTitle: String,
    val autoEqTitle: String,
    val equalizerTitle: String,
    val sleepTimerTitle: String
) {
    /**
     * Inline localized string selector supporting Slovak, English, German, and Czech.
     * Recomposition happens automatically whenever [LocalAppStrings] changes.
     */
    fun t(sk: String, en: String, de: String = en, cs: String = sk): String = when (lang) {
        ResolvedLanguage.SK -> sk
        ResolvedLanguage.EN -> en
        ResolvedLanguage.DE -> de
        ResolvedLanguage.CS -> cs
    }

    /** Translates server/collection kind labels ("Žáner", "Album", "Interpret", "Playlist", "Obľúbené"). */
    fun localizeKind(kind: String): String = when (kind.trim().lowercase(Locale.ROOT)) {
        "žáner", "genre" -> t("Žáner", "Genre", "Genre", "Žánr")
        "album" -> t("Album", "Album", "Album", "Album")
        "interpret", "artist" -> t("Interpret", "Artist", "Künstler", "Interpret")
        "playlist" -> "Playlist"
        "obľúbené", "favorites", "liked songs" -> t("Obľúbené", "Favorites", "Favoriten", "Oblíbené")
        "zbierka", "collection" -> t("Zbierka", "Collection", "Sammlung", "Sbírka")
        else -> kind
    }

    /** Translates dynamic library/home filter chip IDs while keeping internal state keys stable. */
    fun localizeChip(id: String): String = when (id) {
        "Všetko" -> t("Všetko", "All", "Alle", "Vše")
        "Skladby" -> t("Skladby", "Songs", "Titel", "Skladby")
        "Albumy" -> t("Albumy", "Albums", "Alben", "Alba")
        "Interpreti" -> t("Interpreti", "Artists", "Künstler", "Interpreti")
        "Žánre" -> t("Žánre", "Genres", "Genres", "Žánry")
        "Playlisty" -> t("Playlisty", "Playlists", "Playlists", "Playlisty")
        "Obľúbené" -> t("Obľúbené", "Favorites", "Favoriten", "Oblíbené")
        "Stiahnuté" -> t("Stiahnuté", "Downloads", "Downloads", "Stažené")
        "História" -> t("História", "History", "Verlauf", "Historie")
        else -> id
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings.forLanguage("SYSTEM") }

object AppStrings {
    private val slovakBundle = AppStringsBundle(
        lang = ResolvedLanguage.SK,
        navHome = "Domov",
        navExplore = "Objavuj",
        navLibrary = "Knižnica",
        navSettings = "Nastavenia",
        nowPlayingTitle = "Práve hrá",
        playingFrom = "Prehráva sa z: ",
        tabUpcoming = "ĎALŠIE",
        tabLyrics = "TEXT",
        tabSimilar = "PODOBNÉ",
        emptyLyrics = "Pre túto skladbu nie je k dispozícii žiadny text.",
        noTrackPlaying = "Žiadna vybraná skladba",
        settingsTitle = "Nastavenia a kvalita",
        sectionLanguage = "Jazyk aplikácie",
        sectionTheme = "Motív aplikácie",
        sectionStreaming = "Kvalita streamovania",
        sectionOffline = "Lokálna vyrovnávacia pamäť a stiahnuté",
        sectionAbout = "O aplikácii SoundWave",
        simpleModeTitle = "Zjednodušené rozhranie",
        simpleModeSubtitle = "Skryje technické detaily a zobrazí iba to najdôležitejšie",
        wifiStreamingTitle = "Streamovanie cez Wi-Fi",
        cellularStreamingTitle = "Mobilné dáta a transkódovanie",
        serverLogoutButton = "Odhlásiť sa zo servera",
        serverConnected = "Pripojené k serveru",
        serverDisconnected = "Nepripojené",
        searchPlaceholder = "Hľadaj skladby, albumy, interpretov…",
        quickPicks = "Rýchly výber",
        playAll = "Prehrať všetko",
        favoriteTracks = "Obľúbené skladby",
        recentHistory = "Nedávno prehrávané",
        offlineCacheTitle = "Smart Offline Cache",
        autoEqTitle = "AutoEQ Kalibrácia slúchadiel",
        equalizerTitle = "10-pásmový DSP Ekvalizér",
        sleepTimerTitle = "Časovač spánku"
    )

    private val englishBundle = AppStringsBundle(
        lang = ResolvedLanguage.EN,
        navHome = "Home",
        navExplore = "Explore",
        navLibrary = "Library",
        navSettings = "Settings",
        nowPlayingTitle = "Now Playing",
        playingFrom = "Playing from: ",
        tabUpcoming = "UP NEXT",
        tabLyrics = "LYRICS",
        tabSimilar = "RELATED",
        emptyLyrics = "No lyrics available for this track.",
        noTrackPlaying = "No track selected",
        settingsTitle = "Settings & Quality",
        sectionLanguage = "App Language",
        sectionTheme = "App Theme",
        sectionStreaming = "Streaming Quality",
        sectionOffline = "Local Cache & Downloads",
        sectionAbout = "About SoundWave",
        simpleModeTitle = "Simple Interface",
        simpleModeSubtitle = "Hide advanced audiophile controls for a clean experience",
        wifiStreamingTitle = "Wi-Fi Streaming",
        cellularStreamingTitle = "Cellular Data & Transcoding",
        serverLogoutButton = "Sign out of server",
        serverConnected = "Connected to server",
        serverDisconnected = "Disconnected",
        searchPlaceholder = "Search songs, albums, artists…",
        quickPicks = "Quick Picks",
        playAll = "Play all",
        favoriteTracks = "Liked Songs",
        recentHistory = "Recently Played",
        offlineCacheTitle = "Smart Offline Cache",
        autoEqTitle = "AutoEQ Headphone Calibration",
        equalizerTitle = "10-Band DSP Equalizer",
        sleepTimerTitle = "Sleep Timer"
    )

    private val germanBundle = AppStringsBundle(
        lang = ResolvedLanguage.DE,
        navHome = "Start",
        navExplore = "Entdecken",
        navLibrary = "Mediathek",
        navSettings = "Einstellungen",
        nowPlayingTitle = "Aktuelle Wiedergabe",
        playingFrom = "Wiedergabe aus: ",
        tabUpcoming = "NÄCHSTE",
        tabLyrics = "SONGTEXT",
        tabSimilar = "ÄHNLICHE",
        emptyLyrics = "Für diesen Titel ist kein Songtext verfügbar.",
        noTrackPlaying = "Kein Titel ausgewählt",
        settingsTitle = "Einstellungen & Qualität",
        sectionLanguage = "App-Sprache",
        sectionTheme = "App-Design",
        sectionStreaming = "Streaming-Qualität",
        sectionOffline = "Lokaler Cache & Downloads",
        sectionAbout = "Über SoundWave",
        simpleModeTitle = "Vereinfachte Oberfläche",
        simpleModeSubtitle = "Blendet komplexe audiophile Optionen für eine klare Ansicht aus",
        wifiStreamingTitle = "WLAN-Streaming",
        cellularStreamingTitle = "Mobile Daten & Transkodierung",
        serverLogoutButton = "Vom Server abmelden",
        serverConnected = "Mit Server verbunden",
        serverDisconnected = "Nicht verbunden",
        searchPlaceholder = "Titel, Alben, Künstler suchen…",
        quickPicks = "Schnellauswahl",
        playAll = "Alle abspielen",
        favoriteTracks = "Lieblingstitel",
        recentHistory = "Zuletzt gespielt",
        offlineCacheTitle = "Smart Offline-Cache",
        autoEqTitle = "AutoEQ Kopfhörer-Kalibrierung",
        equalizerTitle = "10-Band DSP-Equalizer",
        sleepTimerTitle = "Sleep-Timer"
    )

    private val czechBundle = AppStringsBundle(
        lang = ResolvedLanguage.CS,
        navHome = "Domů",
        navExplore = "Objevuj",
        navLibrary = "Knihovna",
        navSettings = "Nastavení",
        nowPlayingTitle = "Právě hraje",
        playingFrom = "Přehrává se z: ",
        tabUpcoming = "DALŠÍ",
        tabLyrics = "TEXT",
        tabSimilar = "PODOBNÉ",
        emptyLyrics = "Pro tuto skladbu není k dispozici žádný text.",
        noTrackPlaying = "Žádná vybraná skladba",
        settingsTitle = "Nastavení a kvalita",
        sectionLanguage = "Jazyk aplikace",
        sectionTheme = "Motiv aplikace",
        sectionStreaming = "Kvalita streamování",
        sectionOffline = "Místní mezipaměť a stažené",
        sectionAbout = "O aplikaci SoundWave",
        simpleModeTitle = "Zjednodušené rozhraní",
        simpleModeSubtitle = "Skryje technické detaily a zobrazí jen to podstatné",
        wifiStreamingTitle = "Streamování přes Wi-Fi",
        cellularStreamingTitle = "Mobilní data a překódování",
        serverLogoutButton = "Odhlásit se ze serveru",
        serverConnected = "Připojeno k serveru",
        serverDisconnected = "Nepřipojeno",
        searchPlaceholder = "Hledej skladby, alba, interprety…",
        quickPicks = "Rychlý výběr",
        playAll = "Přehrát vše",
        favoriteTracks = "Oblíbené skladby",
        recentHistory = "Nedávno přehrávané",
        offlineCacheTitle = "Smart Offline Cache",
        autoEqTitle = "AutoEQ Kalibrace sluchátek",
        equalizerTitle = "10pásmový DSP Ekvalizér",
        sleepTimerTitle = "Časovač spánku"
    )

    fun forLanguage(langCode: String, systemLocaleOverride: String? = null): AppStringsBundle {
        val rawCode = if (langCode.equals("SYSTEM", ignoreCase = true) || langCode.isBlank()) {
            systemLocaleOverride?.takeIf { it.isNotBlank() }
                ?: Locale.getDefault().language
        } else {
            langCode
        }
        val effectiveCode = rawCode.trim().lowercase(Locale.ROOT).substringBefore('-').substringBefore('_')
        return when (effectiveCode) {
            "sk" -> slovakBundle
            "cs" -> czechBundle
            "de" -> germanBundle
            "en" -> englishBundle
            else -> englishBundle
        }
    }
}
