package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppIdentity
import com.example.data.Album
import com.example.data.AppSettings
import com.example.data.Artist
import com.example.data.CatalogData
import com.example.data.ListeningStats
import com.example.data.Playlist
import com.example.data.PodcastShow
import com.example.data.RadioStation
import com.example.data.SmartRule
import com.example.data.Track
import com.example.i18n.LocalSmusicStrings
import com.example.ui.components.SmusicArtwork
import com.example.ui.components.SmusicSwitch
import com.example.ui.components.TrackRowCard
import com.example.ui.theme.LocalSmusicUiConfig
import java.util.Calendar
import kotlin.math.roundToInt

import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.InputChip
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.example.data.GridDensity
import com.example.data.PlayHistoryEntity
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

@Composable
fun HomeScreen(
    settings: AppSettings,
    tracks: List<Track>,
    recentHistory: List<PlayHistoryEntity> = emptyList(),
    currentTrackId: String?,
    likedIds: Set<String>,
    selectedMood: String,
    onSelectMood: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (String) -> Unit,
    onMoreTrack: (Track) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenExplore: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenQuickStudio: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onPlayRadio: (RadioStation) -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    val density = runCatching { GridDensity.valueOf(settings.gridDensity) }.getOrDefault(GridDensity.STANDARD)
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when {
        hour < 12 -> strings.greetingMorning
        hour < 18 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }

    val filteredTracks = remember(tracks, selectedMood) {
        if (selectedMood == "All") tracks
        else tracks.filter { it.mood.equals(selectedMood, ignoreCase = true) }
    }
    val recentTracks = remember(recentHistory, tracks) {
        val byId = tracks.associateBy { it.id }
        recentHistory.mapNotNull { byId[it.trackId] }.distinctBy { it.id }.take(8)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(if (density == GridDensity.COMPACT) 14.dp else 20.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${AppIdentity.APP_NAME} • Hi-Res Organic Audio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenExplore,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = strings.tabExplore)
                    }
                    IconButton(
                        onClick = onOpenQuickStudio,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_quick_studio_btn")
                    ) {
                        Icon(Icons.Filled.Palette, contentDescription = "Quick Theme & EQ")
                    }
                    IconButton(
                        onClick = onOpenEqualizer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_eq_button")
                    ) {
                        Icon(Icons.Filled.Equalizer, contentDescription = "Equalizer")
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_settings_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle)
                    }
                    Surface(
                        onClick = onOpenProfile,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("SB", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
        }

        // Mood Chips
        if (settings.showMoodChips) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CatalogData.moods) { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { onSelectMood(mood) },
                            label = { Text(mood) },
                            modifier = Modifier.testTag("mood_chip_$mood")
                        )
                    }
                }
            }
        }

        // Quick Picks 2x2 Grid
        if (settings.showQuickPicks) {
            item {
                Text(
                    text = strings.quickPicks,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                val quickFour = filteredTracks.take(if (density == GridDensity.COMPACT) 6 else 4)
                val cardThumb = when (density) {
                    GridDensity.COMPACT -> 40.dp
                    GridDensity.STANDARD -> 48.dp
                    GridDensity.LARGE -> 58.dp
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickFour.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { trk ->
                                Surface(
                                    onClick = { onPlayTrack(trk, filteredTracks) },
                                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.75f),
                                    color = if (trk.id == currentTrackId) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    tonalElevation = 2.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_pick_${trk.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            SmusicArtwork(
                                                artworkRes = trk.artworkRes,
                                                contentDescription = trk.title,
                                                cornerRadius = (uiConfig.cornerRadiusDp * 0.5f).coerceAtLeast(6.dp),
                                                showGlow = false,
                                                modifier = Modifier.size(cardThumb)
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.Black.copy(alpha = 0.48f),
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.padding(3.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = trk.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = trk.artist,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Made For You Albums & Artists
        if (settings.showMadeForYou) {
            item {
                Text(text = strings.madeForYou, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(CatalogData.albums) { album ->
                        Surface(
                            onClick = { onOpenAlbum(album.id) },
                            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .width(164.dp)
                                .testTag("album_card_${album.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                SmusicArtwork(
                                    artworkRes = album.artworkRes,
                                    contentDescription = album.title,
                                    seedColor = Color(album.seedColorHex),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(136.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = album.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${album.artist} • ${album.year}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(text = "Featured Artists", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(CatalogData.artists) { artist ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(104.dp)
                                .clickable { onOpenArtist(artist.id) }
                                .testTag("artist_chip_${artist.id}")
                        ) {
                            SmusicArtwork(
                                artworkRes = artist.artworkRes,
                                contentDescription = artist.name,
                                cornerRadius = 52.dp,
                                showGlow = false,
                                modifier = Modifier.size(88.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = artist.name,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        // Recently Played Section
        if (settings.showRecentlyPlayed && recentTracks.isNotEmpty()) {
            item {
                Text(text = "Recently Played", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recentTracks, key = { "recent_${it.id}" }) { trk ->
                        Surface(
                            onClick = { onPlayTrack(trk, recentTracks) },
                            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.width(142.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                SmusicArtwork(
                                    artworkRes = trk.artworkRes,
                                    contentDescription = trk.title,
                                    seedColor = Color(trk.seedColorHex),
                                    modifier = Modifier.fillMaxWidth().height(112.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(trk.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(trk.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Live Radio Spotlight
        if (settings.showRadioSpotlight) {
            item {
                val featured = CatalogData.radioStations.first()
                Surface(
                    onClick = { onPlayRadio(featured) },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmusicArtwork(
                            artworkRes = featured.artworkRes,
                            contentDescription = featured.name,
                            cornerRadius = 18.dp,
                            showGlow = false,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.radioSpotlight,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = featured.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = featured.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = "Play Radio",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // All Tracks Section
        item {
            Text(text = "Fresh Mixes & Tracks", style = MaterialTheme.typography.titleLarge)
        }
        items(filteredTracks, key = { it.id }) { track ->
            TrackRowCard(
                track = track,
                isPlaying = track.id == currentTrackId,
                isLiked = track.id in likedIds,
                onClick = { onPlayTrack(track, filteredTracks) },
                onToggleLike = { onToggleLike(track.id) },
                onMoreClick = { onMoreTrack(track) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreSearchScreen(
    searchQuery: String,
    recentSearches: List<String> = emptyList(),
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    tracks: List<Track>,
    currentTrackId: String?,
    likedIds: Set<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (String) -> Unit,
    onMoreTrack: (Track) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    val matchingTracks = remember(searchQuery, tracks) {
        if (searchQuery.isBlank()) tracks
        else tracks.filter {
            it.title.contains(searchQuery, true) ||
                it.artist.contains(searchQuery, true) ||
                it.genre.contains(searchQuery, true) ||
                it.mood.contains(searchQuery, true)
        }
    }
    val matchingArtists = remember(searchQuery) {
        if (searchQuery.isBlank()) CatalogData.artists
        else CatalogData.artists.filter {
            it.name.contains(searchQuery, true) || it.genre.contains(searchQuery, true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = strings.tabExplore, style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                placeholder = { Text(strings.searchHint) },
                singleLine = true,
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_input")
            )
            if (searchQuery.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(onClick = { onCommitSearch(searchQuery) }) {
                    Text("Save '${searchQuery}' to recent searches")
                }
            }
        }

        if (recentSearches.isNotEmpty()) {
            item {
                Text(text = "Recent searches", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentSearches.forEach { term ->
                        InputChip(
                            selected = searchQuery.equals(term, ignoreCase = true),
                            onClick = { onQueryChange(term) },
                            label = { Text(term) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove $term",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onRemoveRecentSearch(term) }
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            Text(text = strings.browseMoods, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            val moodColors = listOf(
                Color(0xFF3F624D),
                Color(0xFFC86D51),
                Color(0xFF2D5E73),
                Color(0xFF6B537B)
            )
            val moods = CatalogData.moods.drop(1)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                moods.chunked(2).forEachIndexed { rIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { cIdx, m ->
                            val c = moodColors[(rIdx * 2 + cIdx) % moodColors.size]
                            Surface(
                                onClick = { onQueryChange(m) },
                                shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.8f),
                                color = c,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    contentAlignment = Alignment.BottomStart
                                ) {
                                    Text(
                                        text = m,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (matchingArtists.isNotEmpty()) {
            item {
                Text(text = "Artists", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(matchingArtists) { artist ->
                        Surface(
                            onClick = { onOpenArtist(artist.id) },
                            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SmusicArtwork(
                                    artworkRes = artist.artworkRes,
                                    contentDescription = artist.name,
                                    cornerRadius = 24.dp,
                                    showGlow = false,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(artist.name, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Tracks (${matchingTracks.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }
        items(matchingTracks, key = { it.id }) { track ->
            TrackRowCard(
                track = track,
                isPlaying = track.id == currentTrackId,
                isLiked = track.id in likedIds,
                onClick = { onPlayTrack(track, matchingTracks) },
                onToggleLike = { onToggleLike(track.id) },
                onMoreClick = { onMoreTrack(track) }
            )
        }
    }
}

@Composable
fun PodcastsRadioScreen(
    podcasts: List<PodcastShow>,
    currentTrackId: String?,
    onPlayRadio: (RadioStation) -> Unit,
    onPlayEpisode: (Track, List<Track>) -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    var activeSegment by remember { mutableStateOf(0) } // 0 = All, 1 = Podcasts, 2 = Live Radio
    val segments = listOf("All", "Podcasts", "Live Radio")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(text = strings.tabRadio, style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                segments.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = activeSegment == idx,
                        onClick = { activeSegment = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = segments.size)
                    ) {
                        Text(label)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            SmusicArtwork(
                artworkRes = CatalogData.artStudioBanner,
                contentDescription = "Radio Studio",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
            )
        }

        if (activeSegment != 2 && podcasts.isNotEmpty()) {
            val continueEp = podcasts.first().episodes.firstOrNull()
            if (continueEp != null) {
                item {
                    Text(text = "Continue listening", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        onClick = { onPlayEpisode(continueEp, podcasts.first().episodes) },
                        shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SmusicArtwork(
                                    artworkRes = continueEp.artworkRes,
                                    contentDescription = continueEp.title,
                                    cornerRadius = 14.dp,
                                    showGlow = false,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(continueEp.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(continueEp.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f))
                                }
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Resume episode")
                            }
                            LinearProgressIndicator(
                                progress = { 0.35f },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                            )
                        }
                    }
                }
            }
        }

        if (activeSegment != 1) {
            item {
                Text(text = strings.liveRadio, style = MaterialTheme.typography.titleLarge)
            }
            items(CatalogData.radioStations, key = { it.id }) { station ->
                val playing = station.id == currentTrackId
                Surface(
                    onClick = { onPlayRadio(station) },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                    color = if (playing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("radio_station_${station.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmusicArtwork(
                            artworkRes = station.artworkRes,
                            contentDescription = station.name,
                            cornerRadius = 16.dp,
                            showGlow = false,
                            modifier = Modifier.size(58.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = CircleShape, color = Color(0xFFD64541)) {
                                    Text(
                                        "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Icon(Icons.Filled.Radio, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                Text(station.frequency, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                            Text(station.name, style = MaterialTheme.typography.titleMedium)
                            Text(station.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Tune In")
                    }
                }
            }
        }

        if (activeSegment != 2) {
            item {
                Text(text = strings.podcasts, style = MaterialTheme.typography.titleLarge)
            }
            items(podcasts, key = { it.id }) { show ->
                Surface(
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SmusicArtwork(
                                artworkRes = show.artworkRes,
                                contentDescription = show.title,
                                cornerRadius = 16.dp,
                                showGlow = false,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Podcasts, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(show.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(show.title, style = MaterialTheme.typography.titleMedium)
                                Text(show.host, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(show.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        show.episodes.forEach { ep ->
                            Surface(
                                onClick = { onPlayEpisode(ep, show.episodes) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (ep.id == currentTrackId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ep.title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play episode")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(
    tracks: List<Track>,
    likedIds: Set<String>,
    playlists: List<Playlist>,
    currentTrackId: String?,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (String) -> Unit,
    onMoreTrack: (Track) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onOpenAlbum: (String) -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    onOpenSmartBuilder: () -> Unit,
    onOpenLocalScanner: () -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    var filter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Default") } // Default, A-Z, Duration
    var compactGrid by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }

    val likedTracks = remember(tracks, likedIds) { tracks.filter { it.id in likedIds } }
    val localTracks = remember(tracks) { tracks.filter { it.isLocal } }
    val displayedTracks = remember(tracks, likedTracks, localTracks, filter, sortBy) {
        val base = when (filter) {
            "Liked" -> likedTracks
            "Local" -> localTracks
            else -> tracks
        }
        when (sortBy) {
            "A-Z" -> base.sortedBy { it.title.lowercase() }
            "Duration" -> base.sortedByDescending { it.durationMs }
            else -> base
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = strings.tabLibrary, style = MaterialTheme.typography.headlineLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        sortBy = when (sortBy) {
                            "Default" -> "A-Z"
                            "A-Z" -> "Duration"
                            else -> "Default"
                        }
                    }) {
                        Icon(Icons.Filled.Sort, contentDescription = "Sort: $sortBy")
                    }
                    IconButton(onClick = { compactGrid = !compactGrid }) {
                        Icon(if (compactGrid) Icons.Filled.ViewList else Icons.Filled.GridView, contentDescription = "Toggle layout")
                    }
                    FilledTonalButton(
                        onClick = onOpenSmartBuilder,
                        modifier = Modifier.testTag("open_smart_builder_btn")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Smart")
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("create_playlist_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                }
            }
        }

        item {
            val filters = listOf("All", "Playlists", "Albums", "Artists", "Liked", "Local")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f) },
                        modifier = Modifier.testTag("lib_filter_$f")
                    )
                }
            }
        }

        // Liked & Local Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { filter = "Liked" },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(strings.likedSongs, style = MaterialTheme.typography.titleSmall)
                            Text("${likedTracks.size} tracks", style = MaterialTheme.typography.bodySmall)
                        }
                        if (likedTracks.isNotEmpty()) {
                            IconButton(onClick = { onPlayTrack(likedTracks.first(), likedTracks) }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Play liked")
                            }
                        }
                    }
                }
                Surface(
                    onClick = onOpenLocalScanner,
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_local_scanner_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.localFiles, style = MaterialTheme.typography.titleSmall)
                        Text("${localTracks.size} scanned", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (filter == "Albums") {
            item { Text("Albums (${CatalogData.albums.size})", style = MaterialTheme.typography.titleLarge) }
            items(CatalogData.albums, key = { it.id }) { alb ->
                Surface(
                    onClick = { onOpenAlbum(alb.id) },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmusicArtwork(
                            artworkRes = alb.artworkRes,
                            contentDescription = alb.title,
                            cornerRadius = 14.dp,
                            showGlow = false,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(alb.title, style = MaterialTheme.typography.titleMedium)
                            Text("${alb.artist} • ${alb.year}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Open Album")
                    }
                }
            }
        } else if (filter == "Artists") {
            item { Text("Artists (${CatalogData.artists.size})", style = MaterialTheme.typography.titleLarge) }
            items(CatalogData.artists, key = { it.id }) { artist ->
                Surface(
                    onClick = { onOpenArtist(artist.id) },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmusicArtwork(
                            artworkRes = artist.artworkRes,
                            contentDescription = artist.name,
                            cornerRadius = 30.dp,
                            showGlow = false,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(artist.name, style = MaterialTheme.typography.titleMedium)
                            Text("${artist.genre} • ${artist.monthlyListeners}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (playlists.isNotEmpty() && (filter == "All" || filter == "Playlists")) {
            item {
                Text(text = strings.playlists, style = MaterialTheme.typography.titleLarge)
            }
            items(playlists, key = { it.id }) { pl ->
                val plTracks = tracks.filter { it.id in pl.trackIds }
                val collageArts = plTracks.take(4).map { it.artworkRes }.ifEmpty { listOf(CatalogData.artForest) }
                Surface(
                    onClick = { if (plTracks.isNotEmpty()) onPlayTrack(plTracks.first(), plTracks) },
                    shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 2x2 Mini Collage Thumbnail
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (collageArts.size >= 4) {
                                Column {
                                    Row {
                                        SmusicArtwork(collageArts[0], "", cornerRadius = 0.dp, showGlow = false, modifier = Modifier.size(26.dp))
                                        SmusicArtwork(collageArts[1], "", cornerRadius = 0.dp, showGlow = false, modifier = Modifier.size(26.dp))
                                    }
                                    Row {
                                        SmusicArtwork(collageArts[2], "", cornerRadius = 0.dp, showGlow = false, modifier = Modifier.size(26.dp))
                                        SmusicArtwork(collageArts[3], "", cornerRadius = 0.dp, showGlow = false, modifier = Modifier.size(26.dp))
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = if (pl.isSmart) Icons.Filled.AutoAwesome else Icons.Filled.LibraryMusic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.name, style = MaterialTheme.typography.titleMedium)
                            Text("${plTracks.size} tracks • ${pl.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete playlist")
                        }
                    }
                }
            }
        }

        if (filter !in setOf("Playlists", "Albums", "Artists")) {
            item {
                Text(text = "$filter Tracks (${displayedTracks.size}) • Sort: $sortBy", style = MaterialTheme.typography.titleLarge)
            }
            if (compactGrid) {
                items(displayedTracks.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { trk ->
                            Surface(
                                onClick = { onPlayTrack(trk, displayedTracks) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (trk.id == currentTrackId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    SmusicArtwork(trk.artworkRes, trk.title, modifier = Modifier.fillMaxWidth().height(110.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(trk.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(trk.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                items(displayedTracks, key = { it.id }) { track ->
                    TrackRowCard(
                        track = track,
                        isPlaying = track.id == currentTrackId,
                        isLiked = track.id in likedIds,
                        onClick = { onPlayTrack(track, displayedTracks) },
                        onToggleLike = { onToggleLike(track.id) },
                        onMoreClick = { onMoreTrack(track) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(strings.createPlaylist) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Playlist Name") },
                        singleLine = true,
                        modifier = Modifier.testTag("new_playlist_name_input")
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Description") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        onCreatePlaylist(newName, newDesc)
                        newName = ""
                        newDesc = ""
                        showCreateDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartPlaylistBuilderScreen(
    allTracks: List<Track>,
    evaluateRule: (SmartRule) -> List<Track>,
    onSaveRule: (SmartRule) -> Unit,
    onBack: () -> Unit
) {
    val uiConfig = LocalSmusicUiConfig.current
    var name by remember { mutableStateOf("Morning Focus Flow") }
    var mood by remember { mutableStateOf("Focus") }
    var genre by remember { mutableStateOf("All") }
    var bpmRange by remember { mutableStateOf(70f..120f) }
    var localOnly by remember { mutableStateOf(false) }
    var autoUpdate by remember { mutableStateOf(true) }
    var maxTracks by remember { mutableFloatStateOf(25f) }

    val currentRule = SmartRule(
        name = name,
        moodFilter = mood,
        genreFilter = genre,
        minBpm = bpmRange.start.roundToInt(),
        maxBpm = bpmRange.endInclusive.roundToInt(),
        localOnly = localOnly,
        autoUpdate = autoUpdate,
        maxTracks = maxTracks.roundToInt()
    )
    val previewTracks = remember(currentRule, allTracks) { evaluateRule(currentRule) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                Text("New Smart Playlist", style = MaterialTheme.typography.headlineSmall)
            }
            Button(
                onClick = {
                    onSaveRule(currentRule)
                    onBack()
                },
                modifier = Modifier.testTag("save_smart_playlist_btn")
            ) {
                Text("Create")
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Playlist Name") },
            singleLine = true,
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.7f),
            modifier = Modifier.fillMaxWidth()
        )

        // Active Rules Chips Card
        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Active Rules", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (mood != "All") {
                        InputChip(
                            selected = true,
                            onClick = { mood = "All" },
                            label = { Text("Mood: $mood") },
                            trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    if (genre != "All") {
                        InputChip(
                            selected = true,
                            onClick = { genre = "All" },
                            label = { Text("Genre: $genre") },
                            trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    FilterChip(
                        selected = true,
                        onClick = {},
                        label = { Text("BPM: ${bpmRange.start.roundToInt()}–${bpmRange.endInclusive.roundToInt()}") }
                    )
                }
            }
        }

        Text("Mood Filter", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CatalogData.moods.forEach { m ->
                FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
            }
        }

        Text("Genre Filter", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Ambient", "Acoustic", "Lo-Fi", "Synth", "Local").forEach { g ->
                FilterChip(selected = genre == g, onClick = { genre = g }, label = { Text(g) })
            }
        }

        Text("Tempo Range: ${bpmRange.start.roundToInt()} – ${bpmRange.endInclusive.roundToInt()} BPM", style = MaterialTheme.typography.titleMedium)
        RangeSlider(
            value = bpmRange,
            onValueChange = { bpmRange = it },
            valueRange = 60f..160f,
            steps = 9
        )

        Text("Max Tracks: ${maxTracks.roundToInt()}", style = MaterialTheme.typography.titleMedium)
        Slider(value = maxTracks, onValueChange = { maxTracks = it }, valueRange = 5f..50f, steps = 8)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Auto-Update When Library Changes", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            SmusicSwitch(checked = autoUpdate, onCheckedChange = { autoUpdate = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Local Device Files Only", style = MaterialTheme.typography.titleMedium)
            SmusicSwitch(checked = localOnly, onCheckedChange = { localOnly = it })
        }

        Surface(
            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("${previewTracks.size} matching tracks found", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                previewTracks.take(4).forEach {
                    Text("• ${it.title} (${it.bpm} BPM • ${it.genre})", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    album: Album,
    tracks: List<Track>,
    currentTrackId: String?,
    likedIds: Set<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onToggleLike: (String) -> Unit,
    onMoreTrack: (Track) -> Unit,
    onBack: () -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val strings = LocalSmusicStrings.current
    var savedOffline by remember(album.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SmusicArtwork(
                    artworkRes = album.artworkRes,
                    contentDescription = album.title,
                    seedColor = Color(album.seedColorHex),
                    modifier = Modifier.size(210.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(album.title, style = MaterialTheme.typography.headlineMedium)
                Text("${album.artist} • ${album.year} • ${album.genre}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { onPlayAll(tracks, false) }) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.playAll)
                    }
                    OutlinedButton(onClick = { onPlayAll(tracks, true) }) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.shuffle)
                    }
                    FilledTonalButton(onClick = { savedOffline = !savedOffline }) {
                        Icon(Icons.Filled.Download, contentDescription = "Save Offline")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (savedOffline) "Saved" else "Save")
                    }
                }
            }
        }
        items(tracks, key = { it.id }) { trk ->
            val indexNum = tracks.indexOf(trk) + 1
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "%02d".format(indexNum),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(22.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    TrackRowCard(
                        track = trk,
                        isPlaying = trk.id == currentTrackId,
                        isLiked = trk.id in likedIds,
                        onClick = { onPlayTrack(trk, tracks) },
                        onToggleLike = { onToggleLike(trk.id) },
                        onMoreClick = { onMoreTrack(trk) }
                    )
                }
            }
        }
    }
}

@Composable
fun ArtistProfileScreen(
    artist: Artist,
    tracks: List<Track>,
    albums: List<Album>,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    currentTrackId: String?,
    likedIds: Set<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (String) -> Unit,
    onMoreTrack: (Track) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onBack: () -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val uiConfig = LocalSmusicUiConfig.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmusicArtwork(
                            artworkRes = artist.artworkRes,
                            contentDescription = artist.name,
                            cornerRadius = 40.dp,
                            showGlow = false,
                            modifier = Modifier.size(76.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(artist.name, style = MaterialTheme.typography.headlineSmall)
                            Text("${artist.genre} • ${artist.monthlyListeners}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Text(artist.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { if (tracks.isNotEmpty()) onPlayTrack(tracks.first(), tracks) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play Top")
                        }
                        FilledTonalButton(onClick = onToggleFollow) {
                            Text(if (isFollowed) "Following" else "Follow")
                        }
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Listen to ${artist.name} on ${AppIdentity.APP_NAME}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Artist"))
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Share Artist")
                        }
                    }
                }
            }
        }
        item { Text("Popular Tracks", style = MaterialTheme.typography.titleLarge) }
        items(tracks, key = { it.id }) { trk ->
            val rank = tracks.indexOf(trk) + 1
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("$rank", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(20.dp))
                Box(modifier = Modifier.weight(1f)) {
                    TrackRowCard(
                        track = trk,
                        isPlaying = trk.id == currentTrackId,
                        isLiked = trk.id in likedIds,
                        onClick = { onPlayTrack(trk, tracks) },
                        onToggleLike = { onToggleLike(trk.id) },
                        onMoreClick = { onMoreTrack(trk) }
                    )
                }
            }
        }
        if (albums.isNotEmpty()) {
            item {
                Text("Albums", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(albums) { alb ->
                        Surface(
                            onClick = { onOpenAlbum(alb.id) },
                            shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.width(150.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                SmusicArtwork(
                                    artworkRes = alb.artworkRes,
                                    contentDescription = alb.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(alb.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileStatsScreen(
    stats: ListeningStats,
    playlists: List<Playlist> = emptyList(),
    settings: AppSettings = AppSettings(),
    onToggleAutoBackupSync: (Boolean) -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    integrityVerified: Boolean,
    lastExportedBackup: String?,
    onExportBackup: () -> Unit,
    onImportBackup: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    bottomInsetPadding: androidx.compose.ui.unit.Dp
) {
    val strings = LocalSmusicStrings.current
    val uiConfig = LocalSmusicUiConfig.current
    var showImportDialog by remember { mutableStateOf(false) }
    var pasteBackup by remember { mutableStateOf("") }
    val hrsListened = "%.1f".format(stats.totalMinutes / 60f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = strings.tabProfile, style = MaterialTheme.typography.headlineLarge)
                FilledTonalButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_settings_btn")
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.settingsTitle)
                }
            }
        }

        // Identity Card
        item {
            Surface(
                onClick = onOpenAbout,
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("SB", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppIdentity.OWNER_NAME, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(AppIdentity.OWNER_EMAIL, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                        Text("${AppIdentity.APP_NAME} v${AppIdentity.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Icon(Icons.Filled.VerifiedUser, contentDescription = "Verified", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 2x2 Colored Listening Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${hrsListened} hrs", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Time Listened (${stats.totalMinutes}m)", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stats.topGenre, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Top Genre", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${stats.tracksPlayed}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("Tracks Played", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(uiConfig.cornerRadiusDp * 0.85f),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${CatalogData.artists.size}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Studio Artists", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Milestones & Top Artists This Month
        item {
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Milestones", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Lossless Listener", "Focus Streak", "${playlists.size} Playlists", "Hi-Res DSP Ready").forEach { badge ->
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(badge, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Top Artists This Month", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(CatalogData.artists) { artist ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(88.dp).clickable { onOpenArtist(artist.id) }
                    ) {
                        SmusicArtwork(artist.artworkRes, artist.name, cornerRadius = 44.dp, showGlow = false, modifier = Modifier.size(72.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(artist.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Genre Breakdown Chart
        item {
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Listening Taste • Top Mood: ${stats.topMood}", style = MaterialTheme.typography.titleMedium)
                    val total = stats.genreBreakdown.values.sum().coerceAtLeast(1)
                    stats.genreBreakdown.forEach { (genre, count) ->
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(genre, style = MaterialTheme.typography.bodyMedium)
                                Text("${(count * 100 / total)}%", style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { count.toFloat() / total },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Signed Backup & Restore
        item {
            Surface(
                shape = RoundedCornerShape(uiConfig.cornerRadiusDp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Signed Local Backup", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (integrityVerified) "Auto-sign & verify (HMAC-SHA256)" else "Integrity warning",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        SmusicSwitch(checked = settings.autoBackupSync, onCheckedChange = onToggleAutoBackupSync)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onExportBackup,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_btn")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_backup_btn")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                    if (!lastExportedBackup.isNullOrBlank()) {
                        OutlinedTextField(
                            value = lastExportedBackup.take(180) + "...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Signed Backup Token") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(strings.importBackup) },
            text = {
                OutlinedTextField(
                    value = pasteBackup,
                    onValueChange = { pasteBackup = it },
                    label = { Text("Paste signed backup JSON") },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onImportBackup(pasteBackup)
                    pasteBackup = ""
                    showImportDialog = false
                }) { Text("Verify & Restore") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }
}
