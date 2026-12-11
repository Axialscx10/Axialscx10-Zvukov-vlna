package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.LocalAppStrings
import com.example.ui.theme.LocalSoundWaveColors
import android.view.KeyEvent
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.data.AppScreen
import com.example.data.formatTrackSubtitle
import com.example.ui.SoundWaveViewModel
import com.example.ui.components.GlassMiniPlayerDock
import com.example.ui.components.OnboardingGuideDialog
import com.example.ui.components.QuickScreenSwitcherModal
import com.example.ui.components.SleepTimerBottomSheet
import com.example.ui.components.SoundWaveBottomNavBar
import com.example.ui.components.SoundWaveMainTopBar
import com.example.ui.components.StackTopBar
import com.example.ui.components.TrackActionsBottomSheet
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.ServerLoginScreen
import com.example.ui.screens.StreamingSettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Surface

import android.content.Context
import android.view.WindowManager
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

fun isTelevision(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? android.app.UiModeManager
    if (uiModeManager?.currentModeType == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION) {
        return true
    }
    val pm = context.packageManager
    @Suppress("DEPRECATION")
    return pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
           pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION) ||
           !pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
}

class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        com.example.playback.AudioMeterBus.meteringEnabled = true
    }

    override fun onStop() {
        com.example.playback.AudioMeterBus.meteringEnabled = false
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isTvDevice = isTelevision(this)
        if (isTvDevice) {
            runCatching {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        try {
            enableEdgeToEdge()
        } catch (_: Throwable) {
            // TV ROMs or custom displays may lack standard window insets controllers
        }
        setContent {
            val viewModel: SoundWaveViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            CompositionLocalProvider(LocalAppStrings provides uiState.strings) {
                MyApplicationTheme(themeMode = uiState.themeMode) {
                    val isDarkTheme = LocalSoundWaveColors.current.isDark
                    val view = LocalView.current
                    // Keep screen awake ONLY on Android TV / Google TV (so TCL Eco dimming & screensaver
                    // never interrupt visualizers); phones keep normal system screen timeout to save battery.
                    val keepScreenAwake = isTvDevice

                    DisposableEffect(view, keepScreenAwake) {
                        view.keepScreenOn = keepScreenAwake
                        runCatching {
                            if (keepScreenAwake) {
                                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                            } else {
                                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                            }
                        }
                        onDispose {
                            if (!isTvDevice) {
                                view.keepScreenOn = false
                                runCatching { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
                            }
                        }
                    }

                    // TCL / Google TV Anti-Eco & Anti-Auto-Standby Heartbeat (TV only):
                    LaunchedEffect(isTvDevice, uiState.isPlaying) {
                        if (isTvDevice) {
                            while (true) {
                                runCatching {
                                    view.keepScreenOn = true
                                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                                    onUserInteraction()
                                }
                                delay(45_000L)
                            }
                        }
                    }

                    SideEffect {
                        runCatching {
                            val controller = WindowCompat.getInsetsController(window, view)
                            controller.isAppearanceLightStatusBars = !isDarkTheme
                            controller.isAppearanceLightNavigationBars = !isDarkTheme
                        }
                    }
                    SoundWaveApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun SoundWaveApp(
    viewModel: SoundWaveViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isTv = remember(context) { isTelevision(context) }
    val contentFocusRequester = remember { FocusRequester() }

    LaunchedEffect(
        isTv,
        uiState.currentScreen,
        uiState.detail?.id
    ) {
        val anyModalOpen = uiState.showOnboarding ||
            uiState.showScreenSwitcherSheet ||
            uiState.showSleepTimerModal ||
            uiState.trackMenuTarget != null
        if (isTv && !anyModalOpen) {
            delay(100)
            try {
                contentFocusRequester.requestFocus()
            } catch (_: Throwable) {
                // Ignore if focusable node is not attached yet
            }
        }
    }

    // Android 13+ needs a runtime permission for the playback notification on phones & tablets.
    // On Android TV / Google TV, notifications are not supported and requesting POST_NOTIFICATIONS
    // throws an ActivityNotFoundException or SecurityException that crashes the app on startup.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(isTv) {
        if (!isTv &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            try {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } catch (_: Throwable) {
                // Gracefully ignore on devices without a permissions dialog activity
            }
        }
    }

    // One-shot messages (errors, confirmations) from the ViewModel
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.consumeMessage()
        }
    }

    val hasTrack = uiState.currentTrack.id.isNotBlank()

    BackHandler(
        enabled = (uiState.currentScreen != AppScreen.HOME &&
            !(uiState.currentScreen == AppScreen.SERVER_LOGIN && !uiState.isLoggedIn)) ||
            uiState.showOnboarding ||
            uiState.showScreenSwitcherSheet ||
            uiState.showSleepTimerModal ||
            uiState.trackMenuTarget != null
    ) {
        when {
            uiState.showOnboarding -> viewModel.dismissOnboarding()
            uiState.showSleepTimerModal -> viewModel.setShowSleepTimerModal(false)
            uiState.trackMenuTarget != null -> viewModel.setTrackMenuTarget(null)
            uiState.showScreenSwitcherSheet -> viewModel.setShowScreenSwitcherSheet(false)
            else -> viewModel.navigateBack()
        }
    }

    val isMainTabScreen = uiState.currentScreen in setOf(
        AppScreen.HOME,
        AppScreen.EXPLORE,
        AppScreen.LIBRARY,
        AppScreen.UPGRADE_STREAMING
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .onPreviewKeyEvent { event ->
                if (event.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                            viewModel.togglePlayPause()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_PLAY -> {
                            viewModel.play()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                            viewModel.pause()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_NEXT -> {
                            viewModel.skipToNextTrack()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                            viewModel.skipToPreviousTrack()
                            true
                        }
                        KeyEvent.KEYCODE_MEDIA_STOP -> {
                            viewModel.dismissMiniPlayer()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar based on active screen
            when (uiState.currentScreen) {
                AppScreen.HOME, AppScreen.LIBRARY -> {
                    SoundWaveMainTopBar(
                        useGraphicEqLogo = false,
                        showSearchIcon = true,
                        onCastClick = { viewModel.navigateTo(AppScreen.UPGRADE_STREAMING) },
                        onSearchClick = { viewModel.navigateTo(AppScreen.EXPLORE) },
                        onProfileClick = { viewModel.setShowScreenSwitcherSheet(true) },
                        onEqualizerQuickClick = { viewModel.navigateTo(AppScreen.EQUALIZER) }
                    )
                }
                AppScreen.EXPLORE -> {
                    SoundWaveMainTopBar(
                        useGraphicEqLogo = true,
                        showSearchIcon = false,
                        onCastClick = { viewModel.navigateTo(AppScreen.UPGRADE_STREAMING) },
                        onSearchClick = {},
                        onProfileClick = { viewModel.setShowScreenSwitcherSheet(true) },
                        onEqualizerQuickClick = { viewModel.navigateTo(AppScreen.EQUALIZER) }
                    )
                }
                AppScreen.EQUALIZER -> {
                    StackTopBar(
                        title = uiState.strings.t(
                            sk = "Ekvalizér a zvukové profily",
                            en = "Equalizer & Sound Profiles",
                            de = "Equalizer & Klangprofile",
                            cs = "Ekvalizér a zvukové profily"
                        ),
                        showLogo = false,
                        masterSwitchChecked = uiState.eqMasterEnabled,
                        onMasterSwitchChange = { viewModel.toggleEqMaster(it) },
                        onBackClick = { viewModel.navigateBack() },
                        onMoreClick = { viewModel.setShowScreenSwitcherSheet(true) },
                        onProfileClick = { viewModel.setShowScreenSwitcherSheet(true) }
                    )
                }
                AppScreen.SERVER_LOGIN -> {
                    StackTopBar(
                        title = uiState.strings.t(
                            sk = "Prihlásenie na server",
                            en = "Server Login",
                            de = "Server-Anmeldung",
                            cs = "Přihlášení k serveru"
                        ),
                        showLogo = true,
                        onBackClick = { viewModel.navigateBack() },
                        onMoreClick = { viewModel.setShowScreenSwitcherSheet(true) },
                        onProfileClick = { viewModel.setShowScreenSwitcherSheet(true) }
                    )
                }
                else -> {
                    StackTopBar(
                        title = when (uiState.currentScreen) {
                            AppScreen.PLAYLIST_DETAIL -> uiState.detail?.kind?.let { uiState.strings.localizeKind(it) } ?: "Detail"
                            AppScreen.UPGRADE_STREAMING -> uiState.strings.navSettings
                            else -> uiState.strings.nowPlayingTitle
                        },
                        showLogo = true,
                        onBackClick = { viewModel.navigateBack() },
                        onMoreClick = { viewModel.setShowScreenSwitcherSheet(true) },
                        onProfileClick = { viewModel.setShowScreenSwitcherSheet(true) }
                    )
                }
            }

            // Main Content Area (direct rendering without Crossfade offscreen layer overhead or focus trapping on TV)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .focusGroup()
                    .focusRequester(contentFocusRequester)
            ) {
                when (val screen = uiState.currentScreen) {
                    AppScreen.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onFilterSelected = { viewModel.setHomeFilter(it) },
                                onTrackClick = { track ->
                                    viewModel.playTrack(
                                        track,
                                        openFullPlayer = true,
                                        context = uiState.homeQuickPicks,
                                        from = "Rýchly výber"
                                    )
                                },
                                onPlayAll = {
                                    viewModel.playAll(uiState.homeQuickPicks, shuffle = false, from = "Rýchly výber")
                                },
                                onTrackLikeToggle = { viewModel.toggleTrackLike(it) },
                                onAlbumClick = { viewModel.openCollection(it.id) },
                                onPlaylistClick = { viewModel.openCollection(it.id) },
                                onOpenEqualizer = { viewModel.navigateTo(AppScreen.EQUALIZER) },
                                onOpenExplore = { viewModel.navigateTo(AppScreen.EXPLORE) },
                                onOpenServerLogin = { viewModel.navigateTo(AppScreen.SERVER_LOGIN) },
                                onRetry = { viewModel.loadHome() },
                                onTrackMenu = { viewModel.setTrackMenuTarget(it) }
                            )
                        }
                        AppScreen.EXPLORE -> {
                            ExploreScreen(
                                uiState = uiState,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                onCategorySelected = { viewModel.setExploreCategory(it) },
                                onToggleAudiophileFilter = { viewModel.toggleAudiophileFilter(it) },
                                onResetAudiophileFilters = { viewModel.resetAudiophileFilters() },
                                onTrackClick = { track, list ->
                                    viewModel.playTrack(
                                        track,
                                        openFullPlayer = true,
                                        context = list,
                                        from = if (uiState.searchQuery.isBlank()) "Objavuj" else "Hľadanie: ${uiState.searchQuery}"
                                    )
                                },
                                onTrackLikeToggle = { viewModel.toggleTrackLike(it) },
                                onAlbumClick = { viewModel.openCollection(it.id) },
                                onArtistClick = { viewModel.openCollection(it.id) },
                                onPlaylistClick = { viewModel.openCollection(it.id) },
                                onGenreClick = { viewModel.openCollection("ge:" + it.name) },
                                onScanServerClick = { viewModel.triggerServerScan() },
                                onServerStatusClick = { viewModel.navigateTo(AppScreen.SERVER_LOGIN) },
                                onTrackMenu = { viewModel.setTrackMenuTarget(it) }
                            )
                        }
                        AppScreen.LIBRARY -> {
                            LibraryScreen(
                                uiState = uiState,
                                onFilterChipSelected = { viewModel.setLibraryFilterChip(it) },
                                onToggleGridView = { viewModel.toggleLibraryGridView() },
                                onOpenCollection = { viewModel.openCollection(it) },
                                onTrackClick = { track, list ->
                                    viewModel.playTrack(
                                        track,
                                        openFullPlayer = true,
                                        context = list,
                                        from = when (uiState.libraryFilterChip) {
                                            "Stiahnuté" -> "Stiahnuté skladby"
                                            "História" -> "História prehrávania"
                                            else -> "Obľúbené"
                                        }
                                    )
                                },
                                onOpenExplore = { viewModel.navigateTo(AppScreen.EXPLORE) },
                                onCreateNewPlaylist = { viewModel.createNewPlaylist(it) },
                                onPlayRandomMix = { viewModel.playRandomMix() },
                                onOpenServerLogin = { viewModel.navigateTo(AppScreen.SERVER_LOGIN) },
                                onRetry = { viewModel.loadLibrary() },
                                onPlayAll = { list, shuffle ->
                                    viewModel.playAll(
                                        list,
                                        shuffle = shuffle,
                                        from = if (uiState.libraryFilterChip == "História") "História prehrávania" else "Stiahnuté skladby"
                                    )
                                },
                                onOpenTrackMenu = { viewModel.setTrackMenuTarget(it) },
                                onClearDownloads = { viewModel.clearAllDownloads() },
                                onClearHistory = { viewModel.clearHistory() }
                            )
                        }
                        AppScreen.PLAYLIST_DETAIL -> {
                            PlaylistDetailScreen(
                                uiState = uiState,
                                onTrackClick = { track, list ->
                                    viewModel.playTrack(
                                        track,
                                        openFullPlayer = true,
                                        context = list,
                                        from = uiState.detail?.title.orEmpty()
                                    )
                                },
                                onPlayAll = { shuffle ->
                                    viewModel.playAll(
                                        uiState.detail?.tracks.orEmpty(),
                                        shuffle = shuffle,
                                        from = uiState.detail?.title.orEmpty()
                                    )
                                },
                                onTrackLikeToggle = { viewModel.toggleTrackLike(it) },
                                onOpenExplore = { viewModel.navigateTo(AppScreen.EXPLORE) },
                                onOpenStreamingSettings = { viewModel.navigateTo(AppScreen.UPGRADE_STREAMING) },
                                onOpenTrackMenu = { viewModel.setTrackMenuTarget(it) },
                                onAlbumClick = { viewModel.openCollection(it.id, fallbackName = it.title) },
                                onArtistClick = { viewModel.openArtistForTrack(it) }
                            )
                        }
                        AppScreen.NOW_PLAYING -> {
                            NowPlayingScreen(
                                uiState = uiState,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onPreviousClick = { viewModel.skipToPreviousTrack() },
                                onNextClick = { viewModel.skipToNextTrack() },
                                onToggleLike = { viewModel.toggleTrackLike(uiState.currentTrack.id) },
                                onToggleShuffle = { viewModel.toggleShuffle() },
                                onToggleRepeat = { viewModel.toggleRepeatOne() },
                                onScrubProgress = { viewModel.setPlaybackProgress(it) },
                                onTabSelected = { viewModel.setNowPlayingTab(it) },
                                onLyricLineClick = { viewModel.setActiveLyricIndex(it) },
                                onOpenEqualizer = { viewModel.navigateTo(AppScreen.EQUALIZER) },
                                onOpenArtistDetail = { viewModel.openArtistForTrack(uiState.currentTrack) },
                                onOpenAlbumDetail = { viewModel.openAlbumForTrack(uiState.currentTrack) },
                                onOpenTrackArtist = { viewModel.openArtistForTrack(it) },
                                onOpenStreamingSettings = { viewModel.navigateTo(AppScreen.UPGRADE_STREAMING) },
                                onQueueItemClick = { viewModel.playQueueIndex(it) },
                                onRelatedClick = { track ->
                                    viewModel.playTrack(
                                        track,
                                        context = uiState.relatedTracks,
                                        from = uiState.strings.t("Podobné skladby", "Similar Tracks", "Ähnliche Titel", "Podobné skladby")
                                    )
                                },
                                onOpenSleepTimer = { viewModel.setShowSleepTimerModal(true) },
                                onDownloadCurrentTrack = { viewModel.downloadTrack(uiState.currentTrack) },
                                onShareTrack = { track ->
                                    val shareBody = uiState.strings.t(
                                        sk = "Počúvam skladbu „${track.title}“ od ${track.artist} cez SoundWave!",
                                        en = "Listening to \"${track.title}\" by ${track.artist} on SoundWave!",
                                        de = "Ich höre „${track.title}“ von ${track.artist} über SoundWave!",
                                        cs = "Poslouchám skladbu „${track.title}“ od ${track.artist} přes SoundWave!"
                                    )
                                    val sendIntent = android.content.Intent().apply {
                                        action = android.content.Intent.ACTION_SEND
                                        putExtra(android.content.Intent.EXTRA_TEXT, shareBody)
                                        type = "text/plain"
                                    }
                                    runCatching {
                                        context.startActivity(
                                            android.content.Intent.createChooser(
                                                sendIntent,
                                                uiState.strings.t("Zdieľať skladbu", "Share track", "Titel teilen", "Sdílet skladbu")
                                            )
                                        )
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            uiState.strings.t(
                                                "Na tomto zariadení nie je dostupná aplikácia na zdieľanie.",
                                                "No sharing app available on this device.",
                                                "Auf diesem Gerät ist keine App zum Teilen verfügbar.",
                                                "Na tomto zařízení není dostupná aplikace pro sdílení."
                                            ),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onOpenTrackMenu = { viewModel.setTrackMenuTarget(it) },
                                onRemoveFromQueue = { viewModel.removeFromQueue(it) },
                                onClearUpcomingQueue = { viewModel.clearUpcomingQueue() },
                                onSelectTvVisualizerMode = { viewModel.setTvVisualizerMode(it) }
                            )
                        }
                        AppScreen.EQUALIZER -> {
                            EqualizerScreen(
                                uiState = uiState,
                                onPreampChange = { viewModel.setPreampDb(it) },
                                onBandChange = { idx, db -> viewModel.setEqBand(idx, db) },
                                onResetFlat = { viewModel.resetEqFlat() },
                                onInvertBands = { viewModel.invertEqBands() },
                                onSelectPreset = { viewModel.selectEqPreset(it) },
                                onToggleAutoGain = { viewModel.toggleAutoGain(it) },
                                onToggleMaster = { viewModel.toggleEqMaster(it) }
                            )
                        }
                        AppScreen.UPGRADE_STREAMING -> {
                            StreamingSettingsScreen(
                                uiState = uiState,
                                onOpenServerLogin = { viewModel.navigateTo(AppScreen.SERVER_LOGIN) },
                                onToggleCellularTranscoding = { viewModel.toggleCellularTranscoding() },
                                onSelectOpusBitrate = { viewModel.setOpusBitrateTarget(it) },
                                onSelectBackendCodec = { viewModel.setBackendCodec(it) },
                                onCycleSampleRate = { viewModel.cycleMaxSampleRate() },
                                onToggleHardwareAccel = { viewModel.toggleHardwareAccelVaapi() },
                                onToggleBitPerfect = { viewModel.toggleBitPerfectExclusive() },
                                onToggleReplayGain = { viewModel.toggleReplayGain() },
                                onSelectReplayGainMode = { viewModel.setReplayGainMode(it) },
                                onReplayGainPreampChange = { viewModel.setReplayGainPreamp(it) },
                                onToggleGapless = { viewModel.toggleGapless() },
                                onCrossfadeChange = { viewModel.setCrossfadeSeconds(it) },
                                onClearCache = { viewModel.clearStreamCache() },
                                onRunDiagnostics = { viewModel.runTranscodingDiagnostics() },
                                onClearDownloads = { viewModel.clearAllDownloads() },
                                onThemeModeChange = { viewModel.setThemeMode(it) },
                                onLanguageChange = { viewModel.setAppLanguage(it) },
                                onToggleSimpleMode = { viewModel.toggleSimpleMode() },
                                onOpenEqualizer = { viewModel.navigateTo(AppScreen.EQUALIZER) },
                                onOpenGuide = { viewModel.showOnboardingGuide() },
                                onSelectQualityPreset = { codec, bitrate -> viewModel.selectQualityPreset(codec, bitrate) },
                                onTogglePrefetchNextTracks = { viewModel.togglePrefetchNextTracks() }
                            )
                        }
                        AppScreen.SERVER_LOGIN -> {
                            ServerLoginScreen(
                                uiState = uiState,
                                onServerUrlChange = { viewModel.setServerUrl(it) },
                                onUsernameChange = { viewModel.setUsername(it) },
                                onPasswordChange = { viewModel.setPassword(it) },
                                onTogglePasswordVisibility = { viewModel.togglePasswordVisibility() },
                                onToggleTokenHint = { viewModel.toggleTokenHint() },
                                onToggleAdvancedAccordion = { viewModel.toggleAdvancedAudioAccordion() },
                                onToggleOfflineCache = { viewModel.toggleLoginOfflineCache() },
                                onTogglePreferFlac = { viewModel.toggleLoginPreferFlac() },
                                onCycleTranscodeOption = { viewModel.cycleLoginTranscodeOption() },
                                onConnectServer = { viewModel.connectToServer() },
                                onFillDemoServer = { viewModel.fillDemoServerData() },
                                onLogout = { viewModel.logout() },
                                onThemeModeChange = { viewModel.setThemeMode(it) },
                                onLanguageChange = { viewModel.setAppLanguage(it) }
                            )
                        }
                    }
            }
        }

        // Persistent Bottom Dock Area (Mini-Player + Optional Bottom Navigation Bar)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            if (hasTrack &&
                !uiState.isMiniPlayerDismissed &&
                uiState.currentScreen != AppScreen.NOW_PLAYING &&
                uiState.currentScreen != AppScreen.SERVER_LOGIN
            ) {
                val track = uiState.currentTrack
                val subtitle = formatTrackSubtitle(track.artist, track.album, track.title)

                GlassMiniPlayerDock(
                    track = track,
                    isPlaying = uiState.isPlaying,
                    progress = uiState.playbackProgress,
                    isLiked = track.id in uiState.likedTrackIds,
                    subtitleVariant = subtitle,
                    badgeText = track.badge,
                    showSkipPrevious = uiState.currentScreen == AppScreen.EQUALIZER,
                    showCastButton = false,
                    showAirPodsSubtitle = false,
                    onDockClick = { viewModel.navigateTo(AppScreen.NOW_PLAYING) },
                    onLikeClick = { viewModel.toggleTrackLike(track.id) },
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.skipToNextTrack() },
                    onPreviousClick = { viewModel.skipToPreviousTrack() },
                    onCastClick = { viewModel.navigateTo(AppScreen.UPGRADE_STREAMING) },
                    onOpenArtistClick = { viewModel.openArtistForTrack(track) },
                    onDismiss = { viewModel.dismissMiniPlayer() },
                    modifier = if (!isMainTabScreen) {
                        Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    } else {
                        Modifier
                    }
                )
            }

            if (isMainTabScreen) {
                SoundWaveBottomNavBar(
                    currentScreen = uiState.currentScreen,
                    strings = uiState.strings,
                    onTabSelected = { viewModel.navigateTo(it) }
                )
            }
        }

        // Quick Screen Switcher Sheet
        if (uiState.showScreenSwitcherSheet) {
            QuickScreenSwitcherModal(
                currentScreen = uiState.currentScreen,
                onSelectScreen = { screen ->
                    viewModel.navigateTo(screen)
                },
                onDismiss = { viewModel.setShowScreenSwitcherSheet(false) },
                onLogout = if (uiState.isLoggedIn) {
                    {
                        viewModel.setShowScreenSwitcherSheet(false)
                        viewModel.logout()
                    }
                } else null,
                onOpenGuide = { viewModel.showOnboardingGuide() },
                currentThemeMode = uiState.themeMode,
                currentLanguage = uiState.appLanguage,
                onThemeModeChange = { viewModel.setThemeMode(it) },
                onLanguageChange = { viewModel.setAppLanguage(it) }
            )
        }

        // Sleep Timer Sheet
        if (uiState.showSleepTimerModal) {
            SleepTimerBottomSheet(
                currentOption = uiState.sleepTimerOption,
                remainingSeconds = uiState.sleepTimerRemainingSec,
                onDismiss = { viewModel.setShowSleepTimerModal(false) },
                onSelectOption = { viewModel.setSleepTimer(it) }
            )
        }

        // Track Actions Sheet
        uiState.trackMenuTarget?.let { track ->
            val isDownloaded = track.id in uiState.downloadedTrackIds
            val isDownloading = track.id in uiState.downloadingTrackIds
            val isLiked = track.id in uiState.likedTrackIds
            TrackActionsBottomSheet(
                track = track,
                isDownloaded = isDownloaded,
                isDownloading = isDownloading,
                isLiked = isLiked,
                onDismiss = { viewModel.setTrackMenuTarget(null) },
                onPlayNow = { viewModel.playTrack(track, openFullPlayer = true) },
                onPlayNext = { viewModel.playNext(track) },
                onAddToQueue = { viewModel.addToQueue(track) },
                onDownload = { viewModel.downloadTrack(track) },
                onDeleteDownload = { viewModel.deleteDownloadedTrack(track.id) },
                onToggleLike = { viewModel.toggleTrackLike(track.id) },
                onShare = {
                    val s = uiState.strings
                    val sendIntent = android.content.Intent().apply {
                        action = android.content.Intent.ACTION_SEND
                        putExtra(
                            android.content.Intent.EXTRA_TEXT,
                            s.t(
                                "Počúvam skladbu „${track.title}“ od ${track.artist} cez SoundWave!",
                                "Listening to \"${track.title}\" by ${track.artist} on SoundWave!",
                                "Ich höre „${track.title}“ von ${track.artist} auf SoundWave!",
                                "Poslouchám skladbu „${track.title}“ od ${track.artist} přes SoundWave!"
                            )
                        )
                        type = "text/plain"
                    }
                    runCatching {
                        context.startActivity(
                            android.content.Intent.createChooser(
                                sendIntent,
                                s.t("Zdieľať skladbu", "Share song", "Titel teilen", "Sdílet skladbu")
                            )
                        )
                    }.onFailure {
                        Toast.makeText(
                            context,
                            s.t(
                                "Na tomto zariadení nie je dostupná aplikácia na zdieľanie.",
                                "No sharing app is available on this device.",
                                "Auf diesem Gerät ist keine App zum Teilen verfügbar.",
                                "Na tomto zařízení není dostupná aplikace pro sdílení."
                            ),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onOpenArtist = { viewModel.openArtistForTrack(track) },
                onOpenAlbum = { viewModel.openAlbumForTrack(track) }
            )
        }

        // First-Run Interactive Guide & Manual (Server vs. Demo)
        if (uiState.showOnboarding) {
            OnboardingGuideDialog(
                onDismiss = { viewModel.dismissOnboarding() },
                onStartDemo = { viewModel.startDemoFromOnboarding() },
                onConnectOwnServer = { viewModel.openServerLoginFromOnboarding() }
            )
        }
    }
}
