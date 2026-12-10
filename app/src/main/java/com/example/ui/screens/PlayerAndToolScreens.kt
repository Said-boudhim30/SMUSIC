package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import com.example.audio.PlaybackUiState
import com.example.data.AppSettings
import com.example.data.LyricsAlignment
import com.example.data.NowPlayingLayout
import com.example.data.Playlist
import com.example.data.Track
import com.example.data.VisualizerStyle
import com.example.i18n.LocalSmusicStrings
import com.example.ui.components.FormatBadge
import com.example.ui.components.SmusicArtwork
import com.example.ui.components.SmusicSwitch
import com.example.ui.components.SquirclePlayButton
import com.example.ui.components.WavySeekbar
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalSmusicUiConfig
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NowPlayingScreen(
    state: PlaybackUiState,
    settings: AppSettings,
    isLiked: Boolean,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenVisualizer: () -> Unit,
    onOpenDrivingMode: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenShareCard: () -> Unit,
    onOpenCastDevices: () -> Unit = {},
    onOpenQuickStudio: () -> Unit = {},
    onOpenContextMenu: (Track) -> Unit
) {
    val track = state.currentTrack ?: return
    val strings = LocalSmusicStrings.current
    val tint by animateColorAsState(state.dynamicTrackColor, label = "np_tint")
    val progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val layoutMode = runCatching { NowPlayingLayout.valueOf(settings.nowPlayingLayout) }
        .getOrDefault(NowPlayingLayout.MATERIAL_YOU)

    val artworkSwipeModifier = if (settings.swipeArtworkToSkip) {
        var totalDrag by remember(track.id) { mutableFloatStateOf(0f) }
        Modifier.pointerInput(track.id, settings.swipeArtworkToSkip) {
            detectHorizontalDragGestures(
                onDragStart = { totalDrag = 0f },
                onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                onDragEnd = {
                    if (totalDrag < -90f) onNext()
                    else if (totalDrag > 90f) onPrev()
                    totalDrag = 0f
                }
            )
        }
    } else Modifier

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        tint.copy(alpha = if (layoutMode == NowPlayingLayout.FULL_BLEED) 0.42f else 0.28f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (layoutMode == NowPlayingLayout.FULL_BLEED) 14.dp else 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("np_collapse_btn")
                ) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Collapse")
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.nowPlaying, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(track.album, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenQuickStudio,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("np_quick_studio_btn")
                    ) {
                        Icon(Icons.Filled.Palette, contentDescription = "Quick Theme & EQ")
                    }
                    IconButton(
                        onClick = onOpenCastDevices,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("np_cast_btn")
                    ) {
                        Icon(Icons.Filled.Cast, contentDescription = "Cast & Devices")
                    }
                    IconButton(
                        onClick = { onOpenContextMenu(track) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("np_more_btn")
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Track Menu")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (layoutMode) {
                NowPlayingLayout.COMPACT -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(artworkSwipeModifier),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SmusicArtwork(
                            artworkRes = track.artworkRes,
                            contentDescription = track.title,
                            seedColor = tint,
                            modifier = Modifier.size(104.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            FormatBadge("${track.format} • ${track.bitrateKbps}k")
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(track.title, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("np_like_btn")
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                NowPlayingLayout.FULL_BLEED -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.02f)
                            .then(artworkSwipeModifier)
                    ) {
                        SmusicArtwork(
                            artworkRes = track.artworkRes,
                            contentDescription = track.title,
                            seedColor = tint,
                            cornerRadius = 28.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "${track.format} • ${track.bitrateKbps}k",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("np_like_btn")
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                NowPlayingLayout.MATERIAL_YOU -> {
                    SmusicArtwork(
                        artworkRes = track.artworkRes,
                        contentDescription = track.title,
                        seedColor = tint,
                        modifier = Modifier
                            .widthIn(max = 310.dp)
                            .fillMaxWidth(0.82f)
                            .aspectRatio(1f)
                            .then(artworkSwipeModifier)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                FormatBadge("${track.format} • ${track.bitrateKbps}k")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("np_like_btn")
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (settings.swipeArtworkToSkip) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Swipe artwork left/right to skip",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Wavy / Pill / Thin Seekbar
            WavySeekbar(
                progress = progress,
                isPlaying = state.isPlaying,
                onSeek = onSeekFraction,
                activeColor = tint
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatDuration(state.positionMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (state.sleepTimerRemainingMs > 0L) {
                    Text(
                        text = "Sleep ${formatDuration(state.sleepTimerRemainingMs)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(formatDuration(state.durationMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.shuffleEnabled) tint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalIconButton(
                    onClick = onPrev,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("np_prev_btn")
                ) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(30.dp))
                }
                SquirclePlayButton(
                    isPlaying = state.isPlaying,
                    onClick = onTogglePlayPause,
                    size = 76.dp,
                    containerColor = tint,
                    contentColor = Color.White,
                    testTag = "np_play_pause_btn"
                )
                FilledTonalIconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("np_next_btn")
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", modifier = Modifier.size(30.dp))
                }
                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                        contentDescription = "Repeat",
                        tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) tint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Tool & Action Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(onClick = onOpenLyrics, modifier = Modifier.testTag("np_lyrics_btn")) {
                    Icon(Icons.Filled.Lyrics, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.lyrics)
                }
                FilledTonalButton(onClick = onOpenQueue, modifier = Modifier.testTag("np_queue_btn")) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.queue)
                }
                FilledTonalButton(onClick = onOpenVisualizer, modifier = Modifier.testTag("np_visualizer_btn")) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.visualizer)
                }
                FilledTonalButton(onClick = onOpenEqualizer, modifier = Modifier.testTag("np_eq_btn")) {
                    Icon(Icons.Filled.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("EQ (${settings.eqPreset})")
                }
                FilledTonalButton(onClick = onOpenSleepTimer, modifier = Modifier.testTag("np_sleep_btn")) {
                    Icon(Icons.Filled.Bedtime, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.sleepTimer)
                }
                FilledTonalButton(onClick = onOpenDrivingMode, modifier = Modifier.testTag("np_drive_btn")) {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.drivingMode)
                }
                FilledTonalButton(onClick = onOpenShareCard, modifier = Modifier.testTag("np_share_btn")) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LiveSyncedLyricsScreen(
    state: PlaybackUiState,
    settings: AppSettings,
    onSeekToMs: (Long) -> Unit,
    onSeekFraction: (Float) -> Unit = {},
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit = {},
    onPrev: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onOpenCastDevices: () -> Unit = {},
    onBack: () -> Unit
) {
    val track = state.currentTrack
    val tint = state.dynamicTrackColor
    val listState = rememberLazyListState()
    val lyrics = track?.lyrics.orEmpty().ifEmpty {
        listOf(
            com.example.data.LyricLine(0L, "Instrumental resonance — breathe & listen"),
            com.example.data.LyricLine(4000L, "Tap any verse to jump in the audio timeline")
        )
    }
    val loopPos = state.positionMs % 12500L
    val activeIdx = lyrics.indexOfLast { loopPos >= it.timestampMs }.coerceAtLeast(0)
    val align = if (settings.lyricsAlignment == LyricsAlignment.CENTER.name) TextAlign.Center else TextAlign.Start
    val progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

    LaunchedEffect(activeIdx, settings.lyricsAutoScroll) {
        if (settings.lyricsAutoScroll && activeIdx in lyrics.indices) {
            runCatching { listState.animateScrollToItem((activeIdx - 1).coerceAtLeast(0)) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        tint.copy(alpha = if (settings.lyricsTranslucentBackdrop) 0.32f else 0.12f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .systemBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(track?.title ?: "Lyrics", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track?.artist ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "((•)) LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            itemsIndexed(lyrics) { idx, line ->
                val active = idx == activeIdx
                Surface(
                    onClick = { onSeekToMs(line.timestampMs) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (active) tint.copy(alpha = 0.16f) else Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = if (align == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start
                    ) {
                        Text(
                            text = line.text,
                            textAlign = align,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = settings.lyricsFontSizeSp.sp,
                                fontWeight = if (active && settings.lyricsBoldActive) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (settings.lyricsShowTranslations) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "[${settings.lyricsTargetLanguage}] ${line.text}",
                                textAlign = align,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = if (active) 0.9f else 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Bottom live controls + seekbar
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                WavySeekbar(
                    progress = progress,
                    isPlaying = state.isPlaying,
                    onSeek = onSeekFraction,
                    activeColor = tint
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenCastDevices) {
                        Icon(Icons.Filled.Cast, contentDescription = "Cast")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconButton(onClick = onPrev) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous")
                        }
                        SquirclePlayButton(
                            isPlaying = state.isPlaying,
                            onClick = onTogglePlayPause,
                            size = 50.dp,
                            containerColor = tint,
                            contentColor = Color.White
                        )
                        IconButton(onClick = onNext) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Next")
                        }
                    }
                    IconButton(onClick = onOpenQueue) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Queue")
                    }
                }
            }
        }
    }
}

@Composable
fun UpNextQueueScreen(
    state: PlaybackUiState,
    autoplayEnabled: Boolean = true,
    onToggleAutoplay: (Boolean) -> Unit = {},
    onClearUpcoming: () -> Unit = {},
    onMoveItem: (Int, Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onPlayAtIndex: (Int) -> Unit,
    onSaveQueueAsPlaylist: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    val nowPlaying = state.currentTrack

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(strings.queue, style = MaterialTheme.typography.headlineSmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onClearUpcoming,
                    enabled = state.queue.size > 1,
                    modifier = Modifier.testTag("queue_clear_btn")
                ) {
                    Text("Clear")
                }
                FilledTonalButton(onClick = onSaveQueueAsPlaylist) {
                    Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save")
                }
            }
        }

        if (nowPlaying != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("NOW PLAYING", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.9f),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmusicArtwork(
                        artworkRes = nowPlaying.artworkRes,
                        contentDescription = nowPlaying.title,
                        cornerRadius = 14.dp,
                        showGlow = false,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(nowPlaying.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${nowPlaying.artist} • ${formatDuration(nowPlaying.durationMs)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Playing Next (${(state.queue.size - 1).coerceAtLeast(0)} upcoming)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(state.queue) { idx, trk ->
                val isCurrent = idx == state.currentIndex
                Surface(
                    onClick = { onPlayAtIndex(idx) },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.8f),
                    color = if (isCurrent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmusicArtwork(
                            artworkRes = trk.artworkRes,
                            contentDescription = trk.title,
                            cornerRadius = 12.dp,
                            showGlow = false,
                            modifier = Modifier.size(46.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(trk.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(trk.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        IconButton(
                            onClick = { if (idx > 0) onMoveItem(idx, idx - 1) },
                            enabled = idx > 0
                        ) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = "Move Up")
                        }
                        IconButton(
                            onClick = { if (idx < state.queue.lastIndex) onMoveItem(idx, idx + 1) },
                            enabled = idx < state.queue.lastIndex
                        ) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Move Down")
                        }
                        IconButton(
                            onClick = { onRemoveItem(idx) },
                            enabled = state.queue.size > 1
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove")
                        }
                    }
                }
            }
        }

        // Bottom Autoplay toggle card
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Autoplay", style = MaterialTheme.typography.titleSmall)
                        Text("Keep playing similar mood when queue ends", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                SmusicSwitch(checked = autoplayEnabled, onCheckedChange = onToggleAutoplay)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackContextMenuSheet(
    track: Track,
    isLiked: Boolean,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleLike: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
    onViewAlbum: () -> Unit,
    onViewArtist: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenShareCard: () -> Unit,
    onEditMetadata: () -> Unit = {},
    onSetRingtone: () -> Unit = {},
    onShowDetails: () -> Unit = {}
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                SmusicArtwork(
                    artworkRes = track.artworkRes,
                    contentDescription = track.title,
                    cornerRadius = 14.dp,
                    showGlow = false,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.title, style = MaterialTheme.typography.titleMedium)
                    Text("${track.artist} • ${track.format} (${track.bitrateKbps} kbps)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Top 3 Quick Action Pill Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onPlayNext(); onDismiss() },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.PlaylistPlay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Next", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = { onAddToQueue(); onDismiss() },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Queue", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = { onOpenShareCard(); onDismiss() },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ListItem(
                headlineContent = { Text(if (isLiked) "Remove from Liked" else "Add to Liked Songs") },
                leadingContent = { Icon(if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null) },
                modifier = Modifier.clickable { onToggleLike(); onDismiss() }
            )
            playlists.take(2).forEach { pl ->
                ListItem(
                    headlineContent = { Text("Add to '${pl.name}'") },
                    leadingContent = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null) },
                    modifier = Modifier.clickable { onAddToPlaylist(pl.id); onDismiss() }
                )
            }
            ListItem(
                headlineContent = { Text("View Album (${track.album})") },
                leadingContent = { Icon(Icons.Filled.Album, contentDescription = null) },
                modifier = Modifier.clickable { onViewAlbum(); onDismiss() }
            )
            ListItem(
                headlineContent = { Text("View Artist (${track.artist})") },
                leadingContent = { Icon(Icons.Filled.Person, contentDescription = null) },
                modifier = Modifier.clickable { onViewArtist(); onDismiss() }
            )
            ListItem(
                headlineContent = { Text("Edit Metadata") },
                leadingContent = { Icon(Icons.Filled.Edit, contentDescription = null) },
                modifier = Modifier
                    .clickable { onDismiss(); onEditMetadata() }
                    .testTag("ctx_edit_metadata")
            )
            ListItem(
                headlineContent = { Text("Set as Ringtone") },
                leadingContent = { Icon(Icons.Filled.NotificationsActive, contentDescription = null) },
                modifier = Modifier
                    .clickable { onDismiss(); onSetRingtone() }
                    .testTag("ctx_set_ringtone")
            )
            ListItem(
                headlineContent = { Text("Track Details") },
                leadingContent = { Icon(Icons.Filled.Info, contentDescription = null) },
                modifier = Modifier
                    .clickable { onDismiss(); onShowDetails() }
                    .testTag("ctx_track_details")
            )
            ListItem(
                headlineContent = { Text("Pro Audio Studio EQ") },
                leadingContent = { Icon(Icons.Filled.Equalizer, contentDescription = null) },
                modifier = Modifier.clickable { onOpenEqualizer(); onDismiss() }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun LiveVisualizerScreen(
    state: PlaybackUiState,
    settings: AppSettings,
    spectrumBins: List<Float>,
    hardwareVisualizerActive: Boolean,
    isLiked: Boolean = false,
    onSelectStyle: (VisualizerStyle) -> Unit,
    onAttachHardwareVisualizer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit = {},
    onPrev: () -> Unit = {},
    onSeekFraction: (Float) -> Unit = {},
    onToggleLike: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentStyle = runCatching { VisualizerStyle.valueOf(settings.visualizerStyle) }.getOrDefault(VisualizerStyle.BARS)
    val tint = state.dynamicTrackColor
    val track = state.currentTrack
    val progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
    var micGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micGranted = granted
        if (granted) onAttachHardwareVisualizer()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C120E))
            .systemBarsPadding()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = if (hardwareVisualizerActive) "Hardware FFT Visualizer" else "Studio Spectrum Visualizer",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            IconButton(
                onClick = {
                    if (!micGranted) micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    else onAttachHardwareVisualizer()
                },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    Icons.Filled.Mic,
                    contentDescription = "Hardware Audio Capture",
                    tint = if (hardwareVisualizerActive) Color(0xFF96C8A8) else Color.White.copy(alpha = 0.7f)
                )
            }
        }

        // Mode Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VisualizerStyle.entries.forEach { style ->
                FilterChip(
                    selected = currentStyle == style,
                    onClick = { onSelectStyle(style) },
                    label = { Text(style.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        // Fullscreen Canvas Visualizer with subtle Grid Lines
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val midY = h / 2f
                val cx = w / 2f
                val bins = spectrumBins.ifEmpty { List(32) { 0.2f } }

                // Subtle studio frequency grid lines
                val gridColor = Color.White.copy(alpha = 0.06f)
                for (i in 1..4) {
                    val gy = h * (i / 5f)
                    drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1.dp.toPx())
                }
                for (i in 1..5) {
                    val gx = w * (i / 6f)
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1.dp.toPx())
                }

                when (currentStyle) {
                    VisualizerStyle.BARS -> {
                        val barW = w / (bins.size * 1.45f)
                        val step = w / bins.size
                        bins.forEachIndexed { idx, amp ->
                            val barH = (amp * h * 0.72f).coerceAtLeast(12f)
                            val x = idx * step + (step - barW) / 2f
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFFC86D51), tint)),
                                topLeft = Offset(x, midY - barH / 2f),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                            )
                        }
                    }
                    VisualizerStyle.WAVE -> {
                        val path = Path()
                        bins.forEachIndexed { idx, amp ->
                            val x = (idx.toFloat() / (bins.size - 1)) * w
                            val sign = if (idx % 2 == 0) 1f else -1f
                            val y = midY + sign * amp * (h * 0.34f)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF96C8A8),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    VisualizerStyle.ORB -> {
                        val avg = bins.average().toFloat()
                        val baseR = (minOf(w, h) * 0.22f) * (0.8f + avg * 0.8f)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFFC86D51), tint, Color.Transparent)),
                            radius = baseR * 1.4f,
                            center = Offset(cx, midY)
                        )
                        bins.forEachIndexed { idx, amp ->
                            val angle = (idx.toFloat() / bins.size) * 2f * PI.toFloat()
                            val r1 = baseR
                            val r2 = baseR + amp * 110f
                            drawLine(
                                color = Color(0xFFFBF8F4).copy(alpha = 0.85f),
                                start = Offset(cx + cos(angle) * r1, midY + sin(angle) * r1),
                                end = Offset(cx + cos(angle) * r2, midY + sin(angle) * r2),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    VisualizerStyle.PARTICLES -> {
                        bins.forEachIndexed { idx, amp ->
                            val angle = idx * 0.55f + amp * 4f
                            val dist = (minOf(w, h) * 0.42f) * (0.25f + amp * 0.75f)
                            val px = cx + cos(angle) * dist
                            val py = midY + sin(angle) * dist
                            drawCircle(
                                color = if (idx % 3 == 0) Color(0xFFC86D51) else Color(0xFF96C8A8),
                                radius = (6f + amp * 18f),
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }
        }

        // Track metadata + heart + queue
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (track != null) {
                SmusicArtwork(
                    artworkRes = track.artworkRes,
                    contentDescription = track.title,
                    cornerRadius = 14.dp,
                    showGlow = false,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(track?.title ?: "SMUSIC", style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                Text(track?.artist ?: "SAID BOUDHIM", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC2C8C0), maxLines = 1)
            }
            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) Color(0xFFC86D51) else Color.White
                )
            }
            IconButton(onClick = onOpenQueue) {
                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Queue", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        WavySeekbar(
            progress = progress,
            isPlaying = state.isPlaying,
            onSeek = onSeekFraction,
            activeColor = Color(0xFF96C8A8),
            inactiveColor = Color(0xFF2B3B2F)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, color = Color(0xFFC2C8C0))
            Text(formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, color = Color(0xFFC2C8C0))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            IconButton(onClick = onPrev) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            SquirclePlayButton(
                isPlaying = state.isPlaying,
                onClick = onTogglePlayPause,
                size = 64.dp,
                containerColor = tint,
                contentColor = Color.White
            )
            IconButton(onClick = onNext) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun DrivingModeScreen(
    state: PlaybackUiState,
    isLiked: Boolean,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleLike: () -> Unit,
    onExit: () -> Unit
) {
    val track = state.currentTrack
    val progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
    var showVoiceSheet by remember { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()?.lowercase().orEmpty()
            when {
                "next" in spoken || "skip" in spoken -> onNext()
                "prev" in spoken || "back" in spoken -> onPrev()
                "like" in spoken || "favorite" in spoken -> onToggleLike()
                "play" in spoken || "pause" in spoken || "stop" in spoken -> onTogglePlayPause()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F0B))
            .systemBarsPadding()
            .padding(22.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = Color(0xFF96C8A8), modifier = Modifier.size(28.dp))
                Text("DRIVING MODE", style = MaterialTheme.typography.titleMedium, color = Color(0xFF96C8A8))
            }
            OutlinedButton(
                onClick = onExit,
                modifier = Modifier
                    .height(52.dp)
                    .testTag("exit_driving_mode_btn")
            ) {
                Text("Exit", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (track != null) {
                SmusicArtwork(
                    artworkRes = track.artworkRes,
                    contentDescription = track.title,
                    cornerRadius = 24.dp,
                    modifier = Modifier.size(124.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            Text(
                text = track?.title ?: "Ready",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = track?.artist ?: "",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFC2C8C0),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(20.dp))
            WavySeekbar(
                progress = progress,
                isPlaying = state.isPlaying,
                onSeek = onSeekFraction,
                activeColor = Color(0xFF96C8A8),
                inactiveColor = Color(0xFF2B3B2F)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(state.positionMs), style = MaterialTheme.typography.labelLarge, color = Color(0xFFC2C8C0))
                Text(formatDuration(state.durationMs), style = MaterialTheme.typography.labelLarge, color = Color(0xFFC2C8C0))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onPrev,
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1F2D23),
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(42.dp))
                }
            }
            SquirclePlayButton(
                isPlaying = state.isPlaying,
                onClick = onTogglePlayPause,
                size = 104.dp,
                containerColor = Color(0xFF3F624D),
                contentColor = Color.White
            )
            Surface(
                onClick = onNext,
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1F2D23),
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(42.dp))
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Say Next, Previous, Play, Pause, or Like")
                    }
                    runCatching { speechLauncher.launch(intent) }
                        .onFailure { showVoiceSheet = true }
                },
                shape = CircleShape,
                color = Color(0xFF18241C),
                border = BorderStroke(1.dp, Color(0xFF3F624D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("driving_voice_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = Color(0xFF96C8A8))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Tap to speak • Voice Control", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }

            Button(
                onClick = onToggleLike,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Icon(if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(if (isLiked) "Liked Track" else "Like Track", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showVoiceSheet) {
        AlertDialog(
            onDismissRequest = { showVoiceSheet = false },
            title = { Text("Quick Hands-Free Command") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onTogglePlayPause(); showVoiceSheet = false }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.isPlaying) "Pause Playback" else "Resume Playback")
                    }
                    FilledTonalButton(onClick = { onNext(); showVoiceSheet = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Next Track")
                    }
                    FilledTonalButton(onClick = { onPrev(); showVoiceSheet = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Previous Track")
                    }
                    FilledTonalButton(onClick = { onToggleLike(); showVoiceSheet = false }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isLiked) "Unlike Track" else "Like Current Track")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceSheet = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SleepTimerScreen(
    remainingMs: Long,
    fadeOutEnabled: Boolean,
    dimScreenEnabled: Boolean = false,
    onToggleFadeOut: (Boolean) -> Unit,
    onToggleDimScreen: (Boolean) -> Unit = {},
    onStartTimer: (Int) -> Unit,
    onStartEndOfTrack: () -> Unit = {},
    onCancelTimer: () -> Unit,
    onBack: () -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(30) }
    var dialAngle by remember { mutableFloatStateOf(90f) }
    val activeColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Sleep Timer", style = MaterialTheme.typography.headlineSmall)
        }

        // Interactive Circular Dial
        Box(
            modifier = Modifier
                .size(230.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val rad = atan2(change.position.y - cy, change.position.x - cx)
                        val deg = ((rad * 180f / PI.toFloat()) + 90f + 360f) % 360f
                        dialAngle = deg
                        selectedMinutes = ((deg / 360f) * 120f).roundToInt().coerceIn(5, 120)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 20.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val sweep = (selectedMinutes / 120f) * 360f
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = activeColor)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (remainingMs > 0L) formatDuration(remainingMs) else "$selectedMinutes min",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = if (remainingMs > 0L) "Remaining" else "Drag dial (5–120m)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(15, 30, 45, 60).forEach { mins ->
                FilterChip(
                    selected = selectedMinutes == mins,
                    onClick = { selectedMinutes = mins },
                    label = { Text("${mins}m") }
                )
            }
            FilterChip(
                selected = false,
                onClick = onStartEndOfTrack,
                label = { Text("End of track") },
                modifier = Modifier.testTag("sleep_end_of_track_chip")
            )
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Smooth 15s Volume Fade-Out", style = MaterialTheme.typography.titleMedium)
                        Text("Gradually lowers playback volume before pausing", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    SmusicSwitch(checked = fadeOutEnabled, onCheckedChange = onToggleFadeOut)
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dim screen at night", style = MaterialTheme.typography.titleMedium)
                        Text("Lower screen brightness softly while timer is active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    SmusicSwitch(checked = dimScreenEnabled, onCheckedChange = onToggleDimScreen)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (remainingMs > 0L) {
                OutlinedButton(
                    onClick = onCancelTimer,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Text("Stop Timer")
                }
            }
            Button(
                onClick = { onStartTimer(selectedMinutes) },
                modifier = Modifier
                    .weight(1.4f)
                    .height(54.dp)
                    .testTag("start_sleep_timer_btn")
            ) {
                Text("Start ${selectedMinutes}m Timer")
            }
        }
    }
}
