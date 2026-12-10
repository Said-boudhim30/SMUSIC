package com.example

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.OutputAudioDevice
import com.example.audio.PlaybackUiState
import com.example.core.AppIdentity
import com.example.core.InputSanitizer
import com.example.core.IntegritySigner
import com.example.data.AppSettings
import com.example.data.AudioSynthesizer
import com.example.data.CatalogData
import com.example.data.LikedTrackEntity
import com.example.data.ListeningStats
import com.example.data.LocalMediaScanner
import com.example.data.LocalTrackEntity
import com.example.data.LyricLine
import com.example.data.PlayHistoryEntity
import com.example.data.Playlist
import com.example.data.PlaylistEntity
import com.example.data.PodcastShow
import com.example.data.RadioStation
import com.example.data.SmartRule
import com.example.data.Track
import com.example.data.TrackMetadataOverride
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class SmusicViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SmusicApp
    private val prefs = app.preferencesRepository
    private val dao = app.database.smusicDao()
    val audioManager = app.audioManager
    private val signer = IntegritySigner(application)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val smartRuleAdapter = moshi.adapter(SmartRule::class.java)

    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    val settings: StateFlow<AppSettings> = prefs.settingsFlow
        .map { loaded ->
            _settingsLoaded.value = true
            loaded
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val stats: StateFlow<ListeningStats> = prefs.statsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ListeningStats())

    val smartRules: StateFlow<List<SmartRule>> = prefs.smartRulesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val trackOverrides: StateFlow<Map<String, TrackMetadataOverride>> = prefs.trackOverridesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val playbackState: StateFlow<PlaybackUiState> = audioManager.state
    val spectrumBins: StateFlow<List<Float>> = audioManager.dspController.spectrumBins
    val hardwareVisualizerActive: StateFlow<Boolean> = audioManager.dspController.hardwareVisualizerActive

    val likedTrackIds: StateFlow<Set<String>> = dao.observeLikedTrackIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val recentHistory: StateFlow<List<PlayHistoryEntity>> = dao.observeRecentHistory()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _curatedTracks = MutableStateFlow<List<Track>>(emptyList())
    private val _podcasts = MutableStateFlow<List<PodcastShow>>(emptyList())
    val podcasts: StateFlow<List<PodcastShow>> = _podcasts.asStateFlow()

    private val localTracksFlow: StateFlow<List<Track>> = dao.observeLocalTracks()
        .map { entities ->
            entities.map { e ->
                Track(
                    id = e.id,
                    title = e.title,
                    artist = e.artist,
                    album = e.album,
                    albumId = "alb_local",
                    artistId = "art_local",
                    durationMs = e.durationMs,
                    mood = "Focus",
                    genre = "Local",
                    bpm = 96,
                    bitrateKbps = e.bitrateKbps,
                    format = e.format,
                    uri = e.uri,
                    artworkRes = CatalogData.artStudioBanner,
                    seedColorHex = 0xFF3F624D,
                    isLocal = true
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allTracks: StateFlow<List<Track>> = combine(_curatedTracks, localTracksFlow, trackOverrides) { curated, local, overrides ->
        (curated + local).map { track ->
            val ov = overrides[track.id] ?: return@map track
            val parsedLyrics = if (ov.lyricsText.isNotBlank()) {
                ov.lyricsText.lines().filter { it.isNotBlank() }.mapIndexed { idx, line ->
                    LyricLine(timestampMs = idx * 3000L, text = line.trim())
                }
            } else track.lyrics
            track.copy(
                title = ov.title,
                artist = ov.artist,
                album = ov.album,
                genre = ov.genre,
                year = ov.year,
                trackNumber = ov.trackNumber,
                composer = ov.composer,
                lyrics = parsedLyrics
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val playlists: StateFlow<List<Playlist>> = dao.observePlaylists()
        .map { entities ->
            entities.mapNotNull { e ->
                val payload = "${e.id}|${e.name}|${e.trackIdsCsv}"
                if (!signer.verifyPayload(payload, e.hmac)) {
                    null
                } else {
                    Playlist(
                        id = e.id,
                        name = e.name,
                        description = e.description,
                        trackIds = e.trackIdsCsv.split(",").filter { it.isNotBlank() },
                        isSmart = e.isSmart,
                        smartRule = e.smartRuleJson?.let { runCatching { smartRuleAdapter.fromJson(it) }.getOrNull() },
                        createdAtMs = e.createdAtMs
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMood = MutableStateFlow("All")
    val selectedMood: StateFlow<String> = _selectedMood.asStateFlow()

    private val _contextMenuTrack = MutableStateFlow<Track?>(null)
    val contextMenuTrack: StateFlow<Track?> = _contextMenuTrack.asStateFlow()

    private val _editingMetadataTrack = MutableStateFlow<Track?>(null)
    val editingMetadataTrack: StateFlow<Track?> = _editingMetadataTrack.asStateFlow()

    private val _detailsTrack = MutableStateFlow<Track?>(null)
    val detailsTrack: StateFlow<Track?> = _detailsTrack.asStateFlow()

    private val _followedArtistIds = MutableStateFlow(setOf("art_noor"))
    val followedArtistIds: StateFlow<Set<String>> = _followedArtistIds.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _lastExportedBackup = MutableStateFlow<String?>(null)
    val lastExportedBackup: StateFlow<String?> = _lastExportedBackup.asStateFlow()

    private var audioUriMap: Map<String, String> = emptyMap()

    init {
        viewModelScope.launch {
            audioUriMap = AudioSynthesizer.ensureBundledAudioReady(app)
            val tracks = CatalogData.buildTracks(audioUriMap)
            _curatedTracks.value = tracks
            _podcasts.value = CatalogData.buildPodcasts(audioUriMap)
            audioManager.initialize(audioUriMap)
            audioManager.setInitialCatalogQueue(tracks)
        }
        viewModelScope.launch {
            settings.collect { s ->
                audioManager.applySettings(s)
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            prefs.updateSettings(transform)
        }
    }

    fun setSearchQuery(raw: String) {
        _searchQuery.value = InputSanitizer.sanitizeSearchQuery(raw)
    }

    fun commitRecentSearch(raw: String) {
        val clean = InputSanitizer.sanitizeSearchQuery(raw)
        if (clean.length < 2 || settings.value.pauseSearchHistory) return
        updateSettings { s ->
            s.copy(recentSearches = (listOf(clean) + s.recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(8))
        }
    }

    fun removeRecentSearch(term: String) {
        updateSettings { s -> s.copy(recentSearches = s.recentSearches.filterNot { it == term }) }
    }

    fun selectMood(mood: String) {
        _selectedMood.value = mood
    }

    fun openContextMenu(track: Track?) {
        _contextMenuTrack.value = track
    }

    fun openMetadataEditor(track: Track?) {
        _editingMetadataTrack.value = track
    }

    fun openTrackDetails(track: Track?) {
        _detailsTrack.value = track
    }

    fun saveTrackMetadata(overrideItem: TrackMetadataOverride) {
        viewModelScope.launch {
            prefs.saveTrackOverride(overrideItem)
            val updated = allTracks.value.firstOrNull { it.id == overrideItem.trackId }
            if (updated != null) {
                audioManager.updateTrackInQueue(updated)
            } else {
                playbackState.value.currentTrack?.takeIf { it.id == overrideItem.trackId }?.let { cur ->
                    audioManager.updateTrackInQueue(
                        cur.copy(
                            title = overrideItem.title,
                            artist = overrideItem.artist,
                            album = overrideItem.album,
                            genre = overrideItem.genre,
                            year = overrideItem.year,
                            trackNumber = overrideItem.trackNumber,
                            composer = overrideItem.composer
                        )
                    )
                }
            }
            _editingMetadataTrack.value = null
            showMessage("Metadata saved for '${overrideItem.title}'")
        }
    }

    fun toggleArtistFollow(artistId: String) {
        val current = _followedArtistIds.value.toMutableSet()
        if (!current.add(artistId)) current.remove(artistId)
        _followedArtistIds.value = current
    }

    fun playTrack(track: Track, list: List<Track>? = null) {
        val queue = list ?: allTracks.value.ifEmpty { listOf(track) }
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        audioManager.playQueue(queue, index)
        recordPlayHistory(track)
    }

    fun playRadioStation(station: RadioStation) {
        val fallbackUri = audioUriMap[station.fallbackAudioKey].orEmpty()
        val radioTrack = Track(
            id = station.id,
            title = station.name,
            artist = "${station.frequency} • ${station.tagline}",
            album = "Live Radio",
            albumId = station.id,
            artistId = station.id,
            durationMs = 3_600_000L,
            mood = "Chill",
            genre = station.genre,
            bpm = 100,
            bitrateKbps = 320,
            format = "LIVE",
            uri = fallbackUri.ifEmpty { station.streamUrl },
            artworkRes = station.artworkRes,
            seedColorHex = station.seedColorHex,
            isRadio = true
        )
        audioManager.playQueue(listOf(radioTrack), 0)
        recordPlayHistory(radioTrack)
    }

    fun playAll(tracks: List<Track>, shuffled: Boolean = false) {
        if (tracks.isEmpty()) return
        val list = if (shuffled) tracks.shuffled() else tracks
        audioManager.playQueue(list, 0)
        recordPlayHistory(list.first())
    }

    fun toggleLike(trackId: String) {
        viewModelScope.launch {
            if (trackId in likedTrackIds.value) {
                dao.unlikeTrack(trackId)
            } else {
                dao.likeTrack(LikedTrackEntity(trackId))
            }
        }
    }

    fun createPlaylist(rawName: String, rawDesc: String, initialTrackIds: List<String> = emptyList()) {
        viewModelScope.launch {
            val id = "pl_${UUID.randomUUID().toString().take(8)}"
            val name = InputSanitizer.sanitizePlaylistName(rawName)
            val desc = InputSanitizer.sanitizeText(rawDesc, 120, "Custom SMUSIC playlist")
            val csv = initialTrackIds.joinToString(",")
            val hmac = signer.signPayload("$id|$name|$csv")
            dao.upsertPlaylist(
                PlaylistEntity(
                    id = id,
                    name = name,
                    description = desc,
                    trackIdsCsv = csv,
                    hmac = hmac
                )
            )
            showMessage("Playlist '$name' saved")
        }
    }

    fun addTrackToPlaylist(playlistId: String, trackId: String) {
        viewModelScope.launch {
            val current = playlists.value.firstOrNull { it.id == playlistId } ?: return@launch
            val updatedIds = (current.trackIds + trackId).distinct()
            val csv = updatedIds.joinToString(",")
            val hmac = signer.signPayload("${current.id}|${current.name}|$csv")
            dao.upsertPlaylist(
                PlaylistEntity(
                    id = current.id,
                    name = current.name,
                    description = current.description,
                    trackIdsCsv = csv,
                    isSmart = current.isSmart,
                    smartRuleJson = current.smartRule?.let { smartRuleAdapter.toJson(it) },
                    hmac = hmac,
                    createdAtMs = current.createdAtMs
                )
            )
            showMessage("Added to ${current.name}")
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            dao.deletePlaylist(playlistId)
            showMessage("Playlist removed")
        }
    }

    fun saveSmartPlaylist(rule: SmartRule) {
        viewModelScope.launch {
            prefs.saveSmartRule(rule)
            val matching = evaluateSmartRule(rule).map { it.id }
            val id = "smart_${rule.name.lowercase().replace(" ", "_")}"
            val name = InputSanitizer.sanitizePlaylistName(rule.name)
            val csv = matching.joinToString(",")
            val hmac = signer.signPayload("$id|$name|$csv")
            dao.upsertPlaylist(
                PlaylistEntity(
                    id = id,
                    name = name,
                    description = "Smart Rule: ${rule.moodFilter} • ${rule.minBpm}-${rule.maxBpm} BPM",
                    trackIdsCsv = csv,
                    isSmart = true,
                    smartRuleJson = smartRuleAdapter.toJson(rule),
                    hmac = hmac
                )
            )
            showMessage("Smart playlist '$name' updated (${matching.size} tracks)")
        }
    }

    fun evaluateSmartRule(rule: SmartRule): List<Track> {
        return allTracks.value.filter { track ->
            val moodOk = rule.moodFilter == "All" || track.mood.equals(rule.moodFilter, ignoreCase = true)
            val genreOk = rule.genreFilter == "All" || track.genre.equals(rule.genreFilter, ignoreCase = true)
            val bpmOk = track.bpm in rule.minBpm..rule.maxBpm
            val localOk = !rule.localOnly || track.isLocal
            moodOk && genreOk && bpmOk && localOk
        }.take(rule.maxTracks)
    }

    fun scanDeviceAudio() {
        viewModelScope.launch {
            val minDurationMs = settings.value.ignoreShortClipsSec * 1000L
            val found = LocalMediaScanner.scanDeviceMediaStore(app).filter { entity ->
                val durOk = entity.durationMs >= minDurationMs
                val waOk = !settings.value.skipVoiceNotes || (!entity.title.contains("PTT-", true) && !entity.album.contains("WhatsApp", true))
                durOk && waOk
            }
            if (found.isNotEmpty()) {
                dao.insertLocalTracks(found)
                showMessage("Discovered ${found.size} local audio tracks")
            } else {
                showMessage("No additional MediaStore audio files matched filters")
            }
        }
    }

    fun importAudioUri(uri: Uri) {
        viewModelScope.launch {
            val entity = LocalMediaScanner.inspectPickedAudioUri(app, uri)
            if (entity != null) {
                dao.insertLocalTracks(listOf(entity))
                showMessage("Imported '${entity.title}' (${entity.format})")
            } else {
                showMessage("Rejected unsupported or unsafe audio file")
            }
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            val signed = prefs.exportSignedBackup(likedTrackIds.value.toList())
            _lastExportedBackup.value = signed
            showMessage("Integrity-signed backup generated")
        }
    }

    fun importBackup(rawJson: String) {
        viewModelScope.launch {
            val res = prefs.importSignedBackup(rawJson.trim())
            res.onSuccess { bundle ->
                bundle.likedTrackIds.forEach { id -> dao.likeTrack(LikedTrackEntity(id)) }
                showMessage("Verified & restored backup cleanly")
            }.onFailure { err ->
                showMessage(err.message ?: "Rejected invalid or tampered backup")
            }
        }
    }

    fun clearHistoryAndStats() {
        viewModelScope.launch {
            dao.clearPlayHistory()
            prefs.clearStats()
            showMessage("Listening history cleared")
        }
    }

    fun clearAudioCache() {
        viewModelScope.launch {
            val cacheBytes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val bytes = app.cacheDir.walkBottomUp().sumOf { if (it.isFile) it.length() else 0L }
                app.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                bytes
            }
            showMessage("Cleared ${(cacheBytes / 1024L)} KB of temporary cache")
        }
    }

    fun resetHomeCustomization() {
        updateSettings {
            it.copy(
                showMoodChips = true,
                showQuickPicks = true,
                showMadeForYou = true,
                showRecentlyPlayed = true,
                showRadioSpotlight = true,
                showNavLabels = true,
                gridDensity = com.example.data.GridDensity.STANDARD.name,
                homeSectionOrder = AppSettings().homeSectionOrder,
                visibleTabs = AppSettings().visibleTabs
            )
        }
        showMessage("Home & navigation reset to defaults")
    }

    fun resetLyricsDefaults() {
        updateSettings {
            it.copy(
                lyricsAutoScroll = true,
                lyricsFontSizeSp = 22f,
                lyricsAlignment = com.example.data.LyricsAlignment.LEFT.name,
                lyricsBoldActive = true,
                lyricsShowTranslations = false,
                lyricsTranslucentBackdrop = true
            )
        }
        showMessage("Lyrics display reset to defaults")
    }

    fun buildDiagnosticSummary(): String {
        val s = settings.value
        val cur = playbackState.value.currentTrack
        return buildString {
            appendLine("${AppIdentity.APP_NAME} v${AppIdentity.VERSION_NAME} Diagnostics")
            appendLine("Owner: ${AppIdentity.OWNER_NAME} (${AppIdentity.OWNER_EMAIL})")
            appendLine("Backend: ${s.audioBackend} | Buffer: ${s.audioBufferMs}ms | Offload: ${s.hardwareOffload}")
            appendLine("DAC Sample Rate: ${s.dacSampleRateHz} Hz | EQ Active: ${s.eqEnabled} (${s.eqPreset})")
            appendLine("Tracks Loaded: ${allTracks.value.size} | Current: ${cur?.title ?: "None"} (${cur?.format ?: "-"})")
            appendLine("Persistence Integrity Verified: ${isPersistenceVerified()}")
        }
    }

    fun getOutputDevices(): List<OutputAudioDevice> = audioManager.queryAudioOutputDevices()

    fun isPersistenceVerified(): Boolean = prefs.lastIntegrityVerified

    fun applyEqPreset(presetName: String) {
        val bands = when (presetName) {
            "Flat" -> listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
            "Bass Boost" -> listOf(5.5f, 4.5f, 3.0f, 1.5f, 0f, 0f, 0.5f, 1.0f, 1.5f, 1.0f)
            "Warm Sage" -> listOf(1.5f, 2.0f, 1.0f, 0f, -0.5f, 0.5f, 1.5f, 2.0f, 1.5f, 1.0f)
            "Studio Vocal" -> listOf(-2.0f, -1.5f, 0f, 2.0f, 3.5f, 4.0f, 3.0f, 1.5f, 0.5f, 0f)
            "Electronic" -> listOf(4.5f, 3.5f, 1.5f, 0f, -1.0f, 1.0f, 2.5f, 3.5f, 4.5f, 4.0f)
            "Acoustic" -> listOf(2.0f, 1.5f, 1.0f, 0.5f, 1.5f, 2.0f, 2.5f, 2.0f, 1.5f, 1.0f)
            else -> settings.value.eqBandsDb
        }
        updateSettings { it.copy(eqPreset = presetName, eqBandsDb = bands, eqEnabled = true) }
    }

    private fun recordPlayHistory(track: Track) {
        val currentSettings = settings.value
        if (currentSettings.privateSession || currentSettings.pauseHistory || !currentSettings.scrobbleHistoryEnabled) return
        viewModelScope.launch {
            dao.insertPlayHistory(PlayHistoryEntity(trackId = track.id, durationListenedSec = 180))
            prefs.updateStats { s ->
                val genreCount = (s.genreBreakdown[track.genre] ?: 0) + 1
                val updatedMap = s.genreBreakdown.toMutableMap().apply { put(track.genre, genreCount) }
                val topG = updatedMap.maxByOrNull { it.value }?.key ?: track.genre
                s.copy(
                    totalMinutes = s.totalMinutes + 3,
                    tracksPlayed = s.tracksPlayed + 1,
                    topGenre = topG,
                    topMood = track.mood,
                    genreBreakdown = updatedMap
                )
            }
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }
}
