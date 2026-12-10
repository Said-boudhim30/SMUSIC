package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppIdentity
import com.example.core.InputSanitizer
import com.example.core.IntegritySigner
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.smusicDataStore by preferencesDataStore(name = "smusic_secure_prefs")

class SecurePreferencesRepository(private val context: Context) {
    private val signer = IntegritySigner(context)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val settingsAdapter = moshi.adapter(AppSettings::class.java)
    private val statsAdapter = moshi.adapter(ListeningStats::class.java)
    private val envelopeAdapter = moshi.adapter(SignedEnvelope::class.java)
    private val backupAdapter = moshi.adapter(SmusicBackupBundle::class.java)
    private val smartRulesType = Types.newParameterizedType(List::class.java, SmartRule::class.java)
    private val smartRulesAdapter = moshi.adapter<List<SmartRule>>(smartRulesType)
    private val overridesType = Types.newParameterizedType(List::class.java, TrackMetadataOverride::class.java)
    private val overridesAdapter = moshi.adapter<List<TrackMetadataOverride>>(overridesType)

    private val KEY_SETTINGS = stringPreferencesKey("signed_settings_v1")
    private val KEY_STATS = stringPreferencesKey("signed_stats_v1")
    private val KEY_SMART_RULES = stringPreferencesKey("signed_smart_rules_v1")
    private val KEY_TRACK_OVERRIDES = stringPreferencesKey("signed_track_overrides_v1")

    var lastIntegrityVerified: Boolean = true
        private set

    val settingsFlow: Flow<AppSettings> = context.smusicDataStore.data.map { prefs ->
        val raw = prefs[KEY_SETTINGS] ?: return@map AppSettings()
        decodeVerified(raw, settingsAdapter) ?: AppSettings()
    }

    val statsFlow: Flow<ListeningStats> = context.smusicDataStore.data.map { prefs ->
        val raw = prefs[KEY_STATS] ?: return@map ListeningStats()
        decodeVerified(raw, statsAdapter) ?: ListeningStats()
    }

    val smartRulesFlow: Flow<List<SmartRule>> = context.smusicDataStore.data.map { prefs ->
        val raw = prefs[KEY_SMART_RULES] ?: return@map defaultSmartRules()
        decodeVerified(raw, smartRulesAdapter) ?: defaultSmartRules()
    }

    val trackOverridesFlow: Flow<Map<String, TrackMetadataOverride>> = context.smusicDataStore.data.map { prefs ->
        val raw = prefs[KEY_TRACK_OVERRIDES] ?: return@map emptyMap()
        val list = decodeVerified(raw, overridesAdapter) ?: emptyList()
        list.associateBy { it.trackId }
    }

    suspend fun saveTrackOverride(overrideItem: TrackMetadataOverride) {
        val clean = overrideItem.copy(
            title = InputSanitizer.sanitizeText(overrideItem.title, 80, "Untitled Track"),
            artist = InputSanitizer.sanitizeText(overrideItem.artist, 60, "Unknown Artist"),
            album = InputSanitizer.sanitizeText(overrideItem.album, 60, "Single"),
            genre = InputSanitizer.sanitizeText(overrideItem.genre, 32, "Ambient"),
            year = overrideItem.year.coerceIn(1900, 2100),
            trackNumber = overrideItem.trackNumber.coerceIn(1, 999),
            composer = InputSanitizer.sanitizeText(overrideItem.composer, 60, ""),
            lyricsText = overrideItem.lyricsText.take(4000)
        )
        val current = trackOverridesFlow.first().toMutableMap()
        current[clean.trackId] = clean
        val encoded = encodeSigned(overridesAdapter.toJson(current.values.toList()))
        context.smusicDataStore.edit { it[KEY_TRACK_OVERRIDES] = encoded }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val current = settingsFlow.first()
        val updated = sanitizeSettings(transform(current))
        val encoded = encodeSigned(settingsAdapter.toJson(updated))
        context.smusicDataStore.edit { it[KEY_SETTINGS] = encoded }
    }

    suspend fun updateStats(transform: (ListeningStats) -> ListeningStats) {
        val current = statsFlow.first()
        val updated = transform(current)
        val encoded = encodeSigned(statsAdapter.toJson(updated))
        context.smusicDataStore.edit { it[KEY_STATS] = encoded }
    }

    suspend fun saveSmartRule(rule: SmartRule) {
        val sanitized = rule.copy(
            name = InputSanitizer.sanitizePlaylistName(rule.name),
            moodFilter = InputSanitizer.sanitizeText(rule.moodFilter, 24, "All"),
            genreFilter = InputSanitizer.sanitizeText(rule.genreFilter, 24, "All"),
            minBpm = rule.minBpm.coerceIn(40, 220),
            maxBpm = rule.maxBpm.coerceIn(40, 220),
            maxTracks = rule.maxTracks.coerceIn(5, 100)
        )
        val current = smartRulesFlow.first().filterNot { it.name == sanitized.name }
        val updated = listOf(sanitized) + current
        val encoded = encodeSigned(smartRulesAdapter.toJson(updated))
        context.smusicDataStore.edit { it[KEY_SMART_RULES] = encoded }
    }

    suspend fun clearStats() {
        val reset = ListeningStats(totalMinutes = 0, tracksPlayed = 0, topGenre = "-", topMood = "-", genreBreakdown = emptyMap())
        val encoded = encodeSigned(statsAdapter.toJson(reset))
        context.smusicDataStore.edit { it[KEY_STATS] = encoded }
    }

    suspend fun exportSignedBackup(likedTrackIds: List<String>): String {
        val bundle = SmusicBackupBundle(
            appName = AppIdentity.APP_NAME,
            ownerName = AppIdentity.OWNER_NAME,
            ownerEmail = AppIdentity.OWNER_EMAIL,
            exportedAtMs = System.currentTimeMillis(),
            settings = settingsFlow.first(),
            stats = statsFlow.first(),
            likedTrackIds = likedTrackIds.take(500),
            smartRules = smartRulesFlow.first()
        )
        val json = backupAdapter.toJson(bundle)
        return encodeSigned(json)
    }

    suspend fun importSignedBackup(rawEnvelopeJson: String): Result<SmusicBackupBundle> {
        if (rawEnvelopeJson.length > 512_000) {
            return Result.failure(IllegalArgumentException("Backup payload exceeds maximum safe size."))
        }
        val bundle = decodeVerified(rawEnvelopeJson, backupAdapter)
            ?: return Result.failure(SecurityException("Integrity verification failed: tampered or invalid backup signature."))

        if (bundle.appName != AppIdentity.APP_NAME || bundle.ownerName != AppIdentity.OWNER_NAME) {
            return Result.failure(SecurityException("Backup identity mismatch rejected."))
        }
        val sanitizedSettings = sanitizeSettings(bundle.settings)
        context.smusicDataStore.edit { prefs ->
            prefs[KEY_SETTINGS] = encodeSigned(settingsAdapter.toJson(sanitizedSettings))
            prefs[KEY_STATS] = encodeSigned(statsAdapter.toJson(bundle.stats))
            prefs[KEY_SMART_RULES] = encodeSigned(smartRulesAdapter.toJson(bundle.smartRules.take(25)))
        }
        return Result.success(bundle)
    }

    private fun encodeSigned(payloadJson: String): String {
        val hmac = signer.signPayload(payloadJson)
        return envelopeAdapter.toJson(SignedEnvelope(payloadJson = payloadJson, hmac = hmac))
    }

    private fun <T> decodeVerified(rawEnvelope: String, adapter: com.squareup.moshi.JsonAdapter<T>): T? {
        val env = runCatching { envelopeAdapter.fromJson(rawEnvelope) }.getOrNull() ?: return null
        val verified = signer.verifyPayload(env.payloadJson, env.hmac)
        lastIntegrityVerified = verified
        if (!verified) {
            // Reject tampered persisted payload cleanly
            return null
        }
        return runCatching { adapter.fromJson(env.payloadJson) }.getOrNull()
    }

    private fun sanitizeSettings(s: AppSettings): AppSettings {
        val cleanEq = if (s.eqBandsDb.size == 10) {
            s.eqBandsDb.map { it.coerceIn(-12f, 12f) }
        } else {
            AppSettings().eqBandsDb
        }
        return s.copy(
            cornerRadiusDp = s.cornerRadiusDp.coerceIn(0f, 40f),
            crossfadeSeconds = s.crossfadeSeconds.coerceIn(0, 12),
            playbackSpeed = s.playbackSpeed.coerceIn(0.5f, 2.0f),
            eqBandsDb = cleanEq,
            preampDb = s.preampDb.coerceIn(-12f, 12f),
            stereoBalance = s.stereoBalance.coerceIn(-1f, 1f),
            bassBoostStrength = s.bassBoostStrength.coerceIn(0, 1000),
            virtualizerStrength = s.virtualizerStrength.coerceIn(0, 1000),
            lyricsFontSizeSp = s.lyricsFontSizeSp.coerceIn(14f, 36f),
            doubleTapSeekSeconds = s.doubleTapSeekSeconds.coerceIn(5, 30),
            animationScale = s.animationScale.coerceIn(0.25f, 2.0f),
            audioBufferMs = s.audioBufferMs.coerceIn(500, 10000),
            cacheLimitMb = s.cacheLimitMb.coerceIn(128, 4096),
            ignoreShortClipsSec = s.ignoreShortClipsSec.coerceIn(0, 120),
            widgetTransparency = s.widgetTransparency.coerceIn(0.2f, 1.0f),
            shakeSensitivity = s.shakeSensitivity.coerceIn(0.1f, 1.0f),
            recentSearches = s.recentSearches.map { InputSanitizer.sanitizeSearchQuery(it) }.filter { it.isNotBlank() }.distinct().take(12),
            scannedFolders = s.scannedFolders.map { InputSanitizer.sanitizeText(it, 80, "Music") }.filter { it.isNotBlank() }.distinct().take(16),
            eqPreset = InputSanitizer.sanitizeText(s.eqPreset, 32, "Warm Sage")
        )
    }

    private fun defaultSmartRules(): List<SmartRule> = listOf(
        SmartRule(name = "Deep Forest Focus", moodFilter = "Focus", minBpm = 65, maxBpm = 105),
        SmartRule(name = "Terracotta Sunset", moodFilter = "Chill", minBpm = 60, maxBpm = 110),
        SmartRule(name = "High-Energy Synth", moodFilter = "Energize", minBpm = 105, maxBpm = 160)
    )
}
