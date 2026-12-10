package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CatalogData
import com.example.data.TabDestination
import com.example.data.TransitionStyle
import com.example.i18n.LocalSmusicStrings
import com.example.ui.components.MiniPlayerBar
import com.example.ui.navigation.SmusicDestination
import com.example.ui.navigation.SmusicRoutes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AccessibilityHapticsScreen
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.AppPermissionsBatteryScreen
import com.example.ui.screens.AppearanceThemeStudioScreen
import com.example.ui.screens.ArtistProfileScreen
import com.example.ui.screens.AudioPlaybackScreen
import com.example.ui.screens.CastAudioDevicesScreen
import com.example.ui.screens.DrivingModeScreen
import com.example.ui.screens.EditMetadataScreen
import com.example.ui.screens.ExploreSearchScreen
import com.example.ui.screens.HomeNavigationCustomizerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguagesRegionScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveJamShareCardScreen
import com.example.ui.screens.LiveSyncedLyricsScreen
import com.example.ui.screens.LiveVisualizerScreen
import com.example.ui.screens.LyricsVisualsSettingsScreen
import com.example.ui.screens.MotionTransitionsScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.OfflineLocalScannerScreen
import com.example.ui.screens.OnboardingArtistsScreen
import com.example.ui.screens.OnboardingPermissionsScreen
import com.example.ui.screens.OnboardingThemeScreen
import com.example.ui.screens.OnboardingWelcomeScreen
import com.example.ui.screens.PlayerDesignScreen
import com.example.ui.screens.PodcastsRadioScreen
import com.example.ui.screens.PrivacyScrobblingScreen
import com.example.ui.screens.ProAudioStudioScreen
import com.example.ui.screens.ProfileStatsScreen
import com.example.ui.screens.QuickThemeAndEqSheet
import com.example.ui.screens.SensorsGesturesScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.SleepTimerScreen
import com.example.ui.screens.SmartPlaylistBuilderScreen
import com.example.ui.screens.SmartwatchWearPreviewScreen
import com.example.ui.screens.TechnicalEngineScreen
import com.example.ui.screens.TrackContextMenuSheet
import com.example.ui.screens.TrackDetailsDialog
import com.example.ui.screens.UpNextQueueScreen
import com.example.ui.screens.WidgetsNotificationsScreen
import com.example.ui.theme.SmusicTheme
import kotlin.math.roundToInt
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmusicRoot()
        }
    }
}

@Composable
fun SmusicRoot(viewModel: SmusicViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val spectrumBins by viewModel.spectrumBins.collectAsStateWithLifecycle()
    val hwVisualizerActive by viewModel.hardwareVisualizerActive.collectAsStateWithLifecycle()
    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val podcasts by viewModel.podcasts.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedTrackIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedMood by viewModel.selectedMood.collectAsStateWithLifecycle()
    val contextTrack by viewModel.contextMenuTrack.collectAsStateWithLifecycle()
    val editingMetadataTrack by viewModel.editingMetadataTrack.collectAsStateWithLifecycle()
    val detailsTrack by viewModel.detailsTrack.collectAsStateWithLifecycle()
    val followedArtists by viewModel.followedArtistIds.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val lastExportedBackup by viewModel.lastExportedBackup.collectAsStateWithLifecycle()
    var showQuickStudioSheet by remember { mutableStateOf(false) }

    // Real hardware Accelerometer listener for Shake-to-Skip & Flip-to-Pause
    val context = LocalContext.current
    DisposableEffect(settings.shakeToSkip, settings.shakeSensitivity, settings.flipToPause) {
        val sm = if (settings.shakeToSkip || settings.flipToPause) {
            context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        } else null
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || accel == null) {
            onDispose { }
        } else {
            var lastShakeMs = 0L
            var wasFaceDown = false
            val shakeThreshold = (26.0 - settings.shakeSensitivity.coerceIn(0.2f, 1f) * 10.0)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    if (settings.shakeToSkip) {
                        val mag = sqrt((x * x + y * y + z * z).toDouble())
                        val now = System.currentTimeMillis()
                        if (mag > shakeThreshold && now - lastShakeMs > 1200L) {
                            lastShakeMs = now
                            viewModel.audioManager.nextTrack()
                        }
                    }
                    if (settings.flipToPause) {
                        val faceDown = z < -8.5f
                        if (faceDown && !wasFaceDown && viewModel.playbackState.value.isPlaying) {
                            viewModel.audioManager.togglePlayPause()
                        }
                        wasFaceDown = faceDown
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_NORMAL)
            onDispose {
                sm.unregisterListener(listener)
            }
        }
    }

    // Pause automatically when wired/Bluetooth headphones disconnect
    DisposableEffect(settings.autoPauseEarbudsRemoved) {
        if (!settings.autoPauseEarbudsRemoved) {
            onDispose { }
        } else {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                        if (viewModel.playbackState.value.isPlaying) {
                            viewModel.audioManager.togglePlayPause()
                        }
                    }
                }
            }
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            onDispose {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    SmusicTheme(
        settings = settings,
        dynamicTrackColor = playbackState.dynamicTrackColor
    ) {
        val backStack = remember { mutableStateListOf<SmusicDestination>() }
        LaunchedEffect(settingsLoaded) {
            if (settingsLoaded && backStack.isEmpty()) {
                val initial = if (settings.onboardingCompleted) {
                    SmusicDestination.Simple(SmusicRoutes.HOME)
                } else {
                    SmusicDestination.Simple(SmusicRoutes.ONBOARDING_WELCOME)
                }
                backStack.add(initial)
            }
        }

        val currentDestination = backStack.lastOrNull()
        val currentRoute = currentDestination?.routeKey ?: ""
        val strings = LocalSmusicStrings.current
        val snackbarHostState = remember { SnackbarHostState() }

        val navigateTo: (SmusicDestination) -> Unit = { dest ->
            if (backStack.lastOrNull() != dest) {
                backStack.add(dest)
            }
        }
        val navigateRoute: (String) -> Unit = { route ->
            navigateTo(SmusicDestination.Simple(route))
        }
        val popBack: () -> Unit = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            } else if (currentRoute in setOf(
                    SmusicRoutes.EXPLORE,
                    SmusicRoutes.RADIO,
                    SmusicRoutes.LIBRARY,
                    SmusicRoutes.PROFILE
                )
            ) {
                backStack[0] = SmusicDestination.Simple(SmusicRoutes.HOME)
            }
        }
        val switchRootTab: (TabDestination) -> Unit = { dest ->
            backStack.clear()
            backStack.add(SmusicDestination.Simple(dest.route))
        }
        val completeOnboarding: () -> Unit = {
            viewModel.updateSettings { it.copy(onboardingCompleted = true) }
            backStack.clear()
            backStack.add(SmusicDestination.Simple(SmusicRoutes.HOME))
        }

        val canHandleBack = editingMetadataTrack != null || backStack.size > 1 || currentRoute in setOf(
            SmusicRoutes.EXPLORE,
            SmusicRoutes.RADIO,
            SmusicRoutes.LIBRARY,
            SmusicRoutes.PROFILE
        )
        BackHandler(enabled = canHandleBack) {
            if (editingMetadataTrack != null) {
                viewModel.openMetadataEditor(null)
            } else {
                popBack()
            }
        }

        LaunchedEffect(snackbarMessage) {
            val msg = snackbarMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }

        LaunchedEffect(playbackState.playbackError) {
            val err = playbackState.playbackError ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(err)
            viewModel.audioManager.clearPlaybackError()
        }

        val showBottomShell = currentRoute in setOf(
            SmusicRoutes.HOME,
            SmusicRoutes.EXPLORE,
            SmusicRoutes.RADIO,
            SmusicRoutes.LIBRARY,
            SmusicRoutes.PROFILE,
            SmusicRoutes.ALBUM_DETAIL,
            SmusicRoutes.ARTIST_PROFILE
        )

        val showMiniPlayer = showBottomShell && playbackState.currentTrack != null
        val progress = (playbackState.positionMs.toFloat() / playbackState.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

        val visibleTabs = remember(settings.visibleTabs) {
            TabDestination.entries.filter { it == TabDestination.HOME || it.name in settings.visibleTabs }
        }

        val transitionDuration = remember(settings.reducedMotion, settings.animationScale) {
            if (settings.reducedMotion) 60 else (260f / settings.animationScale.coerceIn(0.5f, 1.5f)).roundToInt()
        }
        val transitionStyle = runCatching { TransitionStyle.valueOf(settings.transitionStyle) }
            .getOrDefault(TransitionStyle.SHARED_AXIS)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomShell && !useRail) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            if (showMiniPlayer && playbackState.currentTrack != null) {
                                MiniPlayerBar(
                                    track = playbackState.currentTrack!!,
                                    isPlaying = playbackState.isPlaying,
                                    progress = progress,
                                    dynamicTrackColor = playbackState.dynamicTrackColor,
                                    onExpand = { navigateRoute(SmusicRoutes.NOW_PLAYING) },
                                    onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                    onNext = { viewModel.audioManager.nextTrack() }
                                )
                            }
                            NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                                visibleTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    val (label, activeIcon, idleIcon) = tabMeta(tab, strings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { switchRootTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) activeIcon else idleIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = if (settings.showNavLabels) {
                                            { Text(label, maxLines = 1) }
                                        } else null,
                                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (showBottomShell) Modifier.windowInsetsPadding(WindowInsets.statusBars)
                            else Modifier
                        )
                ) {
                    if (showBottomShell && useRail) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val (label, activeIcon, idleIcon) = tabMeta(tab, strings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { switchRootTab(tab) },
                                    icon = { Icon(if (selected) activeIcon else idleIcon, contentDescription = label) },
                                    label = if (settings.showNavLabels) { { Text(label) } } else null
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val contentBottomPad = if (useRail && showMiniPlayer) 96.dp else innerPadding.calculateBottomPadding() + 16.dp

                        if (currentDestination != null) {
                            AnimatedContent(
                                targetState = currentDestination,
                                transitionSpec = {
                                    when (transitionStyle) {
                                        TransitionStyle.SHARED_AXIS ->
                                            (fadeIn(tween(transitionDuration)) + slideInHorizontally(tween(transitionDuration)) { it / 12 }) togetherWith
                                                (fadeOut(tween(transitionDuration)) + slideOutHorizontally(tween(transitionDuration)) { -it / 12 })
                                        TransitionStyle.CONTAINER_MORPH ->
                                            (fadeIn(tween(transitionDuration)) + scaleIn(tween(transitionDuration), initialScale = 0.94f)) togetherWith
                                                (fadeOut(tween(transitionDuration)) + scaleOut(tween(transitionDuration), targetScale = 1.03f))
                                        TransitionStyle.FADE_THROUGH ->
                                            fadeIn(tween(transitionDuration)) togetherWith fadeOut(tween(transitionDuration))
                                    }
                                },
                                label = "smusic_nav_transition"
                            ) { dest ->
                                when (dest) {
                                    is SmusicDestination.AlbumDetail -> {
                                        val album = CatalogData.albums.firstOrNull { it.id == dest.albumId } ?: CatalogData.albums.first()
                                        val albumTracks = allTracks.filter { it.albumId == album.id }.ifEmpty { allTracks }
                                        AlbumDetailScreen(
                                            album = album,
                                            tracks = albumTracks,
                                            currentTrackId = playbackState.currentTrack?.id,
                                            likedIds = likedIds,
                                            onPlayTrack = { t, list -> viewModel.playTrack(t, list) },
                                            onPlayAll = viewModel::playAll,
                                            onToggleLike = viewModel::toggleLike,
                                            onMoreTrack = viewModel::openContextMenu,
                                            onBack = popBack,
                                            bottomInsetPadding = contentBottomPad
                                        )
                                    }
                                    is SmusicDestination.ArtistProfile -> {
                                        val artist = CatalogData.artists.firstOrNull { it.id == dest.artistId } ?: CatalogData.artists.first()
                                        val artistTracks = allTracks.filter { it.artistId == artist.id }.ifEmpty { allTracks }
                                        val artistAlbums = CatalogData.albums.filter { it.artistId == artist.id }
                                        ArtistProfileScreen(
                                            artist = artist,
                                            tracks = artistTracks,
                                            albums = artistAlbums,
                                            isFollowed = artist.id in followedArtists,
                                            onToggleFollow = { viewModel.toggleArtistFollow(artist.id) },
                                            currentTrackId = playbackState.currentTrack?.id,
                                            likedIds = likedIds,
                                            onPlayTrack = { t, list -> viewModel.playTrack(t, list) },
                                            onToggleLike = viewModel::toggleLike,
                                            onMoreTrack = viewModel::openContextMenu,
                                            onOpenAlbum = { id -> navigateTo(SmusicDestination.AlbumDetail(id)) },
                                            onBack = popBack,
                                            bottomInsetPadding = contentBottomPad
                                        )
                                    }
                                    is SmusicDestination.Simple -> when (dest.routeKey) {
                                        SmusicRoutes.ONBOARDING_WELCOME -> OnboardingWelcomeScreen(
                                            settings = settings,
                                            onSelectLanguage = { lang -> viewModel.updateSettings { it.copy(language = lang.name) } },
                                            onNext = { navigateRoute(SmusicRoutes.ONBOARDING_THEME) },
                                            onSkip = completeOnboarding
                                        )
                                        SmusicRoutes.ONBOARDING_THEME -> OnboardingThemeScreen(
                                            settings = settings,
                                            onSelectTheme = { mode -> viewModel.updateSettings { it.copy(themeMode = mode.name) } },
                                            onSelectSeed = { preset -> viewModel.updateSettings { it.copy(seedColorPreset = preset.name) } },
                                            onNext = { navigateRoute(SmusicRoutes.ONBOARDING_ARTISTS) }
                                        )
                                        SmusicRoutes.ONBOARDING_ARTISTS -> OnboardingArtistsScreen(
                                            selectedArtistIds = settings.selectedArtistIds,
                                            onToggleArtist = { id ->
                                                viewModel.updateSettings { s ->
                                                    val updated = if (id in s.selectedArtistIds) s.selectedArtistIds - id else s.selectedArtistIds + id
                                                    s.copy(selectedArtistIds = updated)
                                                }
                                            },
                                            onNext = { navigateRoute(SmusicRoutes.ONBOARDING_PERMISSIONS) }
                                        )
                                        SmusicRoutes.ONBOARDING_PERMISSIONS -> OnboardingPermissionsScreen(
                                            onScanLocalAudio = { viewModel.scanDeviceAudio() },
                                            onFinish = completeOnboarding
                                        )
                                        SmusicRoutes.HOME -> HomeScreen(
                                            settings = settings,
                                            tracks = allTracks,
                                            recentHistory = recentHistory,
                                            currentTrackId = playbackState.currentTrack?.id,
                                            likedIds = likedIds,
                                            selectedMood = selectedMood,
                                            onSelectMood = viewModel::selectMood,
                                            onPlayTrack = { t, list -> viewModel.playTrack(t, list) },
                                            onToggleLike = viewModel::toggleLike,
                                            onMoreTrack = viewModel::openContextMenu,
                                            onOpenAlbum = { id -> navigateTo(SmusicDestination.AlbumDetail(id)) },
                                            onOpenArtist = { id -> navigateTo(SmusicDestination.ArtistProfile(id)) },
                                            onOpenExplore = { switchRootTab(TabDestination.EXPLORE) },
                                            onOpenProfile = { switchRootTab(TabDestination.PROFILE) },
                                            onOpenQuickStudio = { showQuickStudioSheet = true },
                                            onOpenSettings = { navigateRoute(SmusicRoutes.SETTINGS_HUB) },
                                            onOpenEqualizer = { navigateRoute(SmusicRoutes.SETTINGS_PRO_AUDIO) },
                                            onPlayRadio = viewModel::playRadioStation,
                                            bottomInsetPadding = contentBottomPad
                                        )
                                        SmusicRoutes.EXPLORE -> ExploreSearchScreen(
                                            searchQuery = searchQuery,
                                            recentSearches = settings.recentSearches,
                                            onQueryChange = viewModel::setSearchQuery,
                                            onCommitSearch = viewModel::commitRecentSearch,
                                            onRemoveRecentSearch = viewModel::removeRecentSearch,
                                            tracks = allTracks,
                                            currentTrackId = playbackState.currentTrack?.id,
                                            likedIds = likedIds,
                                            onPlayTrack = { t, list -> viewModel.playTrack(t, list) },
                                            onToggleLike = viewModel::toggleLike,
                                            onMoreTrack = viewModel::openContextMenu,
                                            onOpenAlbum = { id -> navigateTo(SmusicDestination.AlbumDetail(id)) },
                                            onOpenArtist = { id -> navigateTo(SmusicDestination.ArtistProfile(id)) },
                                            bottomInsetPadding = contentBottomPad
                                        )
                                        SmusicRoutes.RADIO -> PodcastsRadioScreen(
                                            podcasts = podcasts,
                                            currentTrackId = playbackState.currentTrack?.id,
                                            onPlayRadio = viewModel::playRadioStation,
                                            onPlayEpisode = { ep, list -> viewModel.playTrack(ep, list) },
                                            bottomInsetPadding = contentBottomPad
                                        )
                                        SmusicRoutes.LIBRARY -> LibraryScreen(
                                            tracks = allTracks,
                                            likedIds = likedIds,
                                            playlists = playlists,
                                            currentTrackId = playbackState.currentTrack?.id,
                                            onPlayTrack = { t, list -> viewModel.playTrack(t, list) },
                                            onToggleLike = viewModel::toggleLike,
                                            onMoreTrack = viewModel::openContextMenu,
                                            onCreatePlaylist = { n, d -> viewModel.createPlaylist(n, d) },
                                            onDeletePlaylist = viewModel::deletePlaylist,
                                            onOpenAlbum = { id -> navigateTo(SmusicDestination.AlbumDetail(id)) },
                                            onOpenArtist = { id -> navigateTo(SmusicDestination.ArtistProfile(id)) },
                                            onOpenSmartBuilder = { navigateRoute(SmusicRoutes.SMART_PLAYLIST_BUILDER) },
                                            onOpenLocalScanner = { navigateRoute(SmusicRoutes.SETTINGS_LOCAL_SCANNER) },
                                            bottomInsetPadding = contentBottomPad
                                        )
                                        SmusicRoutes.PROFILE -> ProfileStatsScreen(
                                            stats = stats,
                                            playlists = playlists,
                                            settings = settings,
                                            onToggleAutoBackupSync = { enabled ->
                                                viewModel.updateSettings { it.copy(autoBackupSync = enabled) }
                                            },
                                            onOpenArtist = { id -> navigateTo(SmusicDestination.ArtistProfile(id)) },
                                            integrityVerified = viewModel.isPersistenceVerified(),
                                            lastExportedBackup = lastExportedBackup,
                                            onExportBackup = viewModel::exportBackup,
                                            onImportBackup = viewModel::importBackup,
                                            onOpenSettings = { navigateRoute(SmusicRoutes.SETTINGS_HUB) },
                                            onOpenAbout = { navigateRoute(SmusicRoutes.SETTINGS_ABOUT) },
                                            bottomInsetPadding = contentBottomPad
                                        )
                                        SmusicRoutes.SMART_PLAYLIST_BUILDER -> SmartPlaylistBuilderScreen(
                                            allTracks = allTracks,
                                            evaluateRule = viewModel::evaluateSmartRule,
                                            onSaveRule = viewModel::saveSmartPlaylist,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.NOW_PLAYING -> {
                                            val currentId = playbackState.currentTrack?.id ?: ""
                                            NowPlayingScreen(
                                                state = playbackState,
                                                settings = settings,
                                                isLiked = currentId in likedIds,
                                                onBack = popBack,
                                                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                                onNext = { viewModel.audioManager.nextTrack() },
                                                onPrev = { viewModel.audioManager.previousTrack() },
                                                onSeekFraction = { frac ->
                                                    viewModel.audioManager.seekTo((frac * playbackState.durationMs).toLong())
                                                },
                                                onToggleShuffle = { viewModel.audioManager.toggleShuffle() },
                                                onCycleRepeat = { viewModel.audioManager.cycleRepeatMode() },
                                                onToggleLike = { if (currentId.isNotEmpty()) viewModel.toggleLike(currentId) },
                                                onOpenLyrics = { navigateRoute(SmusicRoutes.LYRICS) },
                                                onOpenQueue = { navigateRoute(SmusicRoutes.QUEUE) },
                                                onOpenVisualizer = { navigateRoute(SmusicRoutes.VISUALIZER) },
                                                onOpenDrivingMode = { navigateRoute(SmusicRoutes.DRIVING_MODE) },
                                                onOpenSleepTimer = { navigateRoute(SmusicRoutes.SLEEP_TIMER) },
                                                onOpenEqualizer = { navigateRoute(SmusicRoutes.SETTINGS_PRO_AUDIO) },
                                                onOpenShareCard = { navigateRoute(SmusicRoutes.SETTINGS_SHARE_CARD) },
                                                onOpenCastDevices = { navigateRoute(SmusicRoutes.SETTINGS_CAST_DEVICES) },
                                                onOpenQuickStudio = { showQuickStudioSheet = true },
                                                onOpenContextMenu = viewModel::openContextMenu
                                            )
                                        }
                                        SmusicRoutes.LYRICS -> LiveSyncedLyricsScreen(
                                            state = playbackState,
                                            settings = settings,
                                            onSeekToMs = { ms -> viewModel.audioManager.seekTo(ms) },
                                            onSeekFraction = { frac ->
                                                viewModel.audioManager.seekTo((frac * playbackState.durationMs).toLong())
                                            },
                                            onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                            onNext = { viewModel.audioManager.nextTrack() },
                                            onPrev = { viewModel.audioManager.previousTrack() },
                                            onOpenQueue = { navigateRoute(SmusicRoutes.QUEUE) },
                                            onOpenCastDevices = { navigateRoute(SmusicRoutes.SETTINGS_CAST_DEVICES) },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.QUEUE -> UpNextQueueScreen(
                                            state = playbackState,
                                            autoplayEnabled = settings.autoplaySimilar,
                                            onToggleAutoplay = { enabled -> viewModel.updateSettings { it.copy(autoplaySimilar = enabled) } },
                                            onClearUpcoming = {
                                                viewModel.audioManager.clearUpcomingQueue()
                                                viewModel.showMessage("Cleared upcoming queue")
                                            },
                                            onMoveItem = viewModel.audioManager::moveQueueItem,
                                            onRemoveItem = viewModel.audioManager::removeQueueItem,
                                            onPlayAtIndex = { idx -> viewModel.audioManager.playQueue(playbackState.queue, idx) },
                                            onSaveQueueAsPlaylist = {
                                                viewModel.createPlaylist(
                                                    rawName = "Up Next Mix",
                                                    rawDesc = "Saved from active queue",
                                                    initialTrackIds = playbackState.queue.map { it.id }
                                                )
                                            },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.VISUALIZER -> LiveVisualizerScreen(
                                            state = playbackState,
                                            settings = settings,
                                            spectrumBins = spectrumBins,
                                            hardwareVisualizerActive = hwVisualizerActive,
                                            isLiked = playbackState.currentTrack?.id in likedIds,
                                            onSelectStyle = { st -> viewModel.updateSettings { it.copy(visualizerStyle = st.name) } },
                                            onAttachHardwareVisualizer = { viewModel.audioManager.dspController.tryAttachVisualizer() },
                                            onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                            onNext = { viewModel.audioManager.nextTrack() },
                                            onPrev = { viewModel.audioManager.previousTrack() },
                                            onSeekFraction = { frac ->
                                                viewModel.audioManager.seekTo((frac * playbackState.durationMs).toLong())
                                            },
                                            onToggleLike = {
                                                playbackState.currentTrack?.id?.let(viewModel::toggleLike)
                                            },
                                            onOpenQueue = { navigateRoute(SmusicRoutes.QUEUE) },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.DRIVING_MODE -> {
                                            val currentId = playbackState.currentTrack?.id ?: ""
                                            DrivingModeScreen(
                                                state = playbackState,
                                                isLiked = currentId in likedIds,
                                                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                                onNext = { viewModel.audioManager.nextTrack() },
                                                onPrev = { viewModel.audioManager.previousTrack() },
                                                onSeekFraction = { frac ->
                                                    viewModel.audioManager.seekTo((frac * playbackState.durationMs).toLong())
                                                },
                                                onToggleLike = { if (currentId.isNotEmpty()) viewModel.toggleLike(currentId) },
                                                onExit = popBack
                                            )
                                        }
                                        SmusicRoutes.SLEEP_TIMER -> SleepTimerScreen(
                                            remainingMs = playbackState.sleepTimerRemainingMs,
                                            fadeOutEnabled = settings.sleepTimerFadeOut,
                                            dimScreenEnabled = settings.sleepTimerDimScreen,
                                            onToggleFadeOut = { c -> viewModel.updateSettings { it.copy(sleepTimerFadeOut = c) } },
                                            onToggleDimScreen = { c -> viewModel.updateSettings { it.copy(sleepTimerDimScreen = c) } },
                                            onStartTimer = { mins -> viewModel.audioManager.startSleepTimer(mins, settings.sleepTimerFadeOut) },
                                            onStartEndOfTrack = { viewModel.audioManager.startSleepTimerEndOfTrack(settings.sleepTimerFadeOut) },
                                            onCancelTimer = { viewModel.audioManager.cancelSleepTimer() },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_HUB -> SettingsHubScreen(
                                            settings = settings,
                                            onNavigate = navigateRoute,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_APPEARANCE -> AppearanceThemeStudioScreen(settings, viewModel::updateSettings, popBack)
                                        SmusicRoutes.SETTINGS_PLAYER_DESIGN -> PlayerDesignScreen(settings, viewModel::updateSettings, popBack)
                                        SmusicRoutes.SETTINGS_HOME_NAV -> HomeNavigationCustomizerScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            onResetDefaults = viewModel::resetHomeCustomization,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_AUDIO_PLAYBACK -> AudioPlaybackScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            onClearCache = viewModel::clearAudioCache,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_PRO_AUDIO -> ProAudioStudioScreen(settings, viewModel::updateSettings, viewModel::applyEqPreset, popBack)
                                        SmusicRoutes.SETTINGS_LYRICS_VISUALS -> LyricsVisualsSettingsScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            onResetDefaults = viewModel::resetLyricsDefaults,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_LANGUAGES -> LanguagesRegionScreen(settings, viewModel::updateSettings, popBack)
                                        SmusicRoutes.SETTINGS_SENSORS -> SensorsGesturesScreen(settings, viewModel::updateSettings, popBack)
                                        SmusicRoutes.SETTINGS_MOTION -> MotionTransitionsScreen(settings, viewModel::updateSettings, popBack)
                                        SmusicRoutes.SETTINGS_TECHNICAL -> TechnicalEngineScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            onClearCache = viewModel::clearAudioCache,
                                            onExportDebugLogs = {
                                                val logText = viewModel.buildDiagnosticSummary()
                                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, logText)
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "Export SMUSIC Logs"))
                                            },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_LOCAL_SCANNER -> OfflineLocalScannerScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            localTracks = allTracks.filter { it.isLocal },
                                            onScanDeviceMediaStore = viewModel::scanDeviceAudio,
                                            onImportAudioUri = viewModel::importAudioUri,
                                            onPlayTrack = { t, list -> viewModel.playTrack(t, list) },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_WIDGETS -> WidgetsNotificationsScreen(
                                            settings = settings,
                                            currentTrack = playbackState.currentTrack,
                                            isPlaying = playbackState.isPlaying,
                                            onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                            onNext = { viewModel.audioManager.nextTrack() },
                                            onPrev = { viewModel.audioManager.previousTrack() },
                                            onUpdateSettings = viewModel::updateSettings,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_CAST_DEVICES -> CastAudioDevicesScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            initialVolumePercent = viewModel.audioManager.getDeviceVolumePercent(),
                                            onVolumeChange = viewModel.audioManager::setDeviceVolumePercent,
                                            getDevices = viewModel::getOutputDevices,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_SMARTWATCH -> SmartwatchWearPreviewScreen(
                                            settings = settings,
                                            onUpdateSettings = viewModel::updateSettings,
                                            state = playbackState,
                                            onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                            onNext = { viewModel.audioManager.nextTrack() },
                                            onPrev = { viewModel.audioManager.previousTrack() },
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_SHARE_CARD -> LiveJamShareCardScreen(
                                            state = playbackState,
                                            onShowMessage = viewModel::showMessage,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_ACCESSIBILITY -> AccessibilityHapticsScreen(settings, viewModel::updateSettings, popBack)
                                        SmusicRoutes.SETTINGS_PRIVACY -> PrivacyScrobblingScreen(
                                            settings = settings,
                                            integrityVerified = viewModel.isPersistenceVerified(),
                                            onUpdateSettings = viewModel::updateSettings,
                                            onExportData = viewModel::exportBackup,
                                            onClearHistory = viewModel::clearHistoryAndStats,
                                            onBack = popBack
                                        )
                                        SmusicRoutes.SETTINGS_PERMISSIONS -> AppPermissionsBatteryScreen(popBack)
                                        SmusicRoutes.SETTINGS_ABOUT -> AboutScreen(integrityVerified = viewModel.isPersistenceVerified(), onBack = popBack)
                                    }
                                }
                            }
                        }

                        if (useRail && showMiniPlayer && playbackState.currentTrack != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(bottom = 8.dp)
                            ) {
                                MiniPlayerBar(
                                    track = playbackState.currentTrack!!,
                                    isPlaying = playbackState.isPlaying,
                                    progress = progress,
                                    dynamicTrackColor = playbackState.dynamicTrackColor,
                                    onExpand = { navigateRoute(SmusicRoutes.NOW_PLAYING) },
                                    onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                    onNext = { viewModel.audioManager.nextTrack() }
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Timer soft screen-dimming tint (visual pass-through)
            if (settings.sleepTimerDimScreen && playbackState.sleepTimerRemainingMs > 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                )
            }

            contextTrack?.let { trk ->
                TrackContextMenuSheet(
                    track = trk,
                    isLiked = trk.id in likedIds,
                    playlists = playlists,
                    onDismiss = { viewModel.openContextMenu(null) },
                    onPlayNext = {
                        viewModel.audioManager.playNextInQueue(trk)
                        viewModel.showMessage("'${trk.title}' queued next")
                    },
                    onAddToQueue = {
                        viewModel.audioManager.addToQueue(trk)
                        viewModel.showMessage("Added '${trk.title}' to queue")
                    },
                    onToggleLike = { viewModel.toggleLike(trk.id) },
                    onAddToPlaylist = { plId -> viewModel.addTrackToPlaylist(plId, trk.id) },
                    onViewAlbum = { navigateTo(SmusicDestination.AlbumDetail(trk.albumId)) },
                    onViewArtist = { navigateTo(SmusicDestination.ArtistProfile(trk.artistId)) },
                    onOpenEqualizer = { navigateRoute(SmusicRoutes.SETTINGS_PRO_AUDIO) },
                    onOpenShareCard = { navigateRoute(SmusicRoutes.SETTINGS_SHARE_CARD) },
                    onEditMetadata = { viewModel.openMetadataEditor(trk) },
                    onSetRingtone = {
                        if (!Settings.System.canWrite(context)) {
                            val permIntent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            runCatching { context.startActivity(permIntent) }
                            viewModel.showMessage("Grant 'Modify system settings' to set device ringtone")
                        } else if (trk.uri.startsWith("content://")) {
                            val ok = runCatching {
                                RingtoneManager.setActualDefaultRingtoneUri(
                                    context,
                                    RingtoneManager.TYPE_RINGTONE,
                                    Uri.parse(trk.uri)
                                )
                            }.isSuccess
                            viewModel.showMessage(if (ok) "Set '${trk.title}' as ringtone" else "System ringtone update blocked for this URI")
                        } else {
                            viewModel.showMessage("Only imported local device tracks can be set as system ringtone")
                        }
                    },
                    onShowDetails = { viewModel.openTrackDetails(trk) }
                )
            }

            detailsTrack?.let { trk ->
                TrackDetailsDialog(
                    track = trk,
                    onDismiss = { viewModel.openTrackDetails(null) }
                )
            }

            editingMetadataTrack?.let { trk ->
                EditMetadataScreen(
                    track = trk,
                    onSave = viewModel::saveTrackMetadata,
                    onDismiss = { viewModel.openMetadataEditor(null) }
                )
            }

            if (showQuickStudioSheet) {
                QuickThemeAndEqSheet(
                    settings = settings,
                    onUpdateSettings = viewModel::updateSettings,
                    onApplyPreset = viewModel::applyEqPreset,
                    onOpenFullThemeStudio = { navigateRoute(SmusicRoutes.SETTINGS_APPEARANCE) },
                    onOpenFullEqStudio = { navigateRoute(SmusicRoutes.SETTINGS_PRO_AUDIO) },
                    onDismiss = { showQuickStudioSheet = false }
                )
            }
        }
    }
}

private fun tabMeta(
    tab: TabDestination,
    strings: com.example.i18n.SmusicStrings
): Triple<String, androidx.compose.ui.graphics.vector.ImageVector, androidx.compose.ui.graphics.vector.ImageVector> {
    return when (tab) {
        TabDestination.HOME -> Triple(strings.tabHome, Icons.Filled.Home, Icons.Outlined.Home)
        TabDestination.EXPLORE -> Triple(strings.tabExplore, Icons.Filled.Explore, Icons.Outlined.Explore)
        TabDestination.RADIO -> Triple(strings.tabRadio, Icons.Filled.Radio, Icons.Outlined.Radio)
        TabDestination.LIBRARY -> Triple(strings.tabLibrary, Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic)
        TabDestination.PROFILE -> Triple(strings.tabProfile, Icons.Filled.Person, Icons.Outlined.Person)
    }
}
