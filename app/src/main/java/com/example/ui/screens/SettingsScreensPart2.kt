package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.OutputAudioDevice
import com.example.audio.PlaybackUiState
import com.example.core.AppIdentity
import com.example.core.UriValidator
import com.example.data.AppSettings
import com.example.data.AudioQuality
import com.example.data.Track
import com.example.data.WidgetBgStyle
import com.example.i18n.LocalSmusicStrings
import com.example.ui.components.SmusicArtwork
import com.example.ui.components.SmusicSwitch
import com.example.ui.components.WavySeekbar
import com.example.ui.theme.LocalSmusicUiConfig
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfflineLocalScannerScreen(
    settings: AppSettings = AppSettings(),
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit = {},
    localTracks: List<Track>,
    onScanDeviceMediaStore: () -> Unit,
    onImportAudioUri: (Uri) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiConfig = LocalSmusicUiConfig.current
    var showPermModal by remember { mutableStateOf(false) }

    val audioPerm = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onScanDeviceMediaStore()
    }
    val filePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(onImportAudioUri)
    }
    val folderPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
        treeUri?.lastPathSegment?.let { seg ->
            val cleanFolder = seg.substringAfterLast(":").ifBlank { "Selected Folder" }
            onUpdateSettings { s ->
                s.copy(scannedFolders = (s.scannedFolders + cleanFolder).distinct())
            }
        }
    }

    SettingsScaffold(title = LocalSmusicStrings.current.localScanner, onBack = onBack) {
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Allowed Local Formats", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = UriValidator.ALLOWED_AUDIO_EXTENSIONS.joinToString(" • ") { ".${it.uppercase()}" },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, audioPerm) == PackageManager.PERMISSION_GRANTED
                    if (granted) onScanDeviceMediaStore() else showPermModal = true
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("scan_mediastore_btn")
            ) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scan Device")
            }
            OutlinedButton(
                onClick = { filePickerLauncher.launch(arrayOf("audio/*")) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("pick_audio_file_btn")
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pick File")
            }
        }

        // Scanned Folders Checkboxes
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Scanned Folders", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { folderPickerLauncher.launch(null) }) {
                        Text("+ Add folder")
                    }
                }
                listOf("Music", "Downloads", "Recordings", "Podcasts").forEach { folder ->
                    val checked = folder in settings.scannedFolders
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings { s ->
                                    val next = if (checked) s.scannedFolders - folder else s.scannedFolders + folder
                                    s.copy(scannedFolders = next)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("/storage/emulated/0/$folder", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                settings.scannedFolders.filterNot { it in listOf("Music", "Downloads", "Recordings", "Podcasts") }.forEach { custom ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = true, onCheckedChange = {
                            onUpdateSettings { s -> s.copy(scannedFolders = s.scannedFolders - custom) }
                        })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(custom, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        SettingSliderCard(
            title = "Ignore Short Clips Under",
            valueLabel = "${settings.ignoreShortClipsSec}s",
            value = settings.ignoreShortClipsSec.toFloat(),
            range = 0f..120f
        ) { v -> onUpdateSettings { it.copy(ignoreShortClipsSec = v.roundToInt()) } }

        SettingToggleCard(
            title = "Skip WhatsApp Voice Notes",
            subtitle = "Exclude short PTT & voice note recordings from library",
            checked = settings.skipVoiceNotes
        ) { c -> onUpdateSettings { it.copy(skipVoiceNotes = c) } }

        // Offline Download Rules
        Text("Offline Downloads", style = MaterialTheme.typography.titleMedium)
        SettingToggleCard(
            title = "Download over Wi-Fi Only",
            subtitle = "Prevent mobile data usage during offline caching",
            checked = settings.wifiOnlyDownloads
        ) { c -> onUpdateSettings { it.copy(wifiOnlyDownloads = c) } }

        SettingToggleCard(
            title = "Auto-Download Liked Songs",
            subtitle = "Keep all liked tracks cached offline automatically",
            checked = settings.autoDownloadLiked
        ) { c -> onUpdateSettings { it.copy(autoDownloadLiked = c) } }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AudioQuality.entries.forEach { q ->
                FilterChip(
                    selected = settings.downloadQuality == q.name,
                    onClick = { onUpdateSettings { it.copy(downloadQuality = q.name) } },
                    label = { Text("DL: ${q.name.replace("_", " ")}") }
                )
            }
        }

        Text("Scanned Local Tracks (${localTracks.size})", style = MaterialTheme.typography.titleMedium)
        if (localTracks.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No external local tracks imported yet. Tap 'Scan Device' or 'Pick File' to import validated audio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            localTracks.forEach { trk ->
                Surface(
                    onClick = { onPlayTrack(trk, localTracks) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AudioFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(trk.title, style = MaterialTheme.typography.titleSmall)
                            Text("${trk.artist} • ${trk.format}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play")
                    }
                }
            }
        }
    }

    if (showPermModal) {
        AudioPermissionModal(
            onAllow = {
                showPermModal = false
                permLauncher.launch(audioPerm)
            },
            onSelectFolders = {
                showPermModal = false
                folderPickerLauncher.launch(null)
            },
            onDismiss = { showPermModal = false }
        )
    }
}

@Composable
fun WidgetsNotificationsScreen(
    settings: AppSettings,
    currentTrack: Track?,
    isPlaying: Boolean = false,
    onTogglePlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onPrev: () -> Unit = {},
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    val bgStyle = runCatching { WidgetBgStyle.valueOf(settings.widgetBgStyle) }.getOrDefault(WidgetBgStyle.TONAL)
    val widgetColor = when (bgStyle) {
        WidgetBgStyle.TONAL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = settings.widgetTransparency)
        WidgetBgStyle.FROSTED -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = settings.widgetTransparency)
        WidgetBgStyle.DARK -> Color(0xFF141E17).copy(alpha = settings.widgetTransparency)
    }
    val widgetTextColor = if (bgStyle == WidgetBgStyle.DARK) Color.White else MaterialTheme.colorScheme.onPrimaryContainer

    SettingsScaffold(title = LocalSmusicStrings.current.widgetsNotifications, onBack = onBack) {
        Text("Live 4×2 Widget Preview", style = MaterialTheme.typography.titleMedium)
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = widgetColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmusicArtwork(
                        artworkRes = currentTrack?.artworkRes ?: R.drawable.img_album_forest_echoes_1796851429982,
                        contentDescription = "Widget preview",
                        cornerRadius = 18.dp,
                        showGlow = false,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentTrack?.title ?: "Morning Canopy", style = MaterialTheme.typography.titleMedium, color = widgetTextColor, maxLines = 1)
                        Text(currentTrack?.artist ?: "Noor & The Pines", style = MaterialTheme.typography.bodySmall, color = widgetTextColor.copy(alpha = 0.78f), maxLines = 1)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPrev) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Prev", tint = widgetTextColor)
                        }
                        Surface(
                            onClick = onTogglePlayPause,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(onClick = onNext) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = widgetTextColor)
                        }
                    }
                }
                WavySeekbar(progress = 0.45f, isPlaying = isPlaying, onSeek = {})
            }
        }

        Text("Widget Background Style", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            WidgetBgStyle.entries.forEachIndexed { idx, style ->
                SegmentedButton(
                    selected = bgStyle == style,
                    onClick = { onUpdateSettings { it.copy(widgetBgStyle = style.name) } },
                    shape = SegmentedButtonDefaults.itemShape(idx, WidgetBgStyle.entries.size)
                ) {
                    Text(style.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        SettingSliderCard(
            title = "Widget Transparency",
            valueLabel = "${(settings.widgetTransparency * 100).roundToInt()}%",
            value = settings.widgetTransparency,
            range = 0.4f..1.0f
        ) { v -> onUpdateSettings { it.copy(widgetTransparency = v) } }

        SettingToggleCard("Match Wallpaper Color", "Tint home widget dynamically from wallpaper", settings.widgetMatchWallpaper) { c ->
            onUpdateSettings { it.copy(widgetMatchWallpaper = c) }
        }
        SettingToggleCard("Compact Media Notification", "Use 3-action compact notification layout", settings.compactNotification) { c ->
            onUpdateSettings { it.copy(compactNotification = c) }
        }
        SettingToggleCard("Lockscreen Dynamic Artwork", "Display album art on system media session", settings.lockscreenArtwork) { c ->
            onUpdateSettings { it.copy(lockscreenArtwork = c) }
        }
        SettingToggleCard("Lockscreen Seekbar", "Allow scrubbing track position from lockscreen", settings.lockscreenSeekbar) { c ->
            onUpdateSettings { it.copy(lockscreenSeekbar = c) }
        }
        SettingToggleCard("Lockscreen Favorite Heart", "Quick like toggle directly inside system notification", settings.lockscreenFavoriteBtn) { c ->
            onUpdateSettings { it.copy(lockscreenFavoriteBtn = c) }
        }
    }
}

@Composable
fun CastAudioDevicesScreen(
    settings: AppSettings = AppSettings(),
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit = {},
    initialVolumePercent: Int = 70,
    onVolumeChange: (Int) -> Unit = {},
    getDevices: () -> List<OutputAudioDevice>,
    onBack: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    var devices by remember { mutableStateOf(getDevices()) }
    var selectedDeviceId by remember { mutableIntStateOf(devices.firstOrNull { it.isActive }?.id ?: devices.firstOrNull()?.id ?: 1) }
    var volumePct by remember { mutableIntStateOf(initialVolumePercent) }

    val activeDevice = devices.firstOrNull { it.id == selectedDeviceId } ?: devices.firstOrNull()

    SettingsScaffold(title = LocalSmusicStrings.current.castDevices, onBack = onBack) {
        if (activeDevice != null) {
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Speaker, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ACTIVE OUTPUT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(activeDevice.name, style = MaterialTheme.typography.titleMedium)
                        }
                        Text("$volumePct%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = volumePct.toFloat(),
                            onValueChange = { v ->
                                val pct = v.roundToInt()
                                volumePct = pct
                                onVolumeChange(pct)
                            },
                            valueRange = 0f..100f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        SettingToggleCard(
            title = "Multi-Room / Group Speakers",
            subtitle = "Synchronize playback across grouped wireless outputs",
            checked = settings.multiRoomGrouped
        ) { c -> onUpdateSettings { it.copy(multiRoomGrouped = c) } }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Detected Output Hardware", style = MaterialTheme.typography.titleMedium)
            FilledTonalButton(onClick = { devices = getDevices() }) { Text("Refresh") }
        }
        devices.forEach { dev ->
            val selected = dev.id == selectedDeviceId
            Surface(
                onClick = { selectedDeviceId = dev.id },
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (dev.typeLabel.contains("Speaker")) Icons.Filled.Speaker else Icons.Filled.Headphones,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dev.name, style = MaterialTheme.typography.titleSmall)
                        Text(dev.typeLabel, style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun SmartwatchWearPreviewScreen(
    settings: AppSettings = AppSettings(),
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit = {},
    state: PlaybackUiState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onBack: () -> Unit
) {
    val progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

    SettingsScaffold(title = LocalSmusicStrings.current.smartwatchPreview, onBack = onBack) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Wear OS Circular Remote", style = MaterialTheme.typography.titleMedium)
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = "● Connected",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.size(268.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 6.dp.toPx()
                    drawArc(
                        color = Color(0xFF283A2D),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF96C8A8),
                        startAngle = -90f,
                        sweepAngle = (progress * 360f).coerceAtLeast(12f),
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF101812),
                    tonalElevation = 8.dp,
                    modifier = Modifier.size(248.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.Watch, contentDescription = null, tint = Color(0xFF96C8A8), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.currentTrack?.title ?: "SMUSIC",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = state.currentTrack?.artist ?: "SAID BOUDHIM",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC2C8C0),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onPrev) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = "Prev", tint = Color.White)
                            }
                            Surface(
                                onClick = onTogglePlayPause,
                                shape = CircleShape,
                                color = Color(0xFF3F624D),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color.White
                                    )
                                }
                            }
                            IconButton(onClick = onNext) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Text("Watch Sync", style = MaterialTheme.typography.titleMedium)
        SettingToggleCard("Auto-Sync Liked Songs", "Mirror favorite tracks to Wear OS watch", settings.watchAutoSyncLiked) { c ->
            onUpdateSettings { it.copy(watchAutoSyncLiked = c) }
        }
        SettingToggleCard("Download over Wi-Fi", "Only transfer offline watch tracks on Wi-Fi", settings.watchWifiDownload) { c ->
            onUpdateSettings { it.copy(watchWifiDownload = c) }
        }
        SettingToggleCard("Show Media Tile", "Pin quick playback tile in Wear OS carousel", settings.watchMediaTile) { c ->
            onUpdateSettings { it.copy(watchMediaTile = c) }
        }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Watch Storage", style = MaterialTheme.typography.titleSmall)
                    Text("1.2 GB / 8 GB", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { 0.16f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
            }
        }
    }
}

@Composable
fun LiveJamShareCardScreen(
    state: PlaybackUiState,
    onShowMessage: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val track = state.currentTrack
    val tint = state.dynamicTrackColor
    val uiConfig = LocalSmusicUiConfig.current
    var jamActive by remember { mutableStateOf(false) }
    val jamCode = remember(track?.id) { "SM-${((track?.title?.hashCode() ?: 4029) and 0x0FFF) + 1000}" }
    val shareLink = "https://smusic.app/jam/$jamCode?track=${track?.id ?: "tr_canopy"}"

    SettingsScaffold(title = LocalSmusicStrings.current.liveJamShare, onBack = onBack) {
        // Live Jam Session Card
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.9f),
            color = if (jamActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Live Jam Session", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (jamActive) "Hosting room #$jamCode" else "Listen & queue tracks together",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(onClick = { jamActive = !jamActive }) {
                        Text(if (jamActive) "End Jam" else "Start Jam")
                    }
                }
                if (jamActive) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(shareLink))
                            onShowMessage("Jam invite link copied")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Room Link (#$jamCode)")
                    }
                }
            }
        }

        // Visual Track Share Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(uiConfig.cornerRadiusDp))
                .background(Brush.linearGradient(listOf(tint, Color(0xFF141E17))))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                SmusicArtwork(
                    artworkRes = track?.artworkRes ?: R.drawable.img_album_forest_echoes_1796851429982,
                    contentDescription = "Share Card Art",
                    modifier = Modifier.size(156.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(track?.title ?: "Morning Canopy", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(track?.artist ?: "Noor & The Pines", style = MaterialTheme.typography.bodyLarge, color = Color(0xFFE0E5DF))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Equalizer, contentDescription = null, tint = Color(0xFF96C8A8), modifier = Modifier.size(18.dp))
                    Text("${AppIdentity.APP_NAME} • ${track?.format ?: "FLAC"}", style = MaterialTheme.typography.labelMedium, color = Color(0xFFC86D51))
                    Icon(Icons.Filled.QrCode2, contentDescription = "QR Badge", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(shareLink))
                    onShowMessage("Track link copied")
                },
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Link")
            }
            Button(
                onClick = {
                    val shareText = "Listening to ${track?.title ?: "Music"} by ${track?.artist ?: "Artist"} on ${AppIdentity.APP_NAME}\n$shareLink"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Track"))
                },
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Card")
            }
        }
    }
}

@Composable
fun AccessibilityHapticsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = LocalSmusicStrings.current.accessibilityHaptics, onBack = onBack) {
        SettingToggleCard("Tactile Haptic Feedback", "Subtle click vibration on play, pause, and switches", settings.hapticFeedback) { c ->
            onUpdateSettings { it.copy(hapticFeedback = c) }
        }
        SettingToggleCard("Beat-Synced Haptics", "Gentle rhythmic pulse synced to tempo during playback", settings.beatSyncedHaptics) { c ->
            onUpdateSettings { it.copy(beatSyncedHaptics = c) }
        }
        SettingToggleCard("Mono Audio", "Combine left and right audio channels into single stream", settings.monoAudio) { c ->
            onUpdateSettings { it.copy(monoAudio = c) }
        }
        SettingToggleCard("High-Contrast Card Outlines", "Crisp 1dp outlines around track and setting cards", settings.highContrastOutlines) { c ->
            onUpdateSettings { it.copy(highContrastOutlines = c) }
        }
        SettingToggleCard("TalkBack Screen Reader Hints", "Enhanced semantic descriptions across player actions", settings.talkbackHints) { c ->
            onUpdateSettings { it.copy(talkbackHints = c) }
        }

        Text("Touch Targets", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !settings.extraTouchTargets,
                onClick = { onUpdateSettings { it.copy(extraTouchTargets = false) } },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) {
                Text("Standard")
            }
            SegmentedButton(
                selected = settings.extraTouchTargets,
                onClick = { onUpdateSettings { it.copy(extraTouchTargets = true) } },
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) {
                Text("Large (48dp+)")
            }
        }
    }
}

@Composable
fun PrivacyScrobblingScreen(
    settings: AppSettings,
    integrityVerified: Boolean,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onExportData: () -> Unit = {},
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    SettingsScaffold(title = LocalSmusicStrings.current.privacyScrobbling, onBack = onBack) {
        SettingToggleCard("Private Session", "Listen ephemerally without updating stats or history", settings.privateSession) { c ->
            onUpdateSettings { it.copy(privateSession = c) }
        }
        SettingToggleCard("Pause Search History", "Do not record new search queries in Explore", settings.pauseSearchHistory) { c ->
            onUpdateSettings { it.copy(pauseSearchHistory = c) }
        }
        SettingToggleCard("Local Scrobbling History", "Track listening time and top moods locally on device", settings.scrobbleHistoryEnabled) { c ->
            onUpdateSettings { it.copy(scrobbleHistoryEnabled = c) }
        }
        SettingToggleCard("Pause History Recording", "Temporarily listen without updating stats", settings.pauseHistory) { c ->
            onUpdateSettings { it.copy(pauseHistory = c) }
        }

        Text("External Scrobbling", style = MaterialTheme.typography.titleMedium)
        SettingToggleCard("Last.fm Scrobbling", "Log local play metadata in Last.fm compatible format", settings.lastFmScrobble) { c ->
            onUpdateSettings { it.copy(lastFmScrobble = c) }
        }
        SettingToggleCard("ListenBrainz Scrobbling", "Queue plays for ListenBrainz open stats sync", settings.listenBrainzScrobble) { c ->
            onUpdateSettings { it.copy(listenBrainzScrobble = c) }
        }

        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (integrityVerified) "Local storage signed & verified (no cleartext traffic, backup disabled)." else "Tampered record rejected cleanly.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledTonalButton(onClick = onExportData, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("Export My Data")
            }
            OutlinedButton(onClick = onClearHistory, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("Clear History")
            }
        }
    }
}

@Composable
fun AppPermissionsBatteryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val uiConfig = LocalSmusicUiConfig.current
    val audioPerm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    var refreshTick by remember { mutableIntStateOf(0) }
    val audioGranted = remember(refreshTick) { ContextCompat.checkSelfPermission(context, audioPerm) == PackageManager.PERMISSION_GRANTED }
    val micGranted = remember(refreshTick) { ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED }
    val notifGranted = remember(refreshTick) {
        if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }
    val pm = remember { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    val batteryUnrestricted = remember(refreshTick) { pm?.isIgnoringBatteryOptimizations(context.packageName) == true }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refreshTick++
    }

    val grantedCount = listOf(audioGranted, notifGranted, micGranted).count { it }

    SettingsScaffold(title = LocalSmusicStrings.current.permissionsBattery, onBack = onBack) {
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.BatteryChargingFull, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Keep music playing without interruption", style = MaterialTheme.typography.titleMedium)
                    Text("Grant audio, notification, and unrestricted battery access.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Permission Readiness", style = MaterialTheme.typography.titleSmall)
                    Text("$grantedCount of 3 granted", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { grantedCount / 3f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
            }
        }

        listOf(
            Triple("Local Audio Storage", audioGranted, audioPerm),
            Triple("Notifications & Sleep Alerts", notifGranted, if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null),
            Triple("Visualizer Audio FFT", micGranted, Manifest.permission.RECORD_AUDIO)
        ).forEach { (label, granted, permKey) ->
            Surface(
                onClick = {
                    if (!granted && permKey != null) permLauncher.launch(permKey)
                },
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (granted) "Granted" else "Tap to Grant",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Battery Optimization", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (batteryUnrestricted) "Unrestricted" else "System Optimized",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Button(
            onClick = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Open System App & Battery Settings")
        }
    }
}

@Composable
fun AboutScreen(
    integrityVerified: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    var showLicenses by remember { mutableStateOf(false) }
    var showUpdateStatus by remember { mutableStateOf(false) }

    SettingsScaffold(title = strings.aboutSmusic, onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmusicArtwork(
                artworkRes = R.drawable.ic_smusic_foreground_art_1796851428043,
                contentDescription = "SMUSIC Logo",
                cornerRadius = 26.dp,
                modifier = Modifier.size(92.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = AppIdentity.APP_NAME,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.testTag("about_app_name")
            )
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = "Version ${AppIdentity.VERSION_NAME} (Material You)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // What's New in v1.0
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("What's New in v${AppIdentity.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Equalizer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("10-Band Parametric EQ", style = MaterialTheme.typography.titleSmall)
                        Text("Fine-tune your audio with precision curve controls", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Watch, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Wear OS Media Tile", style = MaterialTheme.typography.titleSmall)
                        Text("Control playback directly from your wrist", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Sensors, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Live Jam Sessions", style = MaterialTheme.typography.titleSmall)
                        Text("Share track cards and jam rooms locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Owner & Contact Identity Card
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.ownerLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = AppIdentity.OWNER_NAME,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.testTag("about_owner_name")
                )
                Text(strings.contactLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable {
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${AppIdentity.OWNER_EMAIL}")
                            }
                            runCatching { context.startActivity(emailIntent) }
                        }
                        .testTag("about_owner_email")
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(AppIdentity.OWNER_EMAIL, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Interactive Action Group
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showUpdateStatus = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Check for Updates", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLicenses = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Open-Source Licenses", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${AppIdentity.OWNER_EMAIL}?subject=SMUSIC%20v${AppIdentity.VERSION_NAME}%20Feedback")
                            }
                            runCatching { context.startActivity(emailIntent) }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Feedback, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Send Feedback", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }

        Text(
            text = "${AppIdentity.APP_NAME} for Android • Material Design 3 • ${if (integrityVerified) "Verified" else "Active"}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            title = { Text("SMUSIC Open-Source Stack") },
            text = {
                Text("Powered by Jetpack Compose Material 3, AndroidX Media3 ExoPlayer & MediaSession, Room Persistence, DataStore Preferences, Palette API, and Android AudioEffect DSP.")
            },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) { Text("Close") }
            }
        )
    }

    if (showUpdateStatus) {
        AlertDialog(
            onDismissRequest = { showUpdateStatus = false },
            title = { Text("SMUSIC Updates") },
            text = {
                Text("You are running the latest stable build: ${AppIdentity.APP_NAME} Version ${AppIdentity.VERSION_NAME}.")
            },
            confirmButton = {
                TextButton(onClick = { showUpdateStatus = false }) { Text("OK") }
            }
        )
    }
}
