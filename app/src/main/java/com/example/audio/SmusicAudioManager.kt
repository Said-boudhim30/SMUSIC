package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.graphics.BitmapFactory
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.palette.graphics.Palette
import com.example.core.UriValidator
import com.example.data.AppSettings
import com.example.data.Track
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 1L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_ALL,
    val dynamicTrackColor: Color = Color(0xFF3F624D),
    val sleepTimerRemainingMs: Long = 0L,
    val playbackError: String? = null
)

data class OutputAudioDevice(
    val id: Int,
    val name: String,
    val typeLabel: String,
    val isActive: Boolean
)

class SmusicAudioManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val dspController = AudioDspController(context)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var fallbackPlayer: ExoPlayer? = null

    private val activePlayer: Player?
        get() = mediaController ?: fallbackPlayer

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var currentSettings: AppSettings = AppSettings()
    private var sleepTimerJob: Job? = null
    private var progressJob: Job? = null
    private var audioUriMap: Map<String, String> = emptyMap()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (_state.value.isPlaying != isPlaying) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
            }
            if (!isPlaying) {
                dspController.updateFallbackSpectrum(_state.value.positionMs, false, 84)
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val idx = activePlayer?.currentMediaItemIndex ?: 0
            val queue = _state.value.queue
            val track = queue.getOrNull(idx) ?: _state.value.currentTrack
            _state.value = _state.value.copy(
                currentIndex = idx,
                currentTrack = track,
                positionMs = 0L,
                durationMs = (track?.durationMs ?: 180_000L).coerceAtLeast(1L)
            )
            track?.let { extractPaletteColor(it) }
        }

        override fun onPlayerError(error: PlaybackException) {
            val current = _state.value.currentTrack
            if (current != null && current.isRadio) {
                val fallbackUri = audioUriMap["track_radio_lounge.wav"]
                if (fallbackUri != null && current.uri != fallbackUri) {
                    val offlineRadio = current.copy(uri = fallbackUri)
                    playQueue(listOf(offlineRadio), 0)
                    return
                }
            }
            _state.value = _state.value.copy(
                playbackError = "Unable to play this audio source.",
                isPlaying = false
            )
        }
    }

    fun initialize(uriMap: Map<String, String>) {
        audioUriMap = uriMap
        ensureFallbackPlayer()
        connectMediaSession()
        startProgressLoop()
    }

    private fun ensureFallbackPlayer() {
        if (fallbackPlayer != null) return
        val exo = ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            addListener(playerListener)
        }
        fallbackPlayer = exo
        if (exo.audioSessionId > 0) {
            dspController.attachToSession(exo.audioSessionId)
        }
    }

    private fun connectMediaSession() {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val controller = future.get()
                mediaController = controller
                controller.addListener(playerListener)
                val currentQueue = _state.value.queue
                if (currentQueue.isNotEmpty() && controller.mediaItemCount == 0) {
                    val wasPlaying = fallbackPlayer?.isPlaying == true
                    val pos = fallbackPlayer?.currentPosition ?: 0L
                    val idx = _state.value.currentIndex
                    fallbackPlayer?.pause()
                    loadItemsIntoPlayer(controller, currentQueue, idx, pos, wasPlaying)
                }
                fallbackPlayer?.release()
                fallbackPlayer = null
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(context))
    }

    fun applySettings(settings: AppSettings) {
        currentSettings = settings
        dspController.applySettings(settings)
        val player = activePlayer ?: return
        player.playbackParameters = PlaybackParameters(settings.playbackSpeed)
        val offloadMode = if (settings.hardwareOffload) {
            androidx.media3.common.TrackSelectionParameters.AudioOffloadPreferences.AUDIO_OFFLOAD_MODE_ENABLED
        } else {
            androidx.media3.common.TrackSelectionParameters.AudioOffloadPreferences.AUDIO_OFFLOAD_MODE_DISABLED
        }
        val offloadPrefs = androidx.media3.common.TrackSelectionParameters.AudioOffloadPreferences.Builder()
            .setAudioOffloadMode(offloadMode)
            .build()
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setAudioOffloadPreferences(offloadPrefs)
            .build()
        val balance = settings.stereoBalance
        val baseVol = if (settings.normalizeVolume) 0.92f else 1.0f
        val avgVol = (baseVol * (1f - kotlin.math.abs(balance) * 0.25f)).coerceIn(0.1f, 1.0f)
        if (sleepTimerJob == null) {
            player.volume = avgVol
        }
    }

    fun setInitialCatalogQueue(tracks: List<Track>) {
        if (tracks.isEmpty() || _state.value.queue.isNotEmpty()) return
        val first = tracks.first()
        _state.value = _state.value.copy(
            queue = tracks,
            currentIndex = 0,
            currentTrack = first,
            durationMs = first.durationMs
        )
        extractPaletteColor(first)
        activePlayer?.let { p ->
            loadItemsIntoPlayer(p, tracks, 0, 0L, autoPlay = false)
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        val safeTracks = tracks.filter { UriValidator.isSafeAudioUri(context, it.uri) }
        if (safeTracks.isEmpty()) {
            _state.value = _state.value.copy(playbackError = "Blocked unsafe or unsupported audio URI.")
            return
        }
        val idx = startIndex.coerceIn(0, safeTracks.lastIndex)
        val selected = safeTracks[idx]
        _state.value = _state.value.copy(
            queue = safeTracks,
            currentIndex = idx,
            currentTrack = selected,
            positionMs = 0L,
            durationMs = selected.durationMs.coerceAtLeast(1L),
            playbackError = null
        )
        extractPaletteColor(selected)
        val player = activePlayer ?: return
        loadItemsIntoPlayer(player, safeTracks, idx, 0L, autoPlay = true)
    }

    private fun loadItemsIntoPlayer(
        player: Player,
        tracks: List<Track>,
        startIndex: Int,
        startPosMs: Long,
        autoPlay: Boolean
    ) {
        val mediaItems = tracks.map { track ->
            MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(Uri.parse(track.uri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setAlbumTitle(track.album)
                        .build()
                )
                .build()
        }
        player.setMediaItems(mediaItems, startIndex, startPosMs)
        player.playbackParameters = PlaybackParameters(currentSettings.playbackSpeed)
        player.prepare()
        player.playWhenReady = autoPlay
        if (autoPlay) player.play() else player.pause()
    }

    fun togglePlayPause() {
        val player = activePlayer ?: return
        if (player.mediaItemCount == 0 && _state.value.queue.isNotEmpty()) {
            loadItemsIntoPlayer(player, _state.value.queue, _state.value.currentIndex, 0L, true)
            return
        }
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = activePlayer ?: return
        val dur = player.duration.takeIf { it > 0 } ?: _state.value.durationMs
        val clamped = positionMs.coerceIn(0L, dur)
        player.seekTo(clamped)
        _state.value = _state.value.copy(positionMs = clamped)
    }

    fun seekRelative(deltaMs: Long) {
        seekTo((_state.value.positionMs + deltaMs).coerceAtLeast(0L))
    }

    fun nextTrack() {
        val player = activePlayer ?: return
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
        } else if (_state.value.queue.isNotEmpty()) {
            playQueue(_state.value.queue, (_state.value.currentIndex + 1) % _state.value.queue.size)
        }
    }

    fun previousTrack() {
        val player = activePlayer ?: return
        if (player.currentPosition > 3000L) {
            player.seekTo(0L)
        } else if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
        } else if (_state.value.queue.isNotEmpty()) {
            val prev = (_state.value.currentIndex - 1 + _state.value.queue.size) % _state.value.queue.size
            playQueue(_state.value.queue, prev)
        }
    }

    fun toggleShuffle() {
        val next = !_state.value.shuffleEnabled
        activePlayer?.shuffleModeEnabled = next
        _state.value = _state.value.copy(shuffleEnabled = next)
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        activePlayer?.repeatMode = next
        _state.value = _state.value.copy(repeatMode = next)
    }

    fun playNextInQueue(track: Track) {
        if (!UriValidator.isSafeAudioUri(context, track.uri)) return
        val currentQueue = _state.value.queue.toMutableList()
        val insertIdx = (_state.value.currentIndex + 1).coerceAtMost(currentQueue.size)
        currentQueue.add(insertIdx, track)
        _state.value = _state.value.copy(queue = currentQueue)
        activePlayer?.addMediaItem(
            insertIdx,
            MediaItem.Builder().setMediaId(track.id).setUri(track.uri).build()
        )
    }

    fun addToQueue(track: Track) {
        if (!UriValidator.isSafeAudioUri(context, track.uri)) return
        val currentQueue = _state.value.queue + track
        _state.value = _state.value.copy(queue = currentQueue)
        activePlayer?.addMediaItem(MediaItem.Builder().setMediaId(track.id).setUri(track.uri).build())
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val list = _state.value.queue.toMutableList()
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return
        val moved = list.removeAt(fromIndex)
        list.add(toIndex, moved)
        activePlayer?.moveMediaItem(fromIndex, toIndex)
        val newCurrent = activePlayer?.currentMediaItemIndex ?: _state.value.currentIndex
        _state.value = _state.value.copy(queue = list, currentIndex = newCurrent)
    }

    fun removeQueueItem(index: Int) {
        val list = _state.value.queue.toMutableList()
        if (index !in list.indices || list.size <= 1) return
        list.removeAt(index)
        activePlayer?.removeMediaItem(index)
        val newIdx = (_state.value.currentIndex).coerceIn(0, list.lastIndex)
        _state.value = _state.value.copy(queue = list, currentIndex = newIdx, currentTrack = list[newIdx])
    }

    fun clearUpcomingQueue() {
        val current = _state.value.currentTrack ?: return
        val curIdx = _state.value.currentIndex.coerceIn(0, (_state.value.queue.size - 1).coerceAtLeast(0))
        val list = _state.value.queue
        if (list.size <= 1) return
        val player = activePlayer
        if (player != null) {
            for (i in list.lastIndex downTo 0) {
                if (i != curIdx) player.removeMediaItem(i)
            }
        }
        _state.value = _state.value.copy(queue = listOf(current), currentIndex = 0)
    }

    fun updateTrackInQueue(updated: Track) {
        val newQueue = _state.value.queue.map { if (it.id == updated.id) updated else it }
        val newCurrent = if (_state.value.currentTrack?.id == updated.id) updated else _state.value.currentTrack
        _state.value = _state.value.copy(queue = newQueue, currentTrack = newCurrent)
    }

    fun clearPlaybackError() {
        _state.value = _state.value.copy(playbackError = null)
    }

    fun startSleepTimer(minutes: Int, fadeOut: Boolean) {
        startSleepTimerMs(minutes * 60_000L, fadeOut)
    }

    fun startSleepTimerEndOfTrack(fadeOut: Boolean) {
        val remaining = (_state.value.durationMs - _state.value.positionMs).coerceAtLeast(5_000L)
        startSleepTimerMs(remaining, fadeOut)
    }

    private fun startSleepTimerMs(totalMs: Long, fadeOut: Boolean) {
        sleepTimerJob?.cancel()
        if (totalMs <= 0L) {
            _state.value = _state.value.copy(sleepTimerRemainingMs = 0L)
            activePlayer?.volume = 1f
            return
        }
        _state.value = _state.value.copy(sleepTimerRemainingMs = totalMs)
        sleepTimerJob = scope.launch {
            var remaining = totalMs
            while (remaining > 0L && isActive) {
                delay(1000L)
                remaining = (remaining - 1000L).coerceAtLeast(0L)
                _state.value = _state.value.copy(sleepTimerRemainingMs = remaining)
                if (fadeOut && remaining <= 15_000L) {
                    activePlayer?.volume = (remaining / 15_000f).coerceIn(0.05f, 1f)
                }
            }
            if (isActive) {
                activePlayer?.pause()
                activePlayer?.volume = 1f
                _state.value = _state.value.copy(sleepTimerRemainingMs = 0L, isPlaying = false)
            }
            sleepTimerJob = null
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        activePlayer?.volume = 1f
        _state.value = _state.value.copy(sleepTimerRemainingMs = 0L)
    }

    fun getDeviceVolumePercent(): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 70
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return ((cur * 100f) / max).toInt().coerceIn(0, 100)
    }

    fun setDeviceVolumePercent(percent: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
        runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    fun queryAudioOutputDevices(): List<OutputAudioDevice> {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return listOf(OutputAudioDevice(1, "Device Speaker", "Phone Speaker", true))
        val devices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val result = devices.mapIndexed { idx, d ->
            val label = when (d.type) {
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Phone Speaker"
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth Audio"
                AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired Headphones"
                AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> "USB-C Hi-Res DAC"
                else -> "Audio Output"
            }
            OutputAudioDevice(
                id = d.id,
                name = d.productName?.toString()?.takeIf { it.isNotBlank() } ?: label,
                typeLabel = label,
                isActive = idx == 0
            )
        }
        return if (result.isNotEmpty()) result else listOf(
            OutputAudioDevice(1, "Device Speaker", "Phone Speaker", true)
        )
    }

    private fun extractPaletteColor(track: Track) {
        scope.launch(Dispatchers.Default) {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bmp = runCatching {
                BitmapFactory.decodeResource(context.resources, track.artworkRes, opts)
            }.getOrNull()
            val extracted = if (bmp != null) {
                try {
                    val palette = Palette.from(bmp).generate()
                    palette.getVibrantColor(
                        palette.getMutedColor(track.seedColorHex.toInt())
                    )
                } finally {
                    if (!bmp.isRecycled) bmp.recycle()
                }
            } else {
                track.seedColorHex.toInt()
            }
            _state.value = _state.value.copy(dynamicTrackColor = Color(extracted))
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = activePlayer
                val current = _state.value.currentTrack
                if (player != null && current != null && player.isPlaying) {
                    val realDur = player.duration.takeIf { it > 0L } ?: current.durationMs
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    if (pos != _state.value.positionMs || realDur != _state.value.durationMs || !_state.value.isPlaying) {
                        _state.value = _state.value.copy(
                            positionMs = pos,
                            durationMs = realDur.coerceAtLeast(1L),
                            isPlaying = true
                        )
                    }
                    dspController.updateFallbackSpectrum(pos, true, current.bpm)
                }
                delay(160L)
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        dspController.releaseEffects()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        fallbackPlayer?.release()
        fallbackPlayer = null
        mediaController = null
    }
}
