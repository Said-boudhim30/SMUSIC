package com.example.ui.navigation

object SmusicRoutes {
    // 4-step Onboarding
    const val ONBOARDING_WELCOME = "onboarding_welcome"
    const val ONBOARDING_THEME = "onboarding_theme"
    const val ONBOARDING_ARTISTS = "onboarding_artists"
    const val ONBOARDING_PERMISSIONS = "onboarding_permissions"

    // 5 Core Bottom Tabs
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val RADIO = "radio"
    const val LIBRARY = "library"
    const val PROFILE = "profile"

    // Detail & Builder Screens
    const val SMART_PLAYLIST_BUILDER = "smart_playlist_builder"
    const val ALBUM_DETAIL = "album_detail"
    const val ARTIST_PROFILE = "artist_profile"

    // Fullscreen Player & Tools
    const val NOW_PLAYING = "now_playing"
    const val LYRICS = "lyrics"
    const val QUEUE = "queue"
    const val VISUALIZER = "visualizer"
    const val DRIVING_MODE = "driving_mode"
    const val SLEEP_TIMER = "sleep_timer"

    // Settings Hub & 19 Sub-screens
    const val SETTINGS_HUB = "settings_hub"
    const val SETTINGS_APPEARANCE = "settings_appearance"
    const val SETTINGS_PLAYER_DESIGN = "settings_player_design"
    const val SETTINGS_HOME_NAV = "settings_home_nav"
    const val SETTINGS_AUDIO_PLAYBACK = "settings_audio_playback"
    const val SETTINGS_PRO_AUDIO = "settings_pro_audio"
    const val SETTINGS_LYRICS_VISUALS = "settings_lyrics_visuals"
    const val SETTINGS_LANGUAGES = "settings_languages"
    const val SETTINGS_SENSORS = "settings_sensors"
    const val SETTINGS_MOTION = "settings_motion"
    const val SETTINGS_TECHNICAL = "settings_technical"
    const val SETTINGS_LOCAL_SCANNER = "settings_local_scanner"
    const val SETTINGS_WIDGETS = "settings_widgets"
    const val SETTINGS_CAST_DEVICES = "settings_cast_devices"
    const val SETTINGS_SMARTWATCH = "settings_smartwatch"
    const val SETTINGS_SHARE_CARD = "settings_share_card"
    const val SETTINGS_ACCESSIBILITY = "settings_accessibility"
    const val SETTINGS_PRIVACY = "settings_privacy"
    const val SETTINGS_PERMISSIONS = "settings_permissions"
    const val SETTINGS_ABOUT = "settings_about"
}

sealed interface SmusicDestination {
    val routeKey: String

    data class Simple(override val routeKey: String) : SmusicDestination
    data class AlbumDetail(val albumId: String) : SmusicDestination {
        override val routeKey: String = SmusicRoutes.ALBUM_DETAIL
    }
    data class ArtistProfile(val artistId: String) : SmusicDestination {
        override val routeKey: String = SmusicRoutes.ARTIST_PROFILE
    }
}
