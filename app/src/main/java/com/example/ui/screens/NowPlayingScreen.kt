package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import com.example.data.SleepTimerOption
import androidx.compose.material3.Icon
import com.example.ui.components.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.TrackItem
import com.example.data.formatMs
import kotlin.math.roundToInt
import com.example.isTelevision
import com.example.ui.SoundWaveUiState
import com.example.ui.components.AnimatedEqualizerBars
import com.example.ui.components.NetImage
import com.example.ui.components.TvFullscreenVisualizerOverlay
import com.example.ui.components.TvNowPlayingVisualizerStage
import com.example.ui.components.TvVisualizerMode
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SecondaryFixedDim
import com.example.ui.theme.Surface
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest

@Composable
fun NowPlayingScreen(
    uiState: SoundWaveUiState,
    onTogglePlayPause: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onScrubProgress: (Float) -> Unit,
    onTabSelected: (String) -> Unit,
    onLyricLineClick: (Int) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenArtistDetail: () -> Unit,
    onOpenAlbumDetail: () -> Unit = {},
    onOpenTrackArtist: (TrackItem) -> Unit = {},
    onOpenStreamingSettings: () -> Unit,
    onQueueItemClick: (Int) -> Unit,
    onRelatedClick: (TrackItem) -> Unit,
    onOpenSleepTimer: () -> Unit = {},
    onDownloadCurrentTrack: () -> Unit = {},
    onShareTrack: (TrackItem) -> Unit = {},
    onOpenTrackMenu: (TrackItem) -> Unit = {},
    onRemoveFromQueue: (Int) -> Unit = {},
    onClearUpcomingQueue: () -> Unit = {},
    onSelectTvVisualizerMode: (String) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val isTv = remember(context) { isTelevision(context) }
    val visualizerMode = remember(uiState.tvVisualizerModeId) {
        TvVisualizerMode.fromId(uiState.tvVisualizerModeId)
    }
    var showFullscreenVisualizer by rememberSaveable { mutableStateOf(false) }

    val isLiked = uiState.currentTrack.id in uiState.likedTrackIds
    val isDownloaded = uiState.currentTrack.id in uiState.downloadedTrackIds
    val isDownloading = uiState.currentTrack.id in uiState.downloadingTrackIds
    val isTimerActive = uiState.sleepTimerOption != SleepTimerOption.OFF
    val waveformHeights = remember {
        listOf(
            0.25f, 0.45f, 0.62f, 0.50f, 0.80f, 1.0f, 0.62f, 0.88f, 0.75f, 0.55f,
            0.88f, 1.0f, 0.68f, 0.75f, 0.92f, 0.75f, 0.50f, 0.75f, 0.92f, 0.62f,
            0.80f, 0.50f, 0.88f, 1.0f, 0.75f, 0.62f, 0.45f, 0.68f, 0.88f, 0.80f,
            0.55f, 0.38f, 0.62f, 0.75f, 0.50f, 0.32f
        )
    }

    // Dynamic atmospheric gradient extracted smoothly from track metadata & album art
    val dynamicTopColor by animateColorAsState(
        targetValue = remember(uiState.currentTrack.id, uiState.currentTrack.artist, uiState.currentTrack.album) {
            val track = uiState.currentTrack
            if (track.id.isBlank()) {
                Color(0xFF281113)
            } else {
                val seed = (track.artist + track.title + track.album).hashCode()
                val hue = kotlin.math.abs(seed) % 360
                hslToComposeColor(hue.toFloat(), 0.55f, 0.16f)
            }
        },
        animationSpec = tween(durationMillis = 800),
        label = "dynamicBackground"
    )

    val surfaceColor = Surface
    val backgroundBrush = remember(dynamicTopColor, uiState.themeMode, surfaceColor) {
        val bottomSurface = if (uiState.themeMode == "AMOLED") Color.Black else surfaceColor
        Brush.verticalGradient(
            colors = listOf(
                dynamicTopColor,
                dynamicTopColor.copy(alpha = 0.55f),
                bottomSurface,
                bottomSurface
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .testTag("now_playing_screen"),
            contentPadding = PaddingValues(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sub-Header Context Pill & Lossless Badge
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceContainer.copy(alpha = 0.75f))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = SecondaryFixed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = OnSurfaceVariant)) {
                                    append(s.playingFrom)
                                }
                                withStyle(SpanStyle(color = OnSurface, fontWeight = FontWeight.SemiBold)) {
                                    append(uiState.playingFrom.ifBlank { "Navidrome" })
                                }
                            },
                            fontSize = 12.sp
                        )
                    }

                    if (uiState.currentTrack.techLine.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(SurfaceContainerHigh.copy(alpha = 0.85f))
                                .clickable { onOpenStreamingSettings() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryFixedDim)
                            )
                            Text(
                                text = uiState.currentTrack.techLine.uppercase(),
                                color = Secondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Main Player Display Area: Artwork (on Mobile) OR Live 60fps Visualizer Stage (on TV), Metadata, Waveform, Controls
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isTv) {
                        if (!showFullscreenVisualizer) {
                            // Dedicated Widescreen TV Audio Visualizer Stage (unmounted during fullscreen so only 1 GPU loop runs!)
                            TvNowPlayingVisualizerStage(
                                uiState = uiState,
                                visualizerMode = visualizerMode,
                                accentColor = dynamicTopColor,
                                onCycleMode = { onSelectTvVisualizerMode(visualizerMode.next().id) },
                                onSelectMode = { onSelectTvVisualizerMode(it.id) },
                                onOpenFullscreen = { showFullscreenVisualizer = true },
                                onOpenArtistDetail = onOpenArtistDetail,
                                onOpenAlbumDetail = onOpenAlbumDetail
                            )
                        } else {
                            Spacer(modifier = Modifier.fillMaxWidth().height(250.dp))
                        }
                    } else {
                        // Mobile Portrait Album Artwork Container (clean, no visualizer clutter)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .shadow(28.dp, RoundedCornerShape(20.dp), ambientColor = dynamicTopColor, spotColor = dynamicTopColor)
                                .clip(RoundedCornerShape(20.dp))
                                .background(SurfaceContainerLowest)
                        ) {
                            NetImage(
                                url = uiState.currentTrack.imageUrl,
                                contentDescription = uiState.currentTrack.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                SurfaceContainerLowest.copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )

                            // Floating format chip (real file format of the playing track)
                            if (uiState.currentTrack.badge.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(SurfaceContainerLowest.copy(alpha = 0.85f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (uiState.isPlaying) {
                                        AnimatedEqualizerBars(
                                            barColor = Primary,
                                            secondaryBarColor = SecondaryFixedDim,
                                            barWidth = 2.dp,
                                            maxHeight = 12.dp
                                        )
                                    }
                                    Text(
                                        text = uiState.currentTrack.badge,
                                        color = OnSurface,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isTv) 14.dp else 20.dp))

                // Metadata & Primary Action Row
                val artistDisplay = com.example.data.cleanArtistName(uiState.currentTrack.artist)
                    .ifBlank { s.t("Neznámy interpret", "Unknown artist", "Unbekannter Künstler", "Neznámý interpret") }
                val albumDisplay = com.example.data.cleanAlbumName(uiState.currentTrack.album)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenArtistDetail() }
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = uiState.currentTrack.title,
                            color = OnSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = SecondaryFixed,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = artistDisplay,
                                color = SecondaryFixed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = s.t("Otvoriť interpreta", "Open artist", "Künstler öffnen", "Otevřít interpreta"),
                                tint = SecondaryFixed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("now_playing_like_btn")
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = s.t("Páči sa mi to", "Like", "Gefällt mir", "Líbí se mi"),
                                tint = if (isLiked) PrimaryContainer else OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenSleepTimer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bedtime,
                                contentDescription = s.sleepTimerTitle,
                                tint = if (isTimerActive) PrimaryContainer else OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onDownloadCurrentTrack,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.DownloadDone else if (isDownloading) Icons.Default.DownloadDone else Icons.Default.Download,
                                contentDescription = if (isDownloaded) s.localizeChip("Stiahnuté") else s.t("Stiahnuť", "Download", "Herunterladen", "Stáhnout"),
                                tint = if (isDownloaded) SecondaryFixed else if (isDownloading) PrimaryContainer else OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenEqualizer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = s.t("Ekvalizér", "Equalizer", "Equalizer", "Ekvalizér"),
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onOpenTrackMenu(uiState.currentTrack) },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = s.t("Viac možností", "More options", "Weitere Optionen", "Více možností"),
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Prominent Artist / Band & Album Quick-Jump Buttons (works for any playing mix/selection on TV & Phone)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerHigh.copy(alpha = 0.9f))
                            .border(1.dp, SecondaryFixed.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable { onOpenArtistDetail() }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("now_playing_open_artist_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = SecondaryFixed,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = s.t("INTERPRET / KAPELA", "ARTIST / BAND", "KÜNSTLER / BAND", "INTERPRET / KAPELA"),
                                    color = SecondaryFixed,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = artistDisplay,
                                    color = OnSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = s.t("Načítať interpreta", "Load artist", "Künstler laden", "Načíst interpreta"),
                            tint = SecondaryFixed,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (albumDisplay.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainerHigh.copy(alpha = 0.9f))
                                .border(1.dp, Primary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { onOpenAlbumDetail() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("now_playing_open_album_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Album,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "ALBUM",
                                        color = Primary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    )
                                    Text(
                                        text = albumDisplay,
                                        color = OnSurface,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = s.t("Otvoriť album", "Open album", "Album öffnen", "Otevřít album"),
                                tint = Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Waveform & Progress Scrubber (shows played + pre-buffered progress)
                Column(modifier = Modifier.fillMaxWidth()) {
                    val activeBarCount = (uiState.playbackProgress * (waveformHeights.size - 1))
                        .roundToInt()
                        .coerceIn(0, waveformHeights.lastIndex)
                    val bufferedBarCount = (uiState.bufferedProgress * (waveformHeights.size - 1))
                        .roundToInt()
                        .coerceIn(0, waveformHeights.lastIndex)
                    var scrubberFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                if (scrubberFocused) Modifier.border(2.dp, Color(0xFFFFEA00), RoundedCornerShape(8.dp))
                                else Modifier
                            )
                            .onFocusChanged { scrubberFocused = it.hasFocus }
                            .focusable()
                            .onKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown) {
                                    when (event.key) {
                                        Key.DirectionLeft -> {
                                            onScrubProgress((uiState.playbackProgress - 0.05f).coerceIn(0f, 1f))
                                            true
                                        }
                                        Key.DirectionRight -> {
                                            onScrubProgress((uiState.playbackProgress + 0.05f).coerceIn(0f, 1f))
                                            true
                                        }
                                        else -> false
                                    }
                                } else false
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val pct = (offset.x / size.width).coerceIn(0f, 1f)
                                    onScrubProgress(pct)
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val pct = (change.position.x / size.width).coerceIn(0f, 1f)
                                    onScrubProgress(pct)
                                }
                            }
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        waveformHeights.forEachIndexed { idx, fraction ->
                            if (idx == activeBarCount) {
                                // Playhead Scrub Pin
                                Box(
                                    modifier = Modifier.height(34.dp),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .offset(y = (-3).dp)
                                            .size(12.dp)
                                            .shadow(8.dp, CircleShape, spotColor = PrimaryContainer)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            } else {
                                val isPlayed = idx < activeBarCount
                                val isBuffered = idx <= bufferedBarCount
                                val barTint = when {
                                    isPlayed -> PrimaryContainer
                                    isBuffered -> SecondaryFixed.copy(alpha = 0.42f)
                                    else -> SurfaceContainerHighest
                                }
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height((32.dp * fraction).coerceAtLeast(6.dp))
                                        .clip(RoundedCornerShape(50))
                                        .background(barTint)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatMs(uiState.positionMs),
                            color = OnSurfaceVariant,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "-" + formatMs((uiState.durationMs - uiState.positionMs).coerceAtLeast(0L)),
                            color = OnSurfaceVariant,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Playback Transport Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shuffle Toggle
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { onToggleShuffle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = s.t("Náhodné prehrávanie", "Shuffle", "Zufallswiedergabe", "Náhodné přehrávání"),
                            tint = if (uiState.isShuffleEnabled) PrimaryContainer else OnSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        if (uiState.isShuffleEnabled) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 5.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryContainer)
                            )
                        }
                    }

                    // Previous Track
                    IconButton(
                        onClick = onPreviousClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = s.t("Predchádzajúca skladba", "Previous track", "Vorheriger Titel", "Předchozí skladba"),
                            tint = OnSurface,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Main Hero Play / Pause Button
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(24.dp, CircleShape, ambientColor = PrimaryContainer, spotColor = PrimaryContainer)
                            .clip(CircleShape)
                            .background(PrimaryContainer)
                            .clickable { onTogglePlayPause() }
                            .testTag("now_playing_main_play_pause"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (uiState.isPlaying) {
                                s.t("Pozastaviť", "Pause", "Pause", "Pozastavit")
                            } else {
                                s.t("Prehrať", "Play", "Abspielen", "Přehrát")
                            },
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Next Track
                    IconButton(
                        onClick = onNextClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = s.t("Ďalšia skladba", "Next track", "Nächster Titel", "Další skladba"),
                            tint = OnSurface,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Repeat One Toggle
                    IconButton(
                        onClick = onToggleRepeat,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RepeatOne,
                            contentDescription = s.t("Opakovať skladbu", "Repeat track", "Titel wiederholen", "Opakovat skladbu"),
                            tint = if (uiState.isRepeatOne) PrimaryContainer else OnSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Secondary Device / Queue Route Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceContainer.copy(alpha = 0.75f))
                            .clickable { onOpenStreamingSettings() }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Devices,
                            contentDescription = null,
                            tint = SecondaryFixed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (uiState.isLoggedIn) uiState.serverHost else s.t("Server nepripojený", "Server disconnected", "Server getrennt", "Server odpojen"),
                            color = OnSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainer.copy(alpha = 0.75f))
                            .clickable { onTabSelected("ĎALŠIE") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = s.t("Fronta", "Queue", "Warteschlange", "Fronta"),
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Bottom Interactive Drawer & Synced Lyrics Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Segmented Tab Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SurfaceContainerLow.copy(alpha = 0.9f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("ĎALŠIE", "TEXT", "PODOBNÉ").forEach { tab ->
                        val isSelected = uiState.nowPlayingTab == tab ||
                            (tab == "ĎALŠIE" && (uiState.nowPlayingTab == "NASLEDUJÚCE" || uiState.nowPlayingTab == "UP NEXT" || uiState.nowPlayingTab == "ĎALŠIE")) ||
                            (tab == "TEXT" && (uiState.nowPlayingTab == "LYRICS" || uiState.nowPlayingTab == "TEXT")) ||
                            (tab == "PODOBNÉ" && (uiState.nowPlayingTab == "RELATED" || uiState.nowPlayingTab == "PODOBNÉ"))
                        val displayTab = when (tab) {
                            "ĎALŠIE" -> s.tabUpcoming
                            "TEXT" -> s.tabLyrics
                            else -> s.tabSimilar
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) SurfaceContainerHighest else Color.Transparent)
                                .clickable { onTabSelected(tab) }
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (tab == "TEXT") {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryContainer)
                                )
                            }
                            Text(
                                text = displayTab,
                                color = if (isSelected) OnSurface else OnSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Synchronized Live Karaoke Lyrics Card Drawer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(SurfaceContainer.copy(alpha = 0.85f))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SurfaceContainerHighest)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    NowPlayingDrawerContent(
                        uiState = uiState,
                        onLyricLineClick = onLyricLineClick,
                        onQueueItemClick = onQueueItemClick,
                        onRelatedClick = onRelatedClick,
                        onRemoveFromQueue = onRemoveFromQueue,
                        onClearUpcomingQueue = onClearUpcomingQueue,
                        onOpenTrackMenu = onOpenTrackMenu,
                        onOpenTrackArtist = onOpenTrackArtist
                    )
                }
            }
        }
    }

        if (showFullscreenVisualizer) {
            TvFullscreenVisualizerOverlay(
                uiState = uiState,
                visualizerMode = visualizerMode,
                accentColor = dynamicTopColor,
                onSelectMode = { onSelectTvVisualizerMode(it.id) },
                onTogglePlayPause = onTogglePlayPause,
                onPreviousClick = onPreviousClick,
                onNextClick = onNextClick,
                onCloseFullscreen = { showFullscreenVisualizer = false }
            )
        }
    }
}

@Composable
private fun NowPlayingDrawerContent(
    uiState: SoundWaveUiState,
    onLyricLineClick: (Int) -> Unit,
    onQueueItemClick: (Int) -> Unit,
    onRelatedClick: (TrackItem) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearUpcomingQueue: () -> Unit,
    onOpenTrackMenu: (TrackItem) -> Unit,
    onOpenTrackArtist: (TrackItem) -> Unit
) {
    val s = LocalAppStrings.current
    when (uiState.nowPlayingTab) {
        "ĎALŠIE", "NASLEDUJÚCE", "UP NEXT" -> {
            val startIdx = (uiState.queueIndex + 1).coerceAtLeast(0)
            val upcoming = uiState.queue.drop(startIdx).take(15)
            if (upcoming.isEmpty()) {
                DrawerHint(
                    s.t(
                        "Fronta je prázdna. Spusti album alebo playlist a ďalšie skladby sa zobrazia tu.",
                        "Queue is empty. Play an album or playlist and upcoming tracks will appear here.",
                        "Die Warteschlange ist leer. Spiele ein Album oder eine Playlist ab, um nächste Titel zu sehen.",
                        "Fronta je prázdná. Spusť album nebo playlist a další skladby se zobrazí zde."
                    )
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.t(
                            "Nasledujúce v poradí (${upcoming.size})",
                            "Up next (${upcoming.size})",
                            "Als Nächstes (${upcoming.size})",
                            "Následující v pořadí (${upcoming.size})"
                        ),
                        color = OnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHighest)
                            .clickable { onClearUpcomingQueue() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ClearAll,
                            contentDescription = s.t("Vyčistiť", "Clear", "Leeren", "Vyčistit"),
                            tint = Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.t("Vyčistiť", "Clear", "Leeren", "Vyčistit"),
                            color = Primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                upcoming.forEachIndexed { offset, track ->
                    val queueIndex = startIdx + offset
                    DrawerTrackRow(
                        track = track,
                        onClick = { onQueueItemClick(queueIndex) },
                        onArtistClick = { onOpenTrackArtist(track) },
                        onRemove = { onRemoveFromQueue(queueIndex) },
                        onMenuClick = { onOpenTrackMenu(track) }
                    )
                }
                if (uiState.isShuffleEnabled) {
                    DrawerHint(
                        s.t(
                            "Náhodné poradie je zapnuté – ďalšia skladba sa môže líšiť od poradia vo fronte.",
                            "Shuffle is enabled – the next song may differ from the queue order.",
                            "Zufallswiedergabe ist aktiv – der nächste Titel kann von der Reihenfolge abweichen.",
                            "Náhodné pořadí je zapnuté – další skladba se může lišit od pořadí ve frontě."
                        )
                    )
                }
            }
        }
        "PODOBNÉ", "RELATED" -> {
            when {
                uiState.relatedLoading -> DrawerHint(
                    s.t("Hľadám podobné skladby…", "Finding related songs…", "Suche ähnliche Titel…", "Hledám podobné skladby…")
                )
                uiState.relatedTracks.isEmpty() -> DrawerHint(
                    s.t("Server nenašiel podobné skladby.", "Server found no related songs.", "Der Server hat keine ähnlichen Titel gefunden.", "Server nenašel podobné skladby.")
                )
                else -> uiState.relatedTracks.forEach { track ->
                    DrawerTrackRow(
                        track = track,
                        onClick = { onRelatedClick(track) },
                        onArtistClick = { onOpenTrackArtist(track) },
                        onRemove = null,
                        onMenuClick = { onOpenTrackMenu(track) }
                    )
                }
            }
        }
        else -> {
            val lines = uiState.lyrics
            when {
                uiState.lyricsLoading -> DrawerHint(
                    s.t("Načítavam text…", "Loading lyrics…", "Songtext wird geladen…", "Načítám text…")
                )
                lines.isEmpty() -> DrawerHint(s.emptyLyrics)
                lines.first().startMs < 0 -> {
                    // Plain (unsynced) lyrics
                    lines.take(120).forEach { line ->
                        Text(
                            text = line.text,
                            color = OnSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        )
                    }
                }
                else -> {
                    // Synced lyrics: show a window around the active line
                    val active = uiState.activeLyricIndex
                    val from = (active - 2).coerceAtLeast(0)
                    val to = (maxOf(active, 0) + 4).coerceAtMost(lines.lastIndex)
                    for (idx in from..to) {
                        val isCurrentLine = active == idx
                        Text(
                            text = lines[idx].text,
                            color = when {
                                isCurrentLine -> Color.White
                                idx < active -> OnSurfaceVariant.copy(alpha = 0.42f)
                                idx == active + 1 -> OnSurfaceVariant.copy(alpha = 0.65f)
                                else -> OnSurfaceVariant.copy(alpha = 0.32f)
                            },
                            fontSize = if (isCurrentLine) 20.sp else 16.sp,
                            fontWeight = if (isCurrentLine) FontWeight.ExtraBold else FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLyricLineClick(idx) }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerHint(text: String) {
    Text(
        text = text,
        color = OnSurfaceVariant,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    )
}

@Composable
private fun DrawerTrackRow(
    track: TrackItem,
    onClick: () -> Unit,
    onArtistClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceContainerHighest)
        ) {
            NetImage(
                url = track.imageUrl,
                contentDescription = track.title,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = OnSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = SecondaryFixed,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (onArtistClick != null) {
                    Modifier.clickable { onArtistClick() }
                } else {
                    Modifier
                }
            )
        }
        Text(text = track.duration, color = OnSurfaceVariant, fontSize = 12.sp)

        val s = LocalAppStrings.current
        if (onArtistClick != null) {
            IconButton(
                onClick = onArtistClick,
                modifier = Modifier
                    .size(32.dp)
                    .focusProperties { canFocus = false }
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = s.t("Otvoriť interpreta", "Open artist", "Künstler öffnen", "Otevřít interpreta"),
                    tint = SecondaryFixed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (onMenuClick != null) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .size(32.dp)
                    .focusProperties { canFocus = false }
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = s.t("Možnosti", "Options", "Optionen", "Možnosti"),
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (onRemove != null) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(32.dp)
                    .focusProperties { canFocus = false }
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = s.t("Odstrániť z fronty", "Remove from queue", "Aus Warteschlange entfernen", "Odstranit z fronty"),
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun hslToComposeColor(hue: Float, saturation: Float, lightness: Float): Color {
    val c = (1f - kotlin.math.abs(2f * lightness - 1f)) * saturation
    val x = c * (1f - kotlin.math.abs((hue / 60f) % 2f - 1f))
    val m = lightness - c / 2f
    val (r, g, b) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (r + m).coerceIn(0f, 1f),
        green = (g + m).coerceIn(0f, 1f),
        blue = (b + m).coerceIn(0f, 1f),
        alpha = 1f
    )
}

