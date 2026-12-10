package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.core.AppIdentity
import com.example.data.AppSettings
import com.example.data.DynamicColorEngine
import com.example.data.SeedColorPreset
import com.example.data.Track
import com.example.data.TrackMetadataOverride
import com.example.ui.components.SmusicArtwork
import com.example.ui.components.SmusicSwitch
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalSmusicUiConfig
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditMetadataScreen(
    track: Track,
    onSave: (TrackMetadataOverride) -> Unit,
    onDismiss: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    var title by remember(track.id) { mutableStateOf(track.title) }
    var artist by remember(track.id) { mutableStateOf(track.artist) }
    var album by remember(track.id) { mutableStateOf(track.album) }
    var genre by remember(track.id) { mutableStateOf(track.genre) }
    var yearText by remember(track.id) { mutableStateOf(track.year.toString()) }
    var trackNumText by remember(track.id) { mutableStateOf(track.trackNumber.toString()) }
    var composer by remember(track.id) { mutableStateOf(track.composer) }
    var lyricsText by remember(track.id) {
        mutableStateOf(track.lyrics.joinToString("\n") { it.text })
    }
    var showLyricsField by remember(track.id) { mutableStateOf(track.lyrics.isNotEmpty() || track.composer.isNotBlank()) }

    val genres = listOf("Ambient", "Acoustic", "Lo-Fi", "Synth", "Jazz", "Electronic", "Local", "Podcast")

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .testTag("edit_metadata_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_metadata_close_btn")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Metadata", style = MaterialTheme.typography.headlineSmall)
                }
                Button(
                    onClick = {
                        onSave(
                            TrackMetadataOverride(
                                trackId = track.id,
                                title = title,
                                artist = artist,
                                album = album,
                                genre = genre,
                                year = yearText.toIntOrNull() ?: track.year,
                                trackNumber = trackNumText.toIntOrNull() ?: track.trackNumber,
                                composer = composer,
                                lyricsText = lyricsText
                            )
                        )
                    },
                    modifier = Modifier.testTag("edit_metadata_save_btn")
                ) {
                    Text("Save")
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    SmusicArtwork(
                        artworkRes = track.artworkRes,
                        contentDescription = title,
                        seedColor = Color(track.seedColorHex),
                        cornerRadius = 24.dp,
                        modifier = Modifier.size(132.dp)
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(track.format, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Track Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("meta_title_input")
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artist") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Album") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Genre", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        genres.forEach { g ->
                            FilterChip(
                                selected = genre.equals(g, ignoreCase = true),
                                onClick = { genre = g },
                                label = { Text(g) }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { if (it.length <= 4) yearText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Year") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = trackNumText,
                        onValueChange = { if (it.length <= 3) trackNumText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Track #") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!showLyricsField) {
                    OutlinedButton(
                        onClick = { showLyricsField = true },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("+ Add Lyrics / Composer")
                    }
                } else {
                    OutlinedTextField(
                        value = composer,
                        onValueChange = { composer = it },
                        label = { Text("Composer") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lyricsText,
                        onValueChange = { lyricsText = it },
                        label = { Text("Synced Lyrics (one line per verse)") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FilledTonalButton(
                    onClick = {
                        title = title.trim().ifEmpty { track.title }
                        artist = artist.trim().ifEmpty { track.artist }
                        album = album.trim().ifEmpty { track.album }
                        if (composer.isBlank()) composer = artist
                    },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clean & Format Tags")
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun AudioPermissionModal(
    onAllow: () -> Unit,
    onSelectFolders: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("audio_permission_modal")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = "Allow ${AppIdentity.APP_NAME} to access music and audio on this device?",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Required to scan and play your local FLAC, WAV, AAC, and MP3 files.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAllow,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("audio_perm_allow_btn")
                ) {
                    Text("Allow")
                }
                FilledTonalButton(
                    onClick = onSelectFolders,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("audio_perm_folders_btn")
                ) {
                    Text("Select folders")
                }
                TextButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("audio_perm_deny_btn")
                ) {
                    Text("Don't allow")
                }
            }
        }
    }
}

@Composable
fun TrackDetailsDialog(
    track: Track,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Info, contentDescription = null) },
        title = { Text("Track Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailLine("Title", track.title)
                DetailLine("Artist", track.artist)
                DetailLine("Album", track.album)
                DetailLine("Genre / Mood", "${track.genre} • ${track.mood}")
                DetailLine("Year / Track #", "${track.year} • #${track.trackNumber}")
                DetailLine("Format / Bitrate", "${track.format} • ${track.bitrateKbps} kbps")
                DetailLine("Tempo / Duration", "${track.bpm} BPM • ${formatDuration(track.durationMs)}")
                DetailLine("Source", if (track.isLocal) "Local Device Storage" else if (track.isRadio) "Live Radio Stream" else "SMUSIC Studio Library")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickThemeAndEqSheet(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onApplyPreset: (String) -> Unit,
    onOpenFullThemeStudio: () -> Unit,
    onOpenFullEqStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    val presets = listOf("Flat", "Bass Boost", "Studio Vocal", "Acoustic")
    val quickIndices = listOf(1, 3, 5, 7, 9)
    val quickLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("quick_theme_eq_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dynamic Theme Quick Card
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dynamic Theme", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { onDismiss(); onOpenFullThemeStudio() }) {
                            Text("Full Studio")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Wallpaper Dynamic Color", style = MaterialTheme.typography.bodyLarge)
                            Text("Extract ambient palette automatically", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SmusicSwitch(
                            checked = settings.dynamicColorEngine != DynamicColorEngine.CUSTOM_PALETTE.name,
                            onCheckedChange = { enabled ->
                                onUpdateSettings {
                                    it.copy(
                                        dynamicColorEngine = if (enabled) DynamicColorEngine.SYSTEM_WALLPAPER.name else DynamicColorEngine.CUSTOM_PALETTE.name,
                                        seedColorPreset = if (enabled) SeedColorPreset.DYNAMIC_TRACK.name else it.seedColorPreset
                                    )
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(
                            SeedColorPreset.SAGE_ORGANIC to "Sage",
                            SeedColorPreset.TERRACOTTA_CLAY to "Terracotta",
                            SeedColorPreset.LAVENDER_MIST to "Lavender",
                            SeedColorPreset.OCEAN_SLATE to "Ocean"
                        ).forEach { (preset, shortName) ->
                            val selected = settings.seedColorPreset == preset.name
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onUpdateSettings {
                                            it.copy(
                                                seedColorPreset = preset.name,
                                                dynamicColorEngine = DynamicColorEngine.CUSTOM_PALETTE.name
                                            )
                                        }
                                    }
                                    .padding(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.hex))
                                        .then(
                                            if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            else Modifier
                                        )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(shortName, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // 5-Band Quick Equalizer Card
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("5-Band Quick Equalizer", style = MaterialTheme.typography.titleMedium)
                            Text("Preset: ${settings.eqPreset}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onDismiss(); onOpenFullEqStudio() }) {
                                Text("10-Band")
                            }
                            SmusicSwitch(
                                checked = settings.eqEnabled,
                                onCheckedChange = { c -> onUpdateSettings { it.copy(eqEnabled = c) } }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        presets.forEach { p ->
                            FilterChip(
                                selected = settings.eqPreset == p,
                                onClick = { onApplyPreset(p) },
                                label = { Text(p) }
                            )
                        }
                    }
                    quickIndices.forEachIndexed { idx, bandIdx ->
                        val db = settings.eqBandsDb.getOrElse(bandIdx) { 0f }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(quickLabels[idx], style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(46.dp))
                            Slider(
                                value = db,
                                onValueChange = { v ->
                                    onUpdateSettings { s ->
                                        val mutable = s.eqBandsDb.toMutableList()
                                        if (bandIdx in mutable.indices) mutable[bandIdx] = v
                                        if (bandIdx - 1 in mutable.indices) mutable[bandIdx - 1] = v * 0.85f
                                        s.copy(eqBandsDb = mutable, eqPreset = "Custom")
                                    }
                                },
                                valueRange = -12f..12f,
                                enabled = settings.eqEnabled,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${db.roundToInt()} dB", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(42.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
