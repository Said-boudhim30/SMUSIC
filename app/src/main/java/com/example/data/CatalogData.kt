package com.example.data

import com.example.R

object CatalogData {
    val artForest = R.drawable.img_album_forest_echoes_1796851429982
    val artTerracotta = R.drawable.img_album_terracotta_dusk_1796851429665
    val artMidnight = R.drawable.img_album_midnight_synth_1796851430161
    val artStudioBanner = R.drawable.img_hero_radio_studio_1796851431484

    val moods = listOf("All", "Focus", "Chill", "Energize", "Late Night", "Acoustic")

    val artists = listOf(
        Artist(
            id = "art_noor",
            name = "Noor & The Pines",
            genre = "Organic Ambient",
            monthlyListeners = "1.4M monthly listeners",
            bio = "Acoustic field recordings woven into warm analog tape loops from cedar forests.",
            artworkRes = artForest,
            seedColorHex = 0xFF3F624D
        ),
        Artist(
            id = "art_tarik",
            name = "Tarik El-Mansour",
            genre = "Mediterranean Soul",
            monthlyListeners = "980K monthly listeners",
            bio = "Oud, nylon strings, and sunlit courtyard percussion recorded on quarter-inch tape.",
            artworkRes = artTerracotta,
            seedColorHex = 0xFFC86D51
        ),
        Artist(
            id = "art_kora",
            name = "Kora Modular",
            genre = "Nocturnal Synth",
            monthlyListeners = "2.1M monthly listeners",
            bio = "Warm Buchla and Moog harmonic arpeggios sculpted for deep focus and night drives.",
            artworkRes = artMidnight,
            seedColorHex = 0xFF3E5266
        ),
        Artist(
            id = "art_linnea",
            name = "Linnea Sol",
            genre = "Lo-Fi Acoustic",
            monthlyListeners = "760K monthly listeners",
            bio = "Felt piano, warm tube preamps, and rain-soaked vinyl textures.",
            artworkRes = artForest,
            seedColorHex = 0xFF5D7052
        )
    )

    val albums = listOf(
        Album(
            id = "alb_canopy",
            title = "Canopy Resonance",
            artist = "Noor & The Pines",
            artistId = "art_noor",
            year = 2026,
            genre = "Organic Ambient",
            artworkRes = artForest,
            seedColorHex = 0xFF3F624D
        ),
        Album(
            id = "alb_courtyard",
            title = "Terracotta Dusk",
            artist = "Tarik El-Mansour",
            artistId = "art_tarik",
            year = 2025,
            genre = "Mediterranean Soul",
            artworkRes = artTerracotta,
            seedColorHex = 0xFFC86D51
        ),
        Album(
            id = "alb_modular",
            title = "Patchwork After Midnight",
            artist = "Kora Modular",
            artistId = "art_kora",
            year = 2026,
            genre = "Nocturnal Synth",
            artworkRes = artMidnight,
            seedColorHex = 0xFF3A4E61
        )
    )

    fun buildTracks(audioUriMap: Map<String, String>): List<Track> = listOf(
        Track(
            id = "trk_01",
            title = "Morning Canopy",
            artist = "Noor & The Pines",
            album = "Canopy Resonance",
            albumId = "alb_canopy",
            artistId = "art_noor",
            durationMs = 192_000L,
            mood = "Focus",
            genre = "Ambient",
            bpm = 84,
            bitrateKbps = 1411,
            format = "FLAC",
            uri = audioUriMap["track_morning_canopy.wav"].orEmpty(),
            artworkRes = artForest,
            seedColorHex = 0xFF3F624D,
            lyrics = listOf(
                LyricLine(0L, "Mist lifts slowly from the cedar floor"),
                LyricLine(2500L, "Warm amber light across the mossy stone"),
                LyricLine(5000L, "Every leaf keeps time with quiet breath"),
                LyricLine(7500L, "Nothing hurried, nothing left behind"),
                LyricLine(10000L, "Canopy opens to the morning sky")
            )
        ),
        Track(
            id = "trk_02",
            title = "Terracotta Dusk",
            artist = "Tarik El-Mansour",
            album = "Terracotta Dusk",
            albumId = "alb_courtyard",
            artistId = "art_tarik",
            durationMs = 214_000L,
            mood = "Chill",
            genre = "Acoustic",
            bpm = 92,
            bitrateKbps = 960,
            format = "FLAC",
            uri = audioUriMap["track_terracotta_dusk.wav"].orEmpty(),
            artworkRes = artTerracotta,
            seedColorHex = 0xFFC86D51,
            lyrics = listOf(
                LyricLine(0L, "Golden arches hold the fading sun"),
                LyricLine(2500L, "Clay walls breathing out the afternoon"),
                LyricLine(5000L, "Strings of cedar singing in the yard"),
                LyricLine(7500L, "Ocean breeze across the olive leaves"),
                LyricLine(10000L, "Evening settles softly on the stone")
            )
        ),
        Track(
            id = "trk_03",
            title = "Sage Rain",
            artist = "Linnea Sol",
            album = "Canopy Resonance",
            albumId = "alb_canopy",
            artistId = "art_linnea",
            durationMs = 178_000L,
            mood = "Chill",
            genre = "Lo-Fi",
            bpm = 72,
            bitrateKbps = 320,
            format = "AAC",
            uri = audioUriMap["track_sage_rain.wav"].orEmpty(),
            artworkRes = artForest,
            seedColorHex = 0xFF5D7052,
            lyrics = listOf(
                LyricLine(0L, "Silver droplets tapping on the glass"),
                LyricLine(2500L, "Felt hammers falling gentle on the keys"),
                LyricLine(5000L, "Steam rises from an earthenware cup"),
                LyricLine(7500L, "Static crackles like a winter hearth"),
                LyricLine(10000L, "Quiet hours drifting into night")
            )
        ),
        Track(
            id = "trk_04",
            title = "Modular Horizon",
            artist = "Kora Modular",
            album = "Patchwork After Midnight",
            albumId = "alb_modular",
            artistId = "art_kora",
            durationMs = 246_000L,
            mood = "Energize",
            genre = "Synth",
            bpm = 116,
            bitrateKbps = 1411,
            format = "WAV",
            uri = audioUriMap["track_midnight_modular.wav"].orEmpty(),
            artworkRes = artMidnight,
            seedColorHex = 0xFF3E5266,
            lyrics = listOf(
                LyricLine(0L, "Copper cables glowing in the dark"),
                LyricLine(2500L, "Voltage rising through the filter sweep"),
                LyricLine(5000L, "Analog pulse beneath the open stars"),
                LyricLine(7500L, "Harmonics climbing to the silver ridge"),
                LyricLine(10000L, "Night highway humming in steady 4/4")
            )
        ),
        Track(
            id = "trk_05",
            title = "Atlas Courtyard",
            artist = "Tarik El-Mansour",
            album = "Terracotta Dusk",
            albumId = "alb_courtyard",
            artistId = "art_tarik",
            durationMs = 205_000L,
            mood = "Acoustic",
            genre = "Acoustic",
            bpm = 98,
            bitrateKbps = 1120,
            format = "FLAC",
            uri = audioUriMap["track_atlas_breeze.wav"].orEmpty(),
            artworkRes = artTerracotta,
            seedColorHex = 0xFFB85C42,
            lyrics = listOf(
                LyricLine(0L, "Footsteps echo down the painted lane"),
                LyricLine(2500L, "Mint and cedar drifting in the air"),
                LyricLine(5000L, "Hand drums keeping an ancient groove"),
                LyricLine(7500L, "Shadows lengthen by the fountain wall"),
                LyricLine(10000L, "Stars awaken over warm red earth")
            )
        ),
        Track(
            id = "trk_06",
            title = "Velvet Vacuum Tubes",
            artist = "Kora Modular",
            album = "Patchwork After Midnight",
            albumId = "alb_modular",
            artistId = "art_kora",
            durationMs = 228_000L,
            mood = "Late Night",
            genre = "Synth",
            bpm = 80,
            bitrateKbps = 1411,
            format = "FLAC",
            uri = audioUriMap["track_velvet_vinyl.wav"].orEmpty(),
            artworkRes = artMidnight,
            seedColorHex = 0xFF7B573C,
            lyrics = listOf(
                LyricLine(0L, "Amber filaments warming up the room"),
                LyricLine(2500L, "Needle drops into a silent groove"),
                LyricLine(5000L, "Sub-bass rolling like a distant tide"),
                LyricLine(7500L, "Midnight settles into velvet tones"),
                LyricLine(10000L, "Pure resonance until the break of day")
            )
        )
    )

    val radioStations = listOf(
        RadioStation(
            id = "rad_sage_fm",
            name = "SMUSIC Ambient Sanctuary",
            tagline = "24/7 Lossless Organic Soundscapes",
            genre = "Ambient",
            frequency = "98.4 Hi-Res",
            streamUrl = "https://stream.radioparadise.com/aac-320",
            fallbackAudioKey = "track_radio_lounge.wav",
            artworkRes = artForest,
            seedColorHex = 0xFF3F624D
        ),
        RadioStation(
            id = "rad_terracotta",
            name = "Mediterranean Courtyard FM",
            tagline = "Warm Acoustic, Oud & Sunset Soul",
            genre = "Acoustic",
            frequency = "102.1 Studio",
            streamUrl = "https://stream.radioparadise.com/mellow-320",
            fallbackAudioKey = "track_terracotta_dusk.wav",
            artworkRes = artTerracotta,
            seedColorHex = 0xFFC86D51
        ),
        RadioStation(
            id = "rad_midnight",
            name = "Nocturne Modular Radio",
            tagline = "Analog Synths & Deep Focus Beats",
            genre = "Electronic",
            frequency = "106.8 Live",
            streamUrl = "https://stream.radioparadise.com/eclectic-320",
            fallbackAudioKey = "track_midnight_modular.wav",
            artworkRes = artMidnight,
            seedColorHex = 0xFF3E5266
        )
    )

    fun buildPodcasts(audioUriMap: Map<String, String>): List<PodcastShow> = listOf(
        PodcastShow(
            id = "pod_analog",
            title = "The Analog Listening Room",
            host = "SAID BOUDHIM & Guests",
            category = "Audio Engineering",
            description = "Deep dives into tube amplification, Material acoustics, and lossless mastering.",
            artworkRes = artStudioBanner,
            episodes = listOf(
                Track(
                    id = "ep_01",
                    title = "Ep 14: Why Warm Sound Matters",
                    artist = "The Analog Listening Room",
                    album = "Season 2",
                    albumId = "pod_analog",
                    artistId = "art_noor",
                    durationMs = 1860_000L,
                    mood = "Focus",
                    genre = "Podcast",
                    bpm = 90,
                    bitrateKbps = 256,
                    format = "AAC",
                    uri = audioUriMap["track_podcast_intro.wav"].orEmpty(),
                    artworkRes = artStudioBanner,
                    seedColorHex = 0xFF3F624D,
                    isPodcast = true,
                    lyrics = listOf(
                        LyricLine(0L, "Welcome back to The Analog Listening Room."),
                        LyricLine(3500L, "Today we explore harmonic warmth and psychoacoustics."),
                        LyricLine(7000L, "How room acoustics shape our emotional focus.")
                    )
                ),
                Track(
                    id = "ep_02",
                    title = "Ep 15: Field Recording in the Atlas",
                    artist = "The Analog Listening Room",
                    album = "Season 2",
                    albumId = "pod_analog",
                    artistId = "art_tarik",
                    durationMs = 2140_000L,
                    mood = "Chill",
                    genre = "Podcast",
                    bpm = 90,
                    bitrateKbps = 256,
                    format = "AAC",
                    uri = audioUriMap["track_atlas_breeze.wav"].orEmpty(),
                    artworkRes = artTerracotta,
                    seedColorHex = 0xFFC86D51,
                    isPodcast = true
                )
            )
        ),
        PodcastShow(
            id = "pod_synth",
            title = "Modular Patch Notes",
            host = "Kora Modular",
            category = "Electronic Craft",
            description = "Behind the patch cables of contemporary ambient and electronic producers.",
            artworkRes = artMidnight,
            episodes = listOf(
                Track(
                    id = "ep_03",
                    title = "Ep 08: Tape Loops & Generative Rhythm",
                    artist = "Modular Patch Notes",
                    album = "Season 1",
                    albumId = "pod_synth",
                    artistId = "art_kora",
                    durationMs = 1520_000L,
                    mood = "Late Night",
                    genre = "Podcast",
                    bpm = 110,
                    bitrateKbps = 256,
                    format = "AAC",
                    uri = audioUriMap["track_midnight_modular.wav"].orEmpty(),
                    artworkRes = artMidnight,
                    seedColorHex = 0xFF3E5266,
                    isPodcast = true
                )
            )
        )
    )
}
