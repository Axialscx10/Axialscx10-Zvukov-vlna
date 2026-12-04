package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AppScreen
import com.example.data.SleepTimerOption
import com.example.data.TrackItem
import com.example.data.formatTrackSubtitle
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.OutlineVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SecondaryFixedDim
import com.example.ui.theme.Surface
import com.example.ui.theme.SurfaceBright
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.TertiaryContainer

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private object SoundWaveImageLoader {
    @Volatile
    private var instance: coil.ImageLoader? = null

    fun get(context: android.content.Context): coil.ImageLoader {
        instance?.let { return it }
        return synchronized(this) {
            instance ?: run {
                val appCtx = context.applicationContext
                val isTv = com.example.isTelevision(appCtx)
                val isLowRam = (appCtx.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager)?.isLowRamDevice == true
                val dispatcher = okhttp3.Dispatcher().apply {
                    maxRequests = if (isTv) 6 else 10
                    maxRequestsPerHost = if (isTv) 3 else 4
                }
                val okHttp = okhttp3.OkHttpClient.Builder()
                    .dispatcher(dispatcher)
                    .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build()
                coil.ImageLoader.Builder(appCtx)
                    .okHttpClient(okHttp)
                    .memoryCache {
                        coil.memory.MemoryCache.Builder(appCtx)
                            .maxSizePercent(if (isTv || isLowRam) 0.12 else 0.22)
                            .build()
                    }
                    .diskCache {
                        coil.disk.DiskCache.Builder()
                            .directory(java.io.File(appCtx.cacheDir, "image_cache"))
                            .maxSizeBytes(if (isTv) 64L * 1024L * 1024L else 128L * 1024L * 1024L)
                            .build()
                    }
                    .bitmapConfig(android.graphics.Bitmap.Config.RGB_565)
                    .crossfade(false)
                    // Avoid hardware bitmaps on Android TV boxes where GPU rasterizer OOMs / glitches with Compose shadows
                    .allowHardware(!isTv && !isLowRam)
                    .respectCacheHeaders(false)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

@Composable
fun NetImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center
) {
    if (url.isBlank()) {
        SynthwaveFallbackArt(modifier = modifier)
        return
    }
    val context = LocalContext.current
    val imageLoader = remember(context) { SoundWaveImageLoader.get(context) }
    val request = remember(url, context) {
        ImageRequest.Builder(context)
            .data(url)
            .size(192)
            .precision(coil.size.Precision.INEXACT)
            .bitmapConfig(android.graphics.Bitmap.Config.RGB_565)
            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        imageLoader = imageLoader,
        contentDescription = contentDescription,
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier.background(Color(0xFF1A1624))
    )
}

@Composable
fun SynthwaveFallbackArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .aspectRatio(1f)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF201625),
                        Color(0xFF2D1420),
                        Color(0xFF131D2A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Album,
            contentDescription = null,
            tint = Primary.copy(alpha = 0.75f),
            modifier = Modifier
                .fillMaxSize(0.48f)
                .aspectRatio(1f)
        )
    }
}

@Composable
fun AnimatedEqualizerBars(
    modifier: Modifier = Modifier,
    isAnimating: Boolean = true,
    barColor: Color = PrimaryContainer,
    secondaryBarColor: Color = SecondaryFixed,
    barWidth: Dp = 3.dp,
    maxHeight: Dp = 16.dp
) {
    val context = LocalContext.current
    val isTv = remember(context) { com.example.isTelevision(context) }
    if (isAnimating && !isTv) {
        val infiniteTransition = rememberInfiniteTransition(label = "eq_bars")
        val bar1 by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(420, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "b1"
        )
        val bar2 by infiniteTransition.animateFloat(
            initialValue = 0.9f,
            targetValue = 0.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "b2"
        )
        val bar3 by infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "b3"
        )

        Row(
            modifier = modifier.height(maxHeight),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(bar1)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(bar2)
                    .clip(RoundedCornerShape(50))
                    .background(secondaryBarColor)
            )
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(bar3)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    } else {
        // Paused state: Static bars with ZERO animation, zero recompositions, and zero battery drain!
        Row(
            modifier = modifier.height(maxHeight),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(0.40f)
                    .clip(RoundedCornerShape(50))
                    .background(barColor.copy(alpha = 0.75f))
            )
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(0.70f)
                    .clip(RoundedCornerShape(50))
                    .background(secondaryBarColor.copy(alpha = 0.75f))
            )
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(0.45f)
                    .clip(RoundedCornerShape(50))
                    .background(barColor.copy(alpha = 0.75f))
            )
        }
    }
}

@Composable
fun SoundWaveBrandLogoCircle(
    useGraphicEqIcon: Boolean = false,
    size: Dp = 34.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(Color(0xFF28204E), Color(0xFF0A0B14))
                )
            )
            .border(
                width = 1.5.dp,
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(Color(0xFF00E5FF), Color(0xFFFF5545))
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (useGraphicEqIcon) Icons.Default.GraphicEq else Icons.Default.Headphones,
            contentDescription = "SoundWave Logo",
            tint = if (useGraphicEqIcon) Color(0xFF00E5FF) else Color.White,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
fun SoundWaveMainTopBar(
    useGraphicEqLogo: Boolean = false,
    showSearchIcon: Boolean = true,
    onCastClick: () -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onEqualizerQuickClick: () -> Unit
) {
    val s = com.example.data.LocalAppStrings.current
    Surface(
        color = Surface.copy(alpha = 0.92f),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.clickable { onProfileClick() }
            ) {
                SoundWaveBrandLogoCircle(useGraphicEqIcon = useGraphicEqLogo)
                Text(
                    text = "SoundWave",
                    color = OnSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onEqualizerQuickClick,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("top_eq_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Equalizer,
                        contentDescription = s.equalizerTitle,
                        tint = Primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onCastClick,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("top_cast_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = s.navSettings,
                        tint = OnSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (showSearchIcon) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("top_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = s.t("Hľadať", "Search", "Suchen", "Hledat"),
                            tint = OnSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Primary)
                        .clickable { onProfileClick() }
                        .testTag("top_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = s.t("Menu / Jazyk / Téma", "Menu / Language / Theme", "Menü / Sprache / Theme", "Menu / Jazyk / Motiv"),
                        tint = OnPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StackTopBar(
    title: String,
    showLogo: Boolean = true,
    masterSwitchChecked: Boolean? = null,
    onMasterSwitchChange: ((Boolean) -> Unit)? = null,
    onBackClick: () -> Unit,
    onMoreClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = Surface.copy(alpha = 0.92f),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("stack_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Späť",
                        tint = OnSurface
                    )
                }
                if (showLogo) {
                    Spacer(modifier = Modifier.width(4.dp))
                    SoundWaveBrandLogoCircle(useGraphicEqIcon = false, size = 32.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = title,
                    color = OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (masterSwitchChecked != null && onMasterSwitchChange != null) {
                    Switch(
                        checked = masterSwitchChecked,
                        onCheckedChange = onMasterSwitchChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Primary,
                            uncheckedThumbColor = OnSurfaceVariant,
                            uncheckedTrackColor = SurfaceContainerHighest
                        ),
                        modifier = Modifier.testTag("eq_master_switch")
                    )
                }
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("stack_more_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Viac možností / Prepnúť obrazovku",
                        tint = OnSurface
                    )
                }
                if (showLogo) {
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onProfileClick() }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profil",
                                tint = OnPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassMiniPlayerDock(
    track: TrackItem,
    isPlaying: Boolean,
    progress: Float,
    isLiked: Boolean,
    subtitleVariant: String = "",
    badgeText: String = "",
    showSkipPrevious: Boolean = false,
    showCastButton: Boolean = false,
    showAirPodsSubtitle: Boolean = false,
    onDockClick: () -> Unit,
    onLikeClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit = {},
    onCastClick: () -> Unit = {},
    onOpenArtistClick: (() -> Unit)? = null,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .shadow(16.dp, RoundedCornerShape(12.dp), spotColor = Color.Black)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainerHigh) // Adapts to Dark, Light, and AMOLED themes!
            .border(1.dp, OutlineVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .clickable { onDockClick() }
            .testTag("mini_player_dock")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Slim progress line (2.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(SurfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.01f, 1f))
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Primary, PrimaryContainer)
                            )
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Album Art (38dp x 38dp)
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainerHighest)
                ) {
                    NetImage(
                        url = track.imageUrl,
                        contentDescription = track.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Track title & badge, artist/subtitle
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = track.title,
                            color = OnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false) // Title yields space to badge!
                        )
                        if (badgeText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SecondaryFixed.copy(alpha = 0.22f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    color = SecondaryFixed,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    softWrap = false, // Never wrap vertically!
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = subtitleVariant.ifBlank { formatTrackSubtitle(track.artist, track.album, track.title) },
                        color = SecondaryFixed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (onOpenArtistClick != null) {
                            Modifier
                                .focusProperties { canFocus = false }
                                .clickable { onOpenArtistClick() }
                        } else {
                            Modifier
                        }
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Controls: Artist Jump, Play/Pause, Next, and Dismiss ("X")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (onOpenArtistClick != null) {
                        IconButton(
                            onClick = onOpenArtistClick,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("mini_player_open_artist")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Prejsť na interpreta",
                                tint = SecondaryFixed,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    // Play / Pause Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(6.dp, CircleShape, spotColor = PrimaryContainer)
                            .clip(CircleShape)
                            .background(PrimaryContainer)
                            .clickable { onPlayPauseClick() }
                            .testTag("mini_player_play_pause"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pozastaviť" else "Prehrať",
                            tint = OnPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Next Button
                    IconButton(
                        onClick = onNextClick,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("mini_player_next")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Ďalšia skladba",
                            tint = OnSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Close / Dismiss Mini-Player Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .focusProperties { canFocus = false }
                            .testTag("mini_player_dismiss")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Zavrieť mini prehrávač",
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SoundWaveBottomNavBar(
    currentScreen: AppScreen,
    strings: com.example.data.AppStringsBundle? = null,
    onTabSelected: (AppScreen) -> Unit
) {
    val s = strings ?: com.example.data.LocalAppStrings.current
    Surface(
        color = SurfaceContainerLowest, // Adapts to Dark, Light, and AMOLED themes!
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(OutlineVariant.copy(alpha = 0.35f))
            )
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                .height(64.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = s.navHome,
                selected = currentScreen == AppScreen.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = { onTabSelected(AppScreen.HOME) },
                testTag = "nav_home"
            )
            BottomNavItem(
                label = s.navExplore,
                selected = currentScreen == AppScreen.EXPLORE,
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore,
                onClick = { onTabSelected(AppScreen.EXPLORE) },
                testTag = "nav_explore"
            )
            BottomNavItem(
                label = s.navLibrary,
                selected = currentScreen == AppScreen.LIBRARY,
                selectedIcon = Icons.Filled.LibraryMusic,
                unselectedIcon = Icons.Outlined.LibraryMusic,
                onClick = { onTabSelected(AppScreen.LIBRARY) },
                testTag = "nav_library"
            )
            BottomNavItem(
                label = s.navSettings,
                selected = currentScreen == AppScreen.UPGRADE_STREAMING,
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                onClick = { onTabSelected(AppScreen.UPGRADE_STREAMING) },
                testTag = "nav_settings"
            )
        }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val tint = if (selected) PrimaryContainer else OnSurfaceVariant
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickScreenSwitcherModal(
    currentScreen: AppScreen,
    onSelectScreen: (AppScreen) -> Unit,
    onOpenAutoEq: () -> Unit,
    onDismiss: () -> Unit,
    onLogout: (() -> Unit)? = null,
    onOpenGuide: (() -> Unit)? = null,
    currentThemeMode: String = "DARK",
    currentLanguage: String = "SYSTEM",
    onThemeModeChange: ((String) -> Unit)? = null,
    onLanguageChange: ((String) -> Unit)? = null
) {
    val s = com.example.data.LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceContainerLow,
        contentColor = OnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = s.t("SoundWave • Rýchle menu", "SoundWave • Quick Menu", "SoundWave • Schnellmenü", "SoundWave • Rychlé menu"),
                color = Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = s.t("Téma, jazyk a navigácia", "Theme, Language & Navigation", "Theme, Sprache & Navigation", "Motiv, jazyk a navigace"),
                color = OnSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            // Instant Theme & Language Quick Controls right inside the Profile menu
            if (onThemeModeChange != null || onLanguageChange != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainer)
                        .border(1.dp, OutlineVariant.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onThemeModeChange != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.t("Téma aplikácie", "App Theme", "App-Theme", "Motiv aplikace"),
                                color = OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val quickThemes = listOf(
                            Triple("DARK", s.t("Tmavý", "Dark", "Dunkel", "Tmavý"), Icons.Default.DarkMode),
                            Triple("LIGHT", s.t("Svetlý", "Light", "Hell", "Světlý"), Icons.Default.LightMode),
                            Triple("AMOLED", "Amoled", Icons.Default.Brightness4),
                            Triple("SYSTEM", s.t("Systém", "System", "System", "Systém"), Icons.Default.BrightnessAuto)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickThemes.forEach { (mode, label, icon) ->
                                val selected = currentThemeMode == mode
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) Primary.copy(alpha = 0.22f) else SurfaceContainerHigh)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) Primary else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onThemeModeChange(mode) }
                                        .padding(vertical = 8.dp, horizontal = 2.dp)
                                        .testTag("quick_theme_${mode.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (selected) Primary else OnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = label,
                                        color = if (selected) Primary else OnSurface,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (onLanguageChange != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${s.sectionLanguage} / Language",
                                color = OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val quickLanguages = listOf(
                            Triple("SYSTEM", "Auto", "🌐"),
                            Triple("en", "EN", "🇬🇧"),
                            Triple("de", "DE", "🇩🇪"),
                            Triple("sk", "SK", "🇸🇰"),
                            Triple("cs", "CS", "🇨🇿")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickLanguages.forEach { (code, label, flag) ->
                                val selected = currentLanguage.equals(code, ignoreCase = true)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) Primary.copy(alpha = 0.22f) else SurfaceContainerHigh)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) Primary else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onLanguageChange(code) }
                                        .padding(vertical = 8.dp, horizontal = 2.dp)
                                        .testTag("quick_lang_${code.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(text = flag, fontSize = 16.sp)
                                    Text(
                                        text = label,
                                        color = if (selected) Primary else OnSurface,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val items = listOf(
                Triple(AppScreen.HOME, s.t("1. Domov (Rýchly výber & mixy)", "1. Home (Quick picks & mixes)", "1. Start (Schnellauswahl & Mixe)", "1. Domů (Rychlý výběr & mixy)"), Icons.Default.Home),
                Triple(AppScreen.EXPLORE, s.t("2. Objavuj (Hľadanie v Navidrome)", "2. Explore (Search in Navidrome)", "2. Entdecken (Suche in Navidrome)", "2. Objevuj (Hledání v Navidrome)"), Icons.Default.Explore),
                Triple(AppScreen.LIBRARY, s.t("3. Knižnica (Kolekcia & zoznamy)", "3. Library (Collection & playlists)", "3. Mediathek (Sammlung & Playlists)", "3. Knihovna (Kolekce & seznamy)"), Icons.Default.LibraryMusic),
                Triple(AppScreen.NOW_PLAYING, s.t("4. Práve hrá (Texty & fronta)", "4. Now Playing (Lyrics & queue)", "4. Wiedergabe (Songtext & Warteschlange)", "4. Právě hraje (Texty & fronta)"), Icons.Default.PlayArrow),
                Triple(AppScreen.EQUALIZER, s.t("5. 10-Pásmový Ekvalizér & DSP", "5. 10-Band Equalizer & DSP", "5. 10-Band Equalizer & DSP", "5. 10pásmový Ekvalizér & DSP"), Icons.Default.Equalizer),
                Triple(AppScreen.UPGRADE_STREAMING, s.t("6. Nastavenia & kvalita streamu", "6. Settings & Streaming Quality", "6. Einstellungen & Streaming-Qualität", "6. Nastavení & kvalita streamu"), Icons.Default.Tune),
                Triple(AppScreen.SERVER_LOGIN, s.t("7. Pripojenie k Navidrome (Prihlásenie)", "7. Navidrome Connection (Sign In)", "7. Navidrome-Verbindung (Anmeldung)", "7. Připojení k Navidrome (Přihlášení)"), Icons.Default.Dns)
            )

            items.forEach { (screen, label, icon) ->
                val isCurrent = currentScreen == screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCurrent) PrimaryContainer.copy(alpha = 0.2f) else SurfaceContainer)
                        .clickable { onSelectScreen(screen) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isCurrent) PrimaryContainer else SecondaryFixed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = label,
                            color = if (isCurrent) Primary else OnSurface,
                            fontSize = 14.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    if (isCurrent) {
                        Text(
                            text = s.t("AKTÍVNE", "ACTIVE", "AKTIV", "AKTIVNÍ"),
                            color = PrimaryContainer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainerHigh)
                    .clickable { onOpenAutoEq() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "8. ${s.autoEqTitle}",
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = s.t("OTVORIŤ", "OPEN", "ÖFFNEN", "OTEVŘÍT"),
                    color = SecondaryFixed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (onOpenGuide != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .clickable { onOpenGuide() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = s.t("Sprievodca aplikáciou (Manuál)", "App Guide (Manual)", "App-Anleitung (Handbuch)", "Průvodce aplikací (Manuál)"),
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (onLogout != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainer)
                        .clickable { onLogout() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = s.serverLogoutButton,
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackActionsBottomSheet(
    track: TrackItem,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    isLiked: Boolean,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onDownload: () -> Unit,
    onDeleteDownload: () -> Unit,
    onToggleLike: () -> Unit,
    onShare: () -> Unit,
    onOpenArtist: (() -> Unit)? = null,
    onOpenAlbum: (() -> Unit)? = null
) {
    val s = com.example.data.LocalAppStrings.current
    val cleanArtist = com.example.data.cleanArtistName(track.artist).ifBlank {
        s.t("Neznámy interpret", "Unknown Artist", "Unbekannter Künstler", "Neznámý interpret")
    }
    val cleanAlbum = com.example.data.cleanAlbumName(track.album)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceContainerLow,
        contentColor = OnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainer)
                    .clickable(enabled = onOpenArtist != null) {
                        onOpenArtist?.invoke()
                        onDismiss()
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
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
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$cleanArtist • ${cleanAlbum.ifBlank { "Navidrome" }}",
                        color = OnSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (track.techLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = track.techLine,
                            color = SecondaryFixed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (onOpenArtist != null) {
                TrackActionRow(
                    icon = Icons.Default.Person,
                    title = s.t("Prejsť na interpreta: $cleanArtist", "Go to artist: $cleanArtist", "Zum Künstler: $cleanArtist", "Přejít na interpreta: $cleanArtist"),
                    subtitle = s.t("Zobraziť všetky albumy a skladby interpreta", "View all albums and tracks by this artist", "Alle Alben und Titel dieses Künstlers anzeigen", "Zobrazit všechna alba a skladby interpreta"),
                    iconTint = SecondaryFixed,
                    onClick = {
                        onOpenArtist()
                        onDismiss()
                    }
                )
            }

            if (onOpenAlbum != null && cleanAlbum.isNotBlank()) {
                TrackActionRow(
                    icon = Icons.Default.Album,
                    title = s.t("Prejsť na album: $cleanAlbum", "Go to album: $cleanAlbum", "Zum Album: $cleanAlbum", "Přejít na album: $cleanAlbum"),
                    subtitle = s.t("Otvoriť celý album tejto skladby", "Open the full album for this track", "Das gesamte Album dieses Titels öffnen", "Otevřít celé album této skladby"),
                    iconTint = PrimaryContainer,
                    onClick = {
                        onOpenAlbum()
                        onDismiss()
                    }
                )
            }

            TrackActionRow(
                icon = Icons.Default.PlayArrow,
                title = s.t("Prehrať teraz", "Play now", "Jetzt abspielen", "Přehrát nyní"),
                subtitle = s.t("Spustiť okamžité prehrávanie", "Start playing immediately", "Wiedergabe sofort starten", "Spustit okamžité přehrávání"),
                iconTint = Primary,
                onClick = {
                    onPlayNow()
                    onDismiss()
                }
            )

            TrackActionRow(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                title = s.t("Prehrať ako nasledujúcu", "Play next", "Als Nächstes abspielen", "Přehrát jako následující"),
                subtitle = s.t("Zaradiť hneď za práve hrajúcu skladbu", "Queue right after the current track", "Direkt nach dem aktuellen Titel einreihen", "Zařadit hned za právě hrající skladbu"),
                iconTint = PrimaryContainer,
                onClick = {
                    onPlayNext()
                    onDismiss()
                }
            )

            TrackActionRow(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                title = s.t("Pridať na koniec poradia", "Add to queue", "Zur Warteschlange hinzufügen", "Přidat na konec fronty"),
                subtitle = s.t("Zaradiť na koniec aktuálneho zoznamu", "Append to the end of the current queue", "Ans Ende der aktuellen Warteschlange anfügen", "Zařadit na konec aktuální fronty"),
                iconTint = SecondaryFixed,
                onClick = {
                    onAddToQueue()
                    onDismiss()
                }
            )

            if (isDownloaded) {
                TrackActionRow(
                    icon = Icons.Default.Delete,
                    title = s.t("Odstrániť zo stiahnutých", "Remove download", "Download entfernen", "Odstranit ze stažených"),
                    subtitle = s.t("Uvoľniť miesto v pamäti zariadenia", "Free up storage on your device", "Speicherplatz auf dem Gerät freigeben", "Uvolnit místo v paměti zařízení"),
                    iconTint = Primary,
                    onClick = {
                        onDeleteDownload()
                        onDismiss()
                    }
                )
            } else {
                TrackActionRow(
                    icon = if (isDownloading) Icons.Default.DownloadDone else Icons.Default.Download,
                    title = if (isDownloading) {
                        s.t("Sťahuje sa do pamäte…", "Downloading…", "Wird heruntergeladen…", "Stahuje se do paměti…")
                    } else {
                        s.t("Stiahnuť na offline počúvanie", "Download for offline playback", "Für Offline-Wiedergabe herunterladen", "Stáhnout pro offline poslech")
                    },
                    subtitle = if (isDownloading) {
                        s.t("Počkajte na stiahnutie", "Please wait for download to finish", "Bitte warten, bis der Download abgeschlossen ist", "Počkejte na dokončení stahování")
                    } else {
                        s.t("Uložiť skladbu na počúvanie bez internetu", "Save track to listen without internet", "Titel zum Hören ohne Internet speichern", "Uložit skladbu pro poslech bez internetu")
                    },
                    iconTint = if (isDownloading) SecondaryFixed else PrimaryContainer,
                    onClick = {
                        if (!isDownloading) {
                            onDownload()
                            onDismiss()
                        }
                    }
                )
            }

            TrackActionRow(
                icon = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                title = if (isLiked) {
                    s.t("Odstrániť z obľúbených", "Remove from favorites", "Aus Favoriten entfernen", "Odstranit z oblíbených")
                } else {
                    s.t("Pridať do obľúbených", "Add to favorites", "Zu Favoriten hinzufügen", "Přidat do oblíbených")
                },
                subtitle = if (isLiked) {
                    s.t("Odobrať hviezdičku na serveri", "Unstar on server", "Markierung auf dem Server entfernen", "Odebrat hvězdičku na serveru")
                } else {
                    s.t("Označiť srdiečkom / hviezdičkou", "Mark with heart / star", "Mit Herz / Stern markieren", "Označit srdíčkem / hvězdičkou")
                },
                iconTint = if (isLiked) PrimaryContainer else OnSurfaceVariant,
                onClick = {
                    onToggleLike()
                    onDismiss()
                }
            )

            TrackActionRow(
                icon = Icons.Default.Share,
                title = s.t("Zdieľať skladbu", "Share track", "Titel teilen", "Sdílet skladbu"),
                subtitle = s.t("Odoslať názov a interpreta do inej aplikácie", "Send title and artist to another app", "Titel und Künstler an eine andere App senden", "Odeslat název a interpreta do jiné aplikace"),
                iconTint = OnSurface,
                onClick = {
                    onShare()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun TrackActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainer)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(SurfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = OnSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = OnSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    currentOption: SleepTimerOption,
    remainingSeconds: Int,
    onDismiss: () -> Unit,
    onSelectOption: (SleepTimerOption) -> Unit
) {
    val s = com.example.data.LocalAppStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceContainerLow,
        contentColor = OnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainer.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = PrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = s.sleepTimerTitle,
                        color = OnSurface,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.t("Automatické pozastavenie po vybranom čase", "Automatically pause playback after selected time", "Wiedergabe nach der gewählten Zeit automatisch pausieren", "Automatické pozastavení po zvoleném čase"),
                        color = OnSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }

            if (remainingSeconds > 0) {
                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryContainer.copy(alpha = 0.15f))
                        .border(1.dp, PrimaryContainer.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.t("Aktívny odpočet:", "Active countdown:", "Aktiver Countdown:", "Aktivní odpočet:"),
                        color = OnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = String.format(java.util.Locale.US, "%02d:%02d", mins, secs),
                        color = PrimaryContainer,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            SleepTimerOption.values().forEach { option ->
                val isSelected = currentOption == option
                val optionLabel = when (option) {
                    SleepTimerOption.OFF -> s.t("Vypnuté", "Off", "Aus", "Vypnuto")
                    SleepTimerOption.MIN_15 -> s.t("15 minút", "15 minutes", "15 Minuten", "15 minut")
                    SleepTimerOption.MIN_30 -> s.t("30 minút", "30 minutes", "30 Minuten", "30 minut")
                    SleepTimerOption.MIN_45 -> s.t("45 minút", "45 minutes", "45 Minuten", "45 minut")
                    SleepTimerOption.MIN_60 -> s.t("60 minút", "60 minutes", "60 Minuten", "60 minut")
                    SleepTimerOption.END_OF_TRACK -> s.t("Na konci skladby", "End of track", "Ende des Titels", "Na konci skladby")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) PrimaryContainer.copy(alpha = 0.18f) else SurfaceContainer)
                        .clickable { onSelectOption(option) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = optionLabel,
                        color = if (isSelected) Primary else OnSurface,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = s.t("Zvolené", "Selected", "Ausgewählt", "Vybráno"),
                            tint = PrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

