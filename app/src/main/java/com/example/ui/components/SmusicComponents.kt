package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SeekbarStyle
import com.example.data.Track
import com.example.ui.theme.LocalSmusicUiConfig
import kotlin.math.PI
import kotlin.math.sin

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}

@Composable
fun SmusicArtwork(
    artworkRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    seedColor: Color = MaterialTheme.colorScheme.primary,
    cornerRadius: Dp = LocalSmusicUiConfig.current.cornerRadiusDp,
    showGlow: Boolean = LocalSmusicUiConfig.current.artworkGlowEnabled
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .then(
                if (showGlow) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = seedColor.copy(alpha = 0.45f),
                        spotColor = seedColor.copy(alpha = 0.45f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun SquirclePlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    testTag: String = "squircle_play_button"
) {
    val uiConfig = LocalSmusicUiConfig.current
    val view = LocalView.current
    val corner by animateDpAsState(
        targetValue = if (isPlaying) size / 2f else (size * 0.30f),
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "squircle_corner"
    )
    val bg by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(220),
        label = "squircle_bg"
    )
    Surface(
        onClick = {
            if (uiConfig.hapticFeedback) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onClick()
        },
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = contentColor,
        tonalElevation = 4.dp,
        modifier = modifier
            .size(size)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

@Composable
fun WavySeekbar(
    progress: Float,
    isPlaying: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    style: SeekbarStyle = LocalSmusicUiConfig.current.seekbarStyle,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.outlineVariant
) {
    var dragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(progress) }
    val displayProgress = if (dragging) dragProgress else progress.coerceIn(0f, 1f)

    val infiniteTransition = rememberInfiniteTransition(label = "wavy_phase")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .testTag("wavy_seekbar")
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeek(frac)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        dragProgress = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        dragProgress = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        onSeek(dragProgress)
                        dragging = false
                    },
                    onDragCancel = { dragging = false }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midY = size.height / 2f
            val padX = 10.dp.toPx()
            val trackW = (size.width - padX * 2f).coerceAtLeast(1f)
            val splitX = padX + trackW * displayProgress

            when (style) {
                SeekbarStyle.WAVY -> {
                    // Inactive straight track
                    drawLine(
                        color = inactiveColor,
                        start = Offset(splitX, midY),
                        end = Offset(padX + trackW, midY),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Active animated sinusoidal waveform
                    val amp = if (isPlaying) 4.5.dp.toPx() else 1.5.dp.toPx()
                    val waveLen = 22.dp.toPx()
                    val path = Path()
                    val step = 2.5f
                    var x = padX
                    var first = true
                    while (x <= splitX) {
                        val y = midY + sin(((x - padX) / waveLen) * 2f * PI.toFloat() - phase) * amp
                        if (first) {
                            path.moveTo(x, y)
                            first = false
                        } else {
                            path.lineTo(x, y)
                        }
                        x += step
                    }
                    if (!first) {
                        drawPath(
                            path = path,
                            color = activeColor,
                            style = Stroke(
                                width = 4.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    // Pill thumb
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset(splitX - 3.dp.toPx(), midY - 10.dp.toPx()),
                        size = Size(6.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
                SeekbarStyle.PILL -> {
                    val h = 10.dp.toPx()
                    drawRoundRect(
                        color = inactiveColor,
                        topLeft = Offset(padX, midY - h / 2f),
                        size = Size(trackW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset(padX, midY - h / 2f),
                        size = Size((splitX - padX).coerceAtLeast(h), h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                    drawCircle(
                        color = activeColor,
                        radius = 9.dp.toPx(),
                        center = Offset(splitX, midY)
                    )
                }
                SeekbarStyle.THIN -> {
                    drawLine(
                        color = inactiveColor,
                        start = Offset(padX, midY),
                        end = Offset(padX + trackW, midY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = activeColor,
                        start = Offset(padX, midY),
                        end = Offset(splitX, midY),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = activeColor,
                        radius = 6.dp.toPx(),
                        center = Offset(splitX, midY)
                    )
                }
            }
        }
    }
}

@Composable
fun SmusicSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiConfig = LocalSmusicUiConfig.current
    val view = LocalView.current
    Switch(
        checked = checked,
        onCheckedChange = {
            if (uiConfig.hapticFeedback) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            onCheckedChange(it)
        },
        modifier = modifier.minimumInteractiveComponentSize(),
        thumbContent = if (checked) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            }
        } else null
    )
}

@Composable
fun FormatBadge(text: String, modifier: Modifier = Modifier) {
    if (!LocalSmusicUiConfig.current.showFormatBadges) return
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun TrackRowCard(
    track: Track,
    isPlaying: Boolean,
    isLiked: Boolean,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiConfig = LocalSmusicUiConfig.current
    val border = if (uiConfig.highContrastOutlines) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    } else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape((uiConfig.cornerRadiusDp * 0.85f).coerceAtLeast(8.dp)),
        color = if (isPlaying) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = border,
        tonalElevation = if (isPlaying) 3.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_row_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmusicArtwork(
                artworkRes = track.artworkRes,
                contentDescription = track.title,
                seedColor = Color(track.seedColorHex),
                cornerRadius = (uiConfig.cornerRadiusDp * 0.55f).coerceAtLeast(6.dp),
                showGlow = false,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${track.artist} • ${formatDuration(track.durationMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    FormatBadge(track.format)
                }
            }
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("like_track_${track.id}")
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Like track",
                    tint = if (isLiked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("more_track_${track.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Track options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    track: Track,
    isPlaying: Boolean,
    progress: Float,
    dynamicTrackColor: Color,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiConfig = LocalSmusicUiConfig.current
    val shape = RoundedCornerShape(uiConfig.cornerRadiusDp.coerceIn(12.dp, 32.dp))

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, dynamicTrackColor.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onExpand)
            .testTag("mini_player_bar")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            dynamicTrackColor.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmusicArtwork(
                    artworkRes = track.artworkRes,
                    contentDescription = track.title,
                    seedColor = dynamicTrackColor,
                    cornerRadius = (uiConfig.cornerRadiusDp * 0.55f).coerceAtLeast(6.dp),
                    showGlow = false,
                    modifier = Modifier.size(46.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SquirclePlayButton(
                    isPlaying = isPlaying,
                    onClick = onTogglePlayPause,
                    size = 44.dp,
                    containerColor = dynamicTrackColor,
                    contentColor = Color.White,
                    testTag = "mini_play_pause"
                )
                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next track",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            // Thin progress bar along bottom edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(dynamicTrackColor)
                )
            }
        }
    }
}
