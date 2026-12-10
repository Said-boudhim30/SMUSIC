package com.example.data

import androidx.annotation.DrawableRes
import com.squareup.moshi.JsonClass

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

enum class SeedColorPreset(val label: String, val hex: Long) {
    SAGE_ORGANIC("Sage Forest", 0xFF3F624D),
    TERRACOTTA_CLAY("Terracotta", 0xFFC86D51),
    OCEAN_SLATE("Ocean Slate", 0xFF2D5E73),
    AMBER_GOLD("Warm Amber", 0xFF9E6B24),
    LAVENDER_MIST("Muted Plum", 0xFF6B537B),
    DYNAMIC_TRACK("Dynamic Track", 0xFF3F624D)
}

enum class ContrastLevel { STANDARD, MEDIUM, HIGH }

enum class TypographyPreset { ORGANIC_SANS, GEOMETRIC_OUTFIT, EDITORIAL_SERIF, STUDIO_MONO }

enum class SeekbarStyle { WAVY, PILL, THIN }

enum class VisualizerStyle { BARS, WAVE, ORB, PARTICLES }

enum class NowPlayingLayout { MATERIAL_YOU, FULL_BLEED, COMPACT }

enum class DynamicColorEngine { ALBUM_ART, SYSTEM_WALLPAPER, CUSTOM_PALETTE }

enum class GridDensity { COMPACT, STANDARD, LARGE }

enum class TransitionStyle { SHARED_AXIS, CONTAINER_MORPH, FADE_THROUGH }

enum class AudioQuality { AUTO, HIGH_320, LOSSLESS }

enum class AudioEngineBackend { MEDIA3_EXOPLAYER, AAUDIO, OPENSL_ES }

enum class LyricsAlignment { LEFT, CENTER }

enum class WidgetBgStyle { TONAL, FROSTED, DARK }

enum class AppLanguage(val code: String, val displayName: String, val isRtl: Boolean) {
    EN("en", "English", false),
    FR("fr", "Français", false),
    AR("ar", "العربية", true),
    ES("es", "Español", false)
}

enum class TabDestination(val route: String) {
    HOME("home"),
    EXPLORE("explore"),
    RADIO("radio"),
    LIBRARY("library"),
    PROFILE("profile")
}

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: String,
    val artistId: String,
    val durationMs: Long,
    val mood: String,
    val genre: String,
    val bpm: Int,
    val bitrateKbps: Int,
    val format: String,
    val uri: String,
    @DrawableRes val artworkRes: Int,
    val seedColorHex: Long,
    val isLocal: Boolean = false,
    val isPodcast: Boolean = false,
    val isRadio: Boolean = false,
    val year: Int = 2026,
    val trackNumber: Int = 1,
    val composer: String = "",
    val lyrics: List<LyricLine> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TrackMetadataOverride(
    val trackId: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val year: Int = 2026,
    val trackNumber: Int = 1,
    val composer: String = "",
    val lyricsText: String = ""
)

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val artistId: String,
    val year: Int,
    val genre: String,
    @DrawableRes val artworkRes: Int,
    val seedColorHex: Long
)

data class Artist(
    val id: String,
    val name: String,
    val genre: String,
    val monthlyListeners: String,
    val bio: String,
    @DrawableRes val artworkRes: Int,
    val seedColorHex: Long
)

data class RadioStation(
    val id: String,
    val name: String,
    val tagline: String,
    val genre: String,
    val frequency: String,
    val streamUrl: String,
    val fallbackAudioKey: String,
    @DrawableRes val artworkRes: Int,
    val seedColorHex: Long
)

data class PodcastShow(
    val id: String,
    val title: String,
    val host: String,
    val category: String,
    val description: String,
    @DrawableRes val artworkRes: Int,
    val episodes: List<Track>
)

data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val trackIds: List<String>,
    val isSmart: Boolean = false,
    val smartRule: SmartRule? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class SmartRule(
    val name: String = "Focus Flow",
    val moodFilter: String = "All",
    val genreFilter: String = "All",
    val minBpm: Int = 60,
    val maxBpm: Int = 180,
    val localOnly: Boolean = false,
    val autoUpdate: Boolean = true,
    val maxTracks: Int = 25
)

@JsonClass(generateAdapter = true)
data class AppSettings(
    val onboardingCompleted: Boolean = false,
    val selectedArtistIds: List<String> = emptyList(),
    val themeMode: String = ThemeMode.SYSTEM.name,
    val seedColorPreset: String = SeedColorPreset.SAGE_ORGANIC.name,
    val dynamicColorEngine: String = DynamicColorEngine.ALBUM_ART.name,
    val contrastLevel: String = ContrastLevel.STANDARD.name,
    val typographyPreset: String = TypographyPreset.ORGANIC_SANS.name,
    val seekbarStyle: String = SeekbarStyle.WAVY.name,
    val nowPlayingLayout: String = NowPlayingLayout.MATERIAL_YOU.name,
    val cornerRadiusDp: Float = 24f,
    val swipeArtworkToSkip: Boolean = true,
    val language: String = AppLanguage.EN.name,
    val autoTranslateLyrics: Boolean = false,
    val lyricsTargetLanguage: String = AppLanguage.EN.name,
    val transliterateScripts: Boolean = false,
    val visualizerStyle: String = VisualizerStyle.BARS.name,
    val showMoodChips: Boolean = true,
    val showQuickPicks: Boolean = true,
    val showMadeForYou: Boolean = true,
    val showRecentlyPlayed: Boolean = true,
    val showRadioSpotlight: Boolean = true,
    val homeSectionOrder: List<String> = listOf("MOODS", "QUICK_PICKS", "MADE_FOR_YOU", "RECENTLY_PLAYED", "RADIO"),
    val gridDensity: String = GridDensity.STANDARD.name,
    val showNavLabels: Boolean = true,
    val visibleTabs: List<String> = listOf(
        TabDestination.HOME.name,
        TabDestination.EXPLORE.name,
        TabDestination.RADIO.name,
        TabDestination.LIBRARY.name,
        TabDestination.PROFILE.name
    ),
    val recentSearches: List<String> = listOf("Ambient", "Terracotta", "Focus"),
    val streamingQuality: String = AudioQuality.LOSSLESS.name,
    val downloadQuality: String = AudioQuality.HIGH_320.name,
    val gaplessPlayback: Boolean = true,
    val crossfadeSeconds: Int = 4,
    val playbackSpeed: Float = 1.0f,
    val normalizeVolume: Boolean = true,
    val autoplaySimilar: Boolean = true,
    val eqEnabled: Boolean = true,
    val eqQuick5BandMode: Boolean = false,
    val eqPreset: String = "Warm Sage",
    val eqBandsDb: List<Float> = listOf(1.5f, 2.0f, 1.0f, 0.0f, -0.5f, 0.5f, 1.5f, 2.0f, 1.5f, 1.0f),
    val preampDb: Float = 0f,
    val stereoBalance: Float = 0f,
    val bassBoostStrength: Int = 250,
    val virtualizerStrength: Int = 200,
    val usbDacBitPerfect: Boolean = false,
    val dacSampleRateHz: Int = 96000,
    val lyricsAutoScroll: Boolean = true,
    val lyricsFontSizeSp: Float = 22f,
    val lyricsAlignment: String = LyricsAlignment.LEFT.name,
    val lyricsBoldActive: Boolean = true,
    val lyricsShowTranslations: Boolean = false,
    val lyricsTranslucentBackdrop: Boolean = true,
    val visualizerPeakHold: Boolean = true,
    val shakeToSkip: Boolean = false,
    val shakeSensitivity: Float = 0.6f,
    val flipToPause: Boolean = false,
    val gyroCoverTilt: Boolean = true,
    val proximityPocketMode: Boolean = false,
    val autoPauseEarbudsRemoved: Boolean = true,
    val resumeOnBluetooth: Boolean = true,
    val doubleTapSeekSeconds: Int = 10,
    val transitionStyle: String = TransitionStyle.SHARED_AXIS.name,
    val animationScale: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val highRefresh120Hz: Boolean = true,
    val springPhysicsBounce: Boolean = true,
    val albumArtMorphing: Boolean = true,
    val audioBackend: String = AudioEngineBackend.MEDIA3_EXOPLAYER.name,
    val audioBufferMs: Int = 2500,
    val hardwareOffload: Boolean = true,
    val preloadNextTrack: Boolean = true,
    val cacheLimitMb: Int = 512,
    val wifiOnlyDownloads: Boolean = true,
    val autoDownloadLiked: Boolean = false,
    val scannedFolders: List<String> = listOf("Music", "Downloads"),
    val ignoreShortClipsSec: Int = 30,
    val skipVoiceNotes: Boolean = true,
    val compactNotification: Boolean = false,
    val lockscreenArtwork: Boolean = true,
    val lockscreenSeekbar: Boolean = true,
    val lockscreenFavoriteBtn: Boolean = true,
    val widgetTransparency: Float = 0.9f,
    val widgetMatchWallpaper: Boolean = true,
    val widgetBgStyle: String = WidgetBgStyle.TONAL.name,
    val multiRoomGrouped: Boolean = false,
    val watchAutoSyncLiked: Boolean = true,
    val watchWifiDownload: Boolean = true,
    val watchMediaTile: Boolean = true,
    val hapticFeedback: Boolean = true,
    val beatSyncedHaptics: Boolean = false,
    val monoAudio: Boolean = false,
    val highContrastOutlines: Boolean = false,
    val talkbackHints: Boolean = true,
    val extraTouchTargets: Boolean = false,
    val scrobbleHistoryEnabled: Boolean = true,
    val privateSession: Boolean = false,
    val pauseHistory: Boolean = false,
    val pauseSearchHistory: Boolean = false,
    val lastFmScrobble: Boolean = false,
    val listenBrainzScrobble: Boolean = false,
    val autoBackupSync: Boolean = true,
    val showFormatBadges: Boolean = true,
    val artworkGlowEnabled: Boolean = true,
    val sleepTimerFadeOut: Boolean = true,
    val sleepTimerDimScreen: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ListeningStats(
    val totalMinutes: Int = 142,
    val tracksPlayed: Int = 38,
    val topGenre: String = "Organic Ambient",
    val topMood: String = "Focus",
    val genreBreakdown: Map<String, Int> = mapOf(
        "Ambient" to 42,
        "Acoustic" to 28,
        "Synth" to 19,
        "Lo-Fi" to 11
    )
)

@JsonClass(generateAdapter = true)
data class SignedEnvelope(
    val payloadJson: String,
    val hmac: String,
    val schemaVersion: Int = 1
)

@JsonClass(generateAdapter = true)
data class SmusicBackupBundle(
    val appName: String,
    val ownerName: String,
    val ownerEmail: String,
    val exportedAtMs: Long,
    val settings: AppSettings,
    val stats: ListeningStats,
    val likedTrackIds: List<String>,
    val smartRules: List<SmartRule>
)
