package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppIdentity
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.AudioEngineBackend
import com.example.data.AudioQuality
import com.example.data.ContrastLevel
import com.example.data.DynamicColorEngine
import com.example.data.GridDensity
import com.example.data.LyricsAlignment
import com.example.data.NowPlayingLayout
import com.example.data.SeedColorPreset
import com.example.data.SeekbarStyle
import com.example.data.TabDestination
import com.example.data.ThemeMode
import com.example.data.TransitionStyle
import com.example.data.TypographyPreset
import com.example.data.VisualizerStyle
import com.example.i18n.LocalSmusicStrings
import com.example.ui.components.SmusicSwitch
import com.example.ui.components.WavySeekbar
import com.example.ui.navigation.SmusicRoutes
import com.example.ui.theme.LocalSmusicUiConfig
import kotlin.math.roundToInt

@Composable
internal fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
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
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("settings_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(text = title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            trailingAction?.invoke()
        }
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
internal fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String = "",
    onCheckedChange: (Boolean) -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    Surface(
        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SmusicSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
internal fun SettingSliderCard(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    Surface(
        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(valueLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                steps = steps
            )
        }
    }
}

private data class SettingsHubEntry(
    val category: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun SettingsHubScreen(
    settings: AppSettings,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    var query by remember { mutableStateOf("") }

    val entries = remember(strings, settings) {
        listOf(
            SettingsHubEntry("Appearance & Interface", strings.appearanceStudio, "${settings.themeMode} • ${settings.seedColorPreset}", Icons.Filled.Palette, SmusicRoutes.SETTINGS_APPEARANCE),
            SettingsHubEntry("Appearance & Interface", strings.playerDesign, "${settings.nowPlayingLayout} • ${settings.seekbarStyle}", Icons.Filled.DesignServices, SmusicRoutes.SETTINGS_PLAYER_DESIGN),
            SettingsHubEntry("Appearance & Interface", strings.homeNavCustomizer, "Sections, order & grid density", Icons.Filled.Home, SmusicRoutes.SETTINGS_HOME_NAV),
            SettingsHubEntry("Appearance & Interface", strings.motionTransitions, "${settings.transitionStyle} • ${settings.animationScale}x", Icons.Filled.Animation, SmusicRoutes.SETTINGS_MOTION),
            SettingsHubEntry("Audio & DSP Studio", strings.audioPlayback, "${settings.streamingQuality} • Speed ${settings.playbackSpeed}x", Icons.Filled.Tune, SmusicRoutes.SETTINGS_AUDIO_PLAYBACK),
            SettingsHubEntry("Audio & DSP Studio", strings.proAudioStudio, "${settings.eqPreset} • 10-Band EQ & USB DAC", Icons.Filled.Equalizer, SmusicRoutes.SETTINGS_PRO_AUDIO),
            SettingsHubEntry("Audio & DSP Studio", strings.lyricsVisuals, "${settings.visualizerStyle} • ${settings.lyricsFontSizeSp.roundToInt()}sp", Icons.Filled.Lyrics, SmusicRoutes.SETTINGS_LYRICS_VISUALS),
            SettingsHubEntry("Audio & DSP Studio", strings.localScanner, "MediaStore, folders & offline quality", Icons.Filled.FolderOpen, SmusicRoutes.SETTINGS_LOCAL_SCANNER),
            SettingsHubEntry("Connectivity & Controls", strings.widgetsNotifications, "4×2 Widget preview & lockscreen", Icons.Filled.Notifications, SmusicRoutes.SETTINGS_WIDGETS),
            SettingsHubEntry("Connectivity & Controls", strings.castDevices, "Output hardware, volume & multi-room", Icons.Filled.Cast, SmusicRoutes.SETTINGS_CAST_DEVICES),
            SettingsHubEntry("Connectivity & Controls", strings.smartwatchPreview, "Wear OS wrist remote & sync", Icons.Filled.Watch, SmusicRoutes.SETTINGS_SMARTWATCH),
            SettingsHubEntry("Connectivity & Controls", strings.liveJamShare, "Live Jam session & QR share card", Icons.Filled.Share, SmusicRoutes.SETTINGS_SHARE_CARD),
            SettingsHubEntry("Connectivity & Controls", strings.sensorsGestures, "Shake skip, pocket & earbuds", Icons.Filled.Sensors, SmusicRoutes.SETTINGS_SENSORS),
            SettingsHubEntry("System, Privacy & About", strings.languagesRegion, "${settings.language} • RTL & translations", Icons.Filled.Language, SmusicRoutes.SETTINGS_LANGUAGES),
            SettingsHubEntry("System, Privacy & About", strings.accessibilityHaptics, "Beat haptics, mono audio & TalkBack", Icons.Filled.AccessibilityNew, SmusicRoutes.SETTINGS_ACCESSIBILITY),
            SettingsHubEntry("System, Privacy & About", strings.privacyScrobbling, "Private session, Last.fm & backup", Icons.Filled.PrivacyTip, SmusicRoutes.SETTINGS_PRIVACY),
            SettingsHubEntry("System, Privacy & About", strings.technicalEngine, "${settings.audioBackend} • ${settings.audioBufferMs}ms", Icons.Filled.Memory, SmusicRoutes.SETTINGS_TECHNICAL),
            SettingsHubEntry("System, Privacy & About", strings.permissionsBattery, "Permissions summary & battery", Icons.Filled.BatteryChargingFull, SmusicRoutes.SETTINGS_PERMISSIONS),
            SettingsHubEntry("System, Privacy & About", strings.aboutSmusic, "${AppIdentity.APP_NAME} v${AppIdentity.VERSION_NAME} • ${AppIdentity.OWNER_NAME}", Icons.Filled.Info, SmusicRoutes.SETTINGS_ABOUT)
        )
    }

    val filtered = remember(query, entries) {
        if (query.isBlank()) entries
        else entries.filter {
            it.title.contains(query, true) || it.subtitle.contains(query, true) || it.category.contains(query, true)
        }
    }

    val grouped = remember(filtered) { filtered.groupBy { it.category } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search 19 settings studios...") },
            singleLine = true,
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            grouped.forEach { (category, list) ->
                item(key = "header_$category") {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )
                }
                items(list, key = { it.route }) { item ->
                    Surface(
                        onClick = { onNavigate(item.route) },
                        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_item_${item.route}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }
            item {
                Text(
                    text = "${AppIdentity.APP_NAME} v${AppIdentity.VERSION_NAME} • ${AppIdentity.OWNER_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceThemeStudioScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    val isAmoled = settings.themeMode == ThemeMode.AMOLED.name
    val baseModes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
    val selectedBase = when (settings.themeMode) {
        ThemeMode.LIGHT.name -> ThemeMode.LIGHT
        ThemeMode.DARK.name, ThemeMode.AMOLED.name -> ThemeMode.DARK
        else -> ThemeMode.SYSTEM
    }

    SettingsScaffold(title = strings.appearanceStudio, onBack = onBack) {
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Live Material You Preview", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Theme surfaces, dynamic color engine, contrast, and typography update instantly.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        Text("Theme Surface", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            baseModes.forEachIndexed { idx, mode ->
                SegmentedButton(
                    selected = selectedBase == mode,
                    onClick = { onUpdateSettings { it.copy(themeMode = mode.name) } },
                    shape = SegmentedButtonDefaults.itemShape(idx, baseModes.size),
                    modifier = Modifier.testTag("theme_mode_${mode.name}")
                ) {
                    Text(mode.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        SettingToggleCard(
            title = "AMOLED Pure Black",
            subtitle = "Use true #000000 black surfaces in Dark theme",
            checked = isAmoled,
            testTag = "theme_mode_AMOLED"
        ) { enabled ->
            onUpdateSettings {
                it.copy(themeMode = if (enabled) ThemeMode.AMOLED.name else ThemeMode.DARK.name)
            }
        }

        Text("Dynamic Color Engine", style = MaterialTheme.typography.titleMedium)
        val engineOptions = listOf(
            Triple(DynamicColorEngine.ALBUM_ART, "Extract from Album Art", "Match player & accents to playing cover"),
            Triple(DynamicColorEngine.SYSTEM_WALLPAPER, "System Wallpaper", "Blend Material You system palette"),
            Triple(DynamicColorEngine.CUSTOM_PALETTE, "Custom Palette", "Use your chosen organic seed swatch")
        )
        engineOptions.forEach { (eng, title, desc) ->
            val selected = settings.dynamicColorEngine == eng.name
            Surface(
                onClick = {
                    onUpdateSettings {
                        it.copy(
                            dynamicColorEngine = eng.name,
                            seedColorPreset = if (eng == DynamicColorEngine.ALBUM_ART) SeedColorPreset.DYNAMIC_TRACK.name else it.seedColorPreset
                        )
                    }
                },
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text("Seed Color Palette", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SeedColorPreset.entries.forEach { preset ->
                val selected = settings.seedColorPreset == preset.name
                Surface(
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                seedColorPreset = preset.name,
                                dynamicColorEngine = if (preset == SeedColorPreset.DYNAMIC_TRACK) DynamicColorEngine.ALBUM_ART.name else DynamicColorEngine.CUSTOM_PALETTE.name
                            )
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(preset.hex)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(preset.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        val contrastIdx = ContrastLevel.entries.indexOfFirst { it.name == settings.contrastLevel }.coerceAtLeast(0)
        SettingSliderCard(
            title = "Contrast Level",
            valueLabel = ContrastLevel.entries[contrastIdx].name,
            value = contrastIdx.toFloat(),
            range = 0f..2f,
            steps = 1
        ) { v ->
            val target = ContrastLevel.entries[v.roundToInt().coerceIn(0, 2)]
            onUpdateSettings { it.copy(contrastLevel = target.name) }
        }

        Text("Typography Studio", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TypographyPreset.entries.forEach { typo ->
                FilterChip(
                    selected = settings.typographyPreset == typo.name,
                    onClick = { onUpdateSettings { it.copy(typographyPreset = typo.name) } },
                    label = { Text(typo.name.replace("_", " ")) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerDesignScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val currentStyle = runCatching { SeekbarStyle.valueOf(settings.seekbarStyle) }.getOrDefault(SeekbarStyle.WAVY)
    val currentLayout = runCatching { NowPlayingLayout.valueOf(settings.nowPlayingLayout) }.getOrDefault(NowPlayingLayout.MATERIAL_YOU)

    SettingsScaffold(title = strings.playerDesign, onBack = onBack) {
        Text("Now Playing Layout", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(NowPlayingLayout.MATERIAL_YOU, "Material You", 0.55f),
                Triple(NowPlayingLayout.FULL_BLEED, "Full-Bleed", 0.85f),
                Triple(NowPlayingLayout.COMPACT, "Compact", 0.35f)
            ).forEach { (layout, label, ratio) ->
                val selected = currentLayout == layout
                Surface(
                    onClick = { onUpdateSettings { it.copy(nowPlayingLayout = layout.name) } },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .height((ratio * 48).dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(settings.cornerRadiusDp.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Seekbar Style Preview", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                WavySeekbar(progress = 0.62f, isPlaying = true, onSeek = {}, style = currentStyle)
            }
        }

        Text("Seekbar Style", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SeekbarStyle.entries.forEach { style ->
                FilterChip(
                    selected = currentStyle == style,
                    onClick = { onUpdateSettings { it.copy(seekbarStyle = style.name) } },
                    label = { Text(style.name) },
                    modifier = Modifier.testTag("seekbar_style_${style.name}")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(settings.cornerRadiusDp.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Corner Radius (${settings.cornerRadiusDp.roundToInt()} dp)", style = MaterialTheme.typography.titleMedium)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Slider(
                    value = settings.cornerRadiusDp,
                    onValueChange = { v -> onUpdateSettings { it.copy(cornerRadiusDp = v) } },
                    valueRange = 0f..40f,
                    steps = 7
                )
            }
        }

        SettingToggleCard(
            title = "Swipe Artwork to Skip",
            subtitle = "Swipe album art left or right in Now Playing",
            checked = settings.swipeArtworkToSkip,
            onCheckedChange = { c -> onUpdateSettings { it.copy(swipeArtworkToSkip = c) } }
        )
        SettingToggleCard(
            title = "Artwork Ambient Glow",
            subtitle = "Cast subtle dynamic color elevation around album covers",
            checked = settings.artworkGlowEnabled,
            onCheckedChange = { c -> onUpdateSettings { it.copy(artworkGlowEnabled = c) } }
        )
        SettingToggleCard(
            title = "Audio Format Badges",
            subtitle = "Show FLAC, WAV, AAC, and bitrate tags in lists & player",
            checked = settings.showFormatBadges,
            onCheckedChange = { c -> onUpdateSettings { it.copy(showFormatBadges = c) } }
        )
    }
}

@Composable
fun HomeNavigationCustomizerScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onResetDefaults: () -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val order = settings.homeSectionOrder.ifEmpty { AppSettings().homeSectionOrder }

    SettingsScaffold(
        title = strings.homeNavCustomizer,
        onBack = onBack,
        trailingAction = {
            TextButton(onClick = onResetDefaults, modifier = Modifier.testTag("home_nav_reset_btn")) {
                Text("Reset")
            }
        }
    ) {
        Text("Home Feed Sections & Order", style = MaterialTheme.typography.titleMedium)
        order.forEachIndexed { idx, key ->
            val (label, checked, toggle) = when (key) {
                "MOODS" -> Triple("Mood Filter Chips", settings.showMoodChips) { c: Boolean ->
                    onUpdateSettings { it.copy(showMoodChips = c) }
                }
                "QUICK_PICKS" -> Triple("Quick Picks 2×2", settings.showQuickPicks) { c: Boolean ->
                    onUpdateSettings { it.copy(showQuickPicks = c) }
                }
                "MADE_FOR_YOU" -> Triple("Made For You", settings.showMadeForYou) { c: Boolean ->
                    onUpdateSettings { it.copy(showMadeForYou = c) }
                }
                "RECENTLY_PLAYED" -> Triple("Recently Played", settings.showRecentlyPlayed) { c: Boolean ->
                    onUpdateSettings { it.copy(showRecentlyPlayed = c) }
                }
                else -> Triple("Live Radio Spotlight", settings.showRadioSpotlight) { c: Boolean ->
                    onUpdateSettings { it.copy(showRadioSpotlight = c) }
                }
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        enabled = idx > 0,
                        onClick = {
                            onUpdateSettings { s ->
                                val list = order.toMutableList()
                                val item = list.removeAt(idx)
                                list.add(idx - 1, item)
                                s.copy(homeSectionOrder = list)
                            }
                        }
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up")
                    }
                    IconButton(
                        enabled = idx < order.lastIndex,
                        onClick = {
                            onUpdateSettings { s ->
                                val list = order.toMutableList()
                                val item = list.removeAt(idx)
                                list.add(idx + 1, item)
                                s.copy(homeSectionOrder = list)
                            }
                        }
                    ) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down")
                    }
                    Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    SmusicSwitch(checked = checked, onCheckedChange = toggle)
                }
            }
        }

        Text("Grid Density", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            GridDensity.entries.forEachIndexed { idx, density ->
                SegmentedButton(
                    selected = settings.gridDensity == density.name,
                    onClick = { onUpdateSettings { it.copy(gridDensity = density.name) } },
                    shape = SegmentedButtonDefaults.itemShape(idx, GridDensity.entries.size)
                ) {
                    Text(density.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        SettingToggleCard("Show Navigation Labels", "Display text labels under bottom nav icons", settings.showNavLabels) { c ->
            onUpdateSettings { it.copy(showNavLabels = c) }
        }
        Text("Visible Bottom Tabs", style = MaterialTheme.typography.titleMedium)
        TabDestination.entries.filter { it != TabDestination.HOME }.forEach { tab ->
            val enabled = tab.name in settings.visibleTabs
            SettingToggleCard("Tab: ${tab.name}", "Show ${tab.route} tab in navigation bar", enabled) { c ->
                onUpdateSettings { s ->
                    val updated = if (c) (s.visibleTabs + tab.name).distinct() else s.visibleTabs.filterNot { it == tab.name }
                    s.copy(visibleTabs = updated)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioPlaybackScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onClearCache: () -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current

    SettingsScaffold(title = strings.audioPlayback, onBack = onBack) {
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Audio Quality", style = MaterialTheme.typography.titleMedium)
                Text("Streaming Quality", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioQuality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.streamingQuality == q.name,
                            onClick = { onUpdateSettings { it.copy(streamingQuality = q.name) } },
                            label = {
                                Text(
                                    when (q) {
                                        AudioQuality.AUTO -> "Auto"
                                        AudioQuality.HIGH_320 -> "320 kbps"
                                        AudioQuality.LOSSLESS -> "Lossless FLAC"
                                    }
                                )
                            }
                        )
                    }
                }
                Text("Download Quality", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioQuality.entries.forEach { q ->
                        FilterChip(
                            selected = settings.downloadQuality == q.name,
                            onClick = { onUpdateSettings { it.copy(downloadQuality = q.name) } },
                            label = {
                                Text(
                                    when (q) {
                                        AudioQuality.AUTO -> "Standard"
                                        AudioQuality.HIGH_320 -> "320 kbps"
                                        AudioQuality.LOSSLESS -> "Hi-Res FLAC"
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        SettingToggleCard("Gapless Playback", "Eliminate silence between seamless album tracks", settings.gaplessPlayback) { c ->
            onUpdateSettings { it.copy(gaplessPlayback = c) }
        }
        SettingSliderCard(
            title = "Crossfade Duration",
            valueLabel = "${settings.crossfadeSeconds}s",
            value = settings.crossfadeSeconds.toFloat(),
            range = 0f..12f,
            steps = 11
        ) { v -> onUpdateSettings { it.copy(crossfadeSeconds = v.roundToInt()) } }

        SettingSliderCard(
            title = "Playback Speed",
            valueLabel = "%.2fx".format(settings.playbackSpeed),
            value = settings.playbackSpeed,
            range = 0.5f..2.0f,
            steps = 5
        ) { v -> onUpdateSettings { it.copy(playbackSpeed = (v * 20f).roundToInt() / 20f) } }

        SettingToggleCard("Normalize Volume (ReplayGain)", "Keep loudness balanced across albums and radio", settings.normalizeVolume) { c ->
            onUpdateSettings { it.copy(normalizeVolume = c) }
        }
        SettingToggleCard("Autoplay Similar Tracks", "Continue with matching mood when queue finishes", settings.autoplaySimilar) { c ->
            onUpdateSettings { it.copy(autoplaySimilar = c) }
        }

        // Storage & Cache bar
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Storage & Cache", style = MaterialTheme.typography.titleMedium)
                        Text("Cache limit ${settings.cacheLimitMb} MB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = onClearCache, shape = CircleShape) {
                        Text("Clear Cache")
                    }
                }
                LinearProgressIndicator(
                    progress = { (settings.cacheLimitMb / 2048f).coerceIn(0.1f, 0.9f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProAudioStudioScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onApplyPreset: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    val bandLabels = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz", "1kHz", "2kHz", "4kHz", "8kHz", "16kHz")
    val presets = listOf("Flat", "Warm Sage", "Bass Boost", "Studio Vocal", "Electronic", "Acoustic")
    val activeCurveColor = MaterialTheme.colorScheme.primary
    val visibleIndices = if (settings.eqQuick5BandMode) listOf(1, 3, 5, 7, 9) else bandLabels.indices.toList()

    SettingsScaffold(title = strings.proAudioStudio, onBack = onBack) {
        SettingToggleCard(
            title = "Parametric Studio Equalizer",
            subtitle = "Real-time hardware Android AudioEffect DSP",
            checked = settings.eqEnabled,
            onCheckedChange = { c -> onUpdateSettings { it.copy(eqEnabled = c) } },
            testTag = "eq_master_toggle"
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !settings.eqQuick5BandMode,
                onClick = { onUpdateSettings { it.copy(eqQuick5BandMode = false) } },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) {
                Text("10-Band Studio")
            }
            SegmentedButton(
                selected = settings.eqQuick5BandMode,
                onClick = { onUpdateSettings { it.copy(eqQuick5BandMode = true) } },
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) {
                Text("5-Band Quick")
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { p ->
                FilterChip(
                    selected = settings.eqPreset == p,
                    onClick = { onApplyPreset(p) },
                    label = { Text(p) },
                    modifier = Modifier.testTag("eq_preset_$p")
                )
            }
        }

        // Parametric EQ Spline Curve Visualization
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("EQ Response Curve (+12 / -12 dB)", style = MaterialTheme.typography.titleSmall)
                    Text(settings.eqPreset, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val midY = h / 2f
                    // Grid lines
                    listOf(0.15f, 0.5f, 0.85f).forEach { frac ->
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.25f),
                            start = Offset(0f, h * frac),
                            end = Offset(w, h * frac),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    val points = visibleIndices.mapIndexed { i, bandIdx ->
                        val db = settings.eqBandsDb.getOrElse(bandIdx) { 0f }.coerceIn(-12f, 12f)
                        val x = if (visibleIndices.size <= 1) w / 2f else (i.toFloat() / (visibleIndices.size - 1)) * w
                        val y = midY - (db / 12f) * (h * 0.42f)
                        Offset(x, y)
                    }
                    if (points.isNotEmpty()) {
                        val curve = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 0 until points.lastIndex) {
                                val p0 = points[i]
                                val p1 = points[i + 1]
                                val ctrlX = (p0.x + p1.x) / 2f
                                cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                            }
                        }
                        val fillPath = Path().apply {
                            addPath(curve)
                            lineTo(points.last().x, h)
                            lineTo(points.first().x, h)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(activeCurveColor.copy(alpha = if (settings.eqEnabled) 0.32f else 0.10f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = curve,
                            color = if (settings.eqEnabled) activeCurveColor else Color.Gray,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        points.forEach { pt ->
                            drawCircle(color = activeCurveColor, radius = 5.dp.toPx(), center = pt)
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${visibleIndices.size}-Band Frequency Controls", style = MaterialTheme.typography.titleSmall)
                visibleIndices.forEach { idx ->
                    val db = settings.eqBandsDb.getOrElse(idx) { 0f }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(bandLabels.getOrElse(idx) { "" }, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(46.dp))
                        Slider(
                            value = db,
                            onValueChange = { newVal ->
                                onUpdateSettings { s ->
                                    val mutable = s.eqBandsDb.toMutableList()
                                    if (idx in mutable.indices) mutable[idx] = newVal
                                    s.copy(eqBandsDb = mutable, eqPreset = "Custom")
                                }
                            },
                            valueRange = -12f..12f,
                            enabled = settings.eqEnabled,
                            modifier = Modifier.weight(1f)
                        )
                        Text("%+.1f".format(db), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(42.dp))
                    }
                }
            }
        }

        SettingSliderCard("Preamp Gain", "%+.1f dB".format(settings.preampDb), settings.preampDb, -12f..12f) { v ->
            onUpdateSettings { it.copy(preampDb = v) }
        }
        SettingSliderCard("Stereo Balance", if (settings.stereoBalance < -0.05f) "L %.0f%%".format(-settings.stereoBalance * 100) else if (settings.stereoBalance > 0.05f) "R %.0f%%".format(settings.stereoBalance * 100) else "Center", settings.stereoBalance, -1f..1f) { v ->
            onUpdateSettings { it.copy(stereoBalance = v) }
        }
        SettingSliderCard("Bass Boost", "${settings.bassBoostStrength / 10}%", settings.bassBoostStrength.toFloat(), 0f..1000f) { v ->
            onUpdateSettings { it.copy(bassBoostStrength = v.roundToInt()) }
        }
        SettingSliderCard("Spatial Virtualizer", "${settings.virtualizerStrength / 10}%", settings.virtualizerStrength.toFloat(), 0f..1000f) { v ->
            onUpdateSettings { it.copy(virtualizerStrength = v.roundToInt()) }
        }

        SettingToggleCard("USB DAC Bit-Perfect Mode", "Bypass OS mixer when external USB-C DAC is attached", settings.usbDacBitPerfect) { c ->
            onUpdateSettings { it.copy(usbDacBitPerfect = c) }
        }
        Text("DAC Target Sample Rate", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(44100, 48000, 96000, 192000).forEach { hz ->
                FilterChip(
                    selected = settings.dacSampleRateHz == hz,
                    onClick = { onUpdateSettings { it.copy(dacSampleRateHz = hz) } },
                    label = { Text("${hz / 1000.0} kHz") }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LyricsVisualsSettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onResetDefaults: () -> Unit = {},
    onBack: () -> Unit
) {
    val align = if (settings.lyricsAlignment == LyricsAlignment.CENTER.name) TextAlign.Center else TextAlign.Start

    SettingsScaffold(
        title = LocalSmusicStrings.current.lyricsVisuals,
        onBack = onBack,
        trailingAction = {
            TextButton(onClick = onResetDefaults) { Text("Reset") }
        }
    ) {
        // Dark LIVE PREVIEW Lyric Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF141E17),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LIVE PREVIEW", style = MaterialTheme.typography.labelSmall, color = Color(0xFF96C8A8))
                Text(
                    text = "Sunlight filters through ancient cedar leaves",
                    textAlign = align,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = settings.lyricsFontSizeSp.sp,
                        fontWeight = if (settings.lyricsBoldActive) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )
                if (settings.lyricsShowTranslations) {
                    Text(
                        text = "[${settings.lyricsTargetLanguage}] Warm acoustic tones resonate",
                        textAlign = align,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC86D51),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = "Echoes carry gently across the quiet valley",
                    textAlign = align,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.52f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text("Text Alignment", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            LyricsAlignment.entries.forEachIndexed { idx, a ->
                SegmentedButton(
                    selected = settings.lyricsAlignment == a.name,
                    onClick = { onUpdateSettings { it.copy(lyricsAlignment = a.name) } },
                    shape = SegmentedButtonDefaults.itemShape(idx, LyricsAlignment.entries.size)
                ) {
                    Text(a.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        SettingSliderCard("Lyrics Font Size", "${settings.lyricsFontSizeSp.roundToInt()} sp", settings.lyricsFontSizeSp, 16f..34f) { v ->
            onUpdateSettings { it.copy(lyricsFontSizeSp = v) }
        }
        SettingToggleCard("Bold Active Line", "Emphasize currently playing verse in lyrics view", settings.lyricsBoldActive) { c ->
            onUpdateSettings { it.copy(lyricsBoldActive = c) }
        }
        SettingToggleCard("Show Translations", "Display translated caption beneath each lyric line", settings.lyricsShowTranslations) { c ->
            onUpdateSettings { it.copy(lyricsShowTranslations = c) }
        }
        SettingToggleCard("Auto-Scroll Synced Lyrics", "Smoothly follow active verse timestamp", settings.lyricsAutoScroll) { c ->
            onUpdateSettings { it.copy(lyricsAutoScroll = c) }
        }
        SettingToggleCard("Translucent Backdrop", "Blend dynamic artwork colors behind lyrics", settings.lyricsTranslucentBackdrop) { c ->
            onUpdateSettings { it.copy(lyricsTranslucentBackdrop = c) }
        }

        Text("Default Visualizer Mode", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VisualizerStyle.entries.forEach { st ->
                FilterChip(
                    selected = settings.visualizerStyle == st.name,
                    onClick = { onUpdateSettings { it.copy(visualizerStyle = st.name) } },
                    label = { Text(st.name) }
                )
            }
        }
        SettingToggleCard("Spectrum Peak Hold", "Hold transient frequency peaks on visualizer bars", settings.visualizerPeakHold) { c ->
            onUpdateSettings { it.copy(visualizerPeakHold = c) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguagesRegionScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    val currentLang = runCatching { AppLanguage.valueOf(settings.language) }.getOrDefault(AppLanguage.EN)

    SettingsScaffold(title = LocalSmusicStrings.current.languagesRegion, onBack = onBack) {
        Text("Interface Language (Instant Live Switch & RTL)", style = MaterialTheme.typography.titleMedium)
        AppLanguage.entries.forEach { lang ->
            val selected = settings.language == lang.name
            Surface(
                onClick = { onUpdateSettings { it.copy(language = lang.name) } },
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lang_option_${lang.code}")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(lang.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                        Text(if (lang.isRtl) "Right-to-Left (RTL) Layout" else "Left-to-Right (LTR) Layout", style = MaterialTheme.typography.bodySmall)
                    }
                    if (selected) Text("Active", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        HorizontalDivider()
        Text("Lyrics & Translation", style = MaterialTheme.typography.titleMedium)
        SettingToggleCard(
            title = "Auto-Translate Lyrics",
            subtitle = "Automatically display translations in synced lyrics",
            checked = settings.autoTranslateLyrics
        ) { c ->
            onUpdateSettings { it.copy(autoTranslateLyrics = c, lyricsShowTranslations = c) }
        }
        SettingToggleCard(
            title = "Transliterate Non-Latin Scripts",
            subtitle = "Show phonetic Latin pronunciation guide when available",
            checked = settings.transliterateScripts
        ) { c ->
            onUpdateSettings { it.copy(transliterateScripts = c) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = settings.lyricsTargetLanguage == lang.name,
                    onClick = { onUpdateSettings { it.copy(lyricsTargetLanguage = lang.name) } },
                    label = { Text("Target: ${lang.code.uppercase()}") }
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (currentLang.isRtl) "RTL Layout Active (${currentLang.displayName})" else "LTR Layout Active (${currentLang.displayName})",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SensorsGesturesScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = LocalSmusicStrings.current.sensorsGestures, onBack = onBack) {
        SettingToggleCard("Shake to Skip Track", "Uses hardware accelerometer to advance to next track", settings.shakeToSkip) { c ->
            onUpdateSettings { it.copy(shakeToSkip = c) }
        }
        SettingSliderCard(
            title = "Shake Sensitivity",
            valueLabel = "${(settings.shakeSensitivity * 100).roundToInt()}%",
            value = settings.shakeSensitivity,
            range = 0.2f..1.0f
        ) { v -> onUpdateSettings { it.copy(shakeSensitivity = v) } }

        SettingToggleCard("Gyroscope 3D Cover Tilt", "Subtle parallax tilt on Now Playing artwork", settings.gyroCoverTilt) { c ->
            onUpdateSettings { it.copy(gyroCoverTilt = c) }
        }
        SettingToggleCard("Proximity Pocket Mode", "Prevent accidental artwork/seek touches in pocket", settings.proximityPocketMode) { c ->
            onUpdateSettings { it.copy(proximityPocketMode = c) }
        }
        SettingToggleCard("Flip Phone Face-Down to Pause", "Automatically pause audio when placed face down", settings.flipToPause) { c ->
            onUpdateSettings { it.copy(flipToPause = c) }
        }

        Text("Smart Playback Triggers", style = MaterialTheme.typography.titleMedium)
        SettingToggleCard("Auto-Pause on Earbuds Removed", "Pause immediately when wired/Bluetooth audio disconnects", settings.autoPauseEarbudsRemoved) { c ->
            onUpdateSettings { it.copy(autoPauseEarbudsRemoved = c) }
        }
        SettingToggleCard("Resume on Bluetooth Connect", "Continue playback when trusted audio device reconnects", settings.resumeOnBluetooth) { c ->
            onUpdateSettings { it.copy(resumeOnBluetooth = c) }
        }

        Text("Double-Tap Seek Step", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 15, 30).forEach { sec ->
                FilterChip(
                    selected = settings.doubleTapSeekSeconds == sec,
                    onClick = { onUpdateSettings { it.copy(doubleTapSeekSeconds = sec) } },
                    label = { Text("${sec}s") }
                )
            }
        }
    }
}

@Composable
fun MotionTransitionsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    SettingsScaffold(title = LocalSmusicStrings.current.motionTransitions, onBack = onBack) {
        Text("Transition Style", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                TransitionStyle.SHARED_AXIS to "Shared Axis",
                TransitionStyle.CONTAINER_MORPH to "Container Morph",
                TransitionStyle.FADE_THROUGH to "Fade Through"
            ).forEach { (style, label) ->
                val selected = settings.transitionStyle == style.name
                Surface(
                    onClick = { onUpdateSettings { it.copy(transitionStyle = style.name) } },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(if (style == TransitionStyle.CONTAINER_MORPH) 16.dp else 8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (selected) 0.9f else 0.4f))
                        )
                        Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
                    }
                }
            }
        }

        SettingToggleCard("120Hz High Refresh Rate", "Allow fluid 120fps animations on supported displays", settings.highRefresh120Hz) { c ->
            onUpdateSettings { it.copy(highRefresh120Hz = c) }
        }
        SettingToggleCard("Spring Physics Bounce", "Elastic Material You motion on player controls", settings.springPhysicsBounce) { c ->
            onUpdateSettings { it.copy(springPhysicsBounce = c) }
        }
        SettingToggleCard("Album Art Morphing", "Smoothly morph corners and artwork across transitions", settings.albumArtMorphing) { c ->
            onUpdateSettings { it.copy(albumArtMorphing = c) }
        }
        SettingToggleCard("Reduced Motion", "Minimize spring animations & waveform oscillation", settings.reducedMotion) { c ->
            onUpdateSettings { it.copy(reducedMotion = c) }
        }
        SettingSliderCard(
            title = "Transition Speed Scale",
            valueLabel = "%.2fx".format(settings.animationScale),
            value = settings.animationScale,
            range = 0.5f..1.5f
        ) { v -> onUpdateSettings { it.copy(animationScale = v) } }
    }
}

@Composable
fun TechnicalEngineScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onClearCache: () -> Unit,
    onExportDebugLogs: () -> Unit = {},
    onBack: () -> Unit
) {
    SettingsScaffold(title = LocalSmusicStrings.current.technicalEngine, onBack = onBack) {
        Text("Audio Engine Backend", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AudioEngineBackend.entries.forEachIndexed { idx, backend ->
                val label = when (backend) {
                    AudioEngineBackend.MEDIA3_EXOPLAYER -> "Media3"
                    AudioEngineBackend.AAUDIO -> "AAudio"
                    AudioEngineBackend.OPENSL_ES -> "OpenSL ES"
                }
                SegmentedButton(
                    selected = settings.audioBackend == backend.name,
                    onClick = { onUpdateSettings { it.copy(audioBackend = backend.name) } },
                    shape = SegmentedButtonDefaults.itemShape(idx, AudioEngineBackend.entries.size)
                ) {
                    Text(label)
                }
            }
        }

        SettingSliderCard("Media3 ExoPlayer Buffer", "${settings.audioBufferMs} ms", settings.audioBufferMs.toFloat(), 500f..8000f) { v ->
            onUpdateSettings { it.copy(audioBufferMs = v.roundToInt()) }
        }
        SettingToggleCard("Audio Hardware Offload", "Allow low-power DSP audio offload when supported", settings.hardwareOffload) { c ->
            onUpdateSettings { it.copy(hardwareOffload = c) }
        }
        SettingToggleCard("Preload Next Track", "Buffer upcoming track in queue ahead of transition", settings.preloadNextTrack) { c ->
            onUpdateSettings { it.copy(preloadNextTrack = c) }
        }
        SettingSliderCard("Offline Cache Cap", "${settings.cacheLimitMb} MB", settings.cacheLimitMb.toFloat(), 128f..2048f) { v ->
            onUpdateSettings { it.copy(cacheLimitMb = v.roundToInt()) }
        }

        // Dark real Audio Pipeline status card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF141E17),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("AUDIO PIPELINE STATUS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF96C8A8))
                Text("${AppIdentity.APP_NAME} v${AppIdentity.VERSION_NAME} • ${settings.audioBackend}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(
                    "Buffer ${settings.audioBufferMs}ms • Sample Rate ${settings.dacSampleRateHz}Hz • Preload ${if (settings.preloadNextTrack) "ON" else "OFF"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC2C8C0)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onClearCache, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("Clear Cache")
            }
            Button(onClick = onExportDebugLogs, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("Export Debug Logs")
            }
        }
    }
}
