package com.example.playback

import android.app.ActivityManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes as PlatformAudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.data.OfflineManager
import com.example.data.SettingsStore
import com.example.data.SleepTimerOption
import com.example.data.SubsonicApi
import com.example.data.TrackItem
import com.example.isTelevision
import com.example.widget.SoundWaveWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors

data class SleepTimerState(
    val option: SleepTimerOption = SleepTimerOption.OFF,
    val remainingSec: Int = 0,
    val expiredMessage: String? = null
)

/**
 * Shared sleep timer controller driven by [PlaybackService] so timers survive Activity
 * destruction and reliably pause playback even when the UI is swiped away.
 */
object SleepTimerCoordinator {
    private val _state = MutableStateFlow(SleepTimerState())
    val state: StateFlow<SleepTimerState> = _state.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var remainingSec = 0
    private var onExpirePause: (() -> Unit)? = null

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (_state.value.option == SleepTimerOption.OFF ||
                _state.value.option == SleepTimerOption.END_OF_TRACK
            ) {
                return
            }
            if (remainingSec > 1) {
                remainingSec--
                _state.value = _state.value.copy(remainingSec = remainingSec)
                handler.postDelayed(this, 1000L)
            } else {
                remainingSec = 0
                onExpirePause?.invoke()
                _state.value = SleepTimerState(
                    option = SleepTimerOption.OFF,
                    remainingSec = 0,
                    expiredMessage = "Časovač spánku: Čas vypršal, prehrávanie bolo pozastavené."
                )
            }
        }
    }

    internal fun attachPauseCallback(pauseFn: (() -> Unit)?) {
        onExpirePause = pauseFn
    }

    fun setTimer(option: SleepTimerOption) {
        handler.removeCallbacks(tickRunnable)
        when (option) {
            SleepTimerOption.OFF -> {
                remainingSec = 0
                _state.value = SleepTimerState(SleepTimerOption.OFF, 0, null)
            }
            SleepTimerOption.END_OF_TRACK -> {
                remainingSec = -1
                _state.value = SleepTimerState(SleepTimerOption.END_OF_TRACK, -1, null)
            }
            else -> {
                remainingSec = option.minutes * 60
                _state.value = SleepTimerState(option, remainingSec, null)
                handler.postDelayed(tickRunnable, 1000L)
            }
        }
    }

    internal fun handleAutoTrackTransition(): Boolean {
        if (_state.value.option == SleepTimerOption.END_OF_TRACK) {
            onExpirePause?.invoke()
            _state.value = SleepTimerState(
                option = SleepTimerOption.OFF,
                remainingSec = 0,
                expiredMessage = "Časovač spánku: Prehrávanie bolo pozastavené po skončení skladby."
            )
            return true
        }
        return false
    }

    fun consumeExpiredMessage() {
        if (_state.value.expiredMessage != null) {
            _state.value = _state.value.copy(expiredMessage = null)
        }
    }

    internal fun clearCallbacksOnDestroy() {
        onExpirePause = null
        handler.removeCallbacks(tickRunnable)
    }
}

/**
 * Background playback service owning ExoPlayer and MediaSession (v34.0):
 * 1. Taps decoded PCM audio via [MeteringAudioProcessor] -> [AudioMeterBus] for real analog VU metering.
 * 2. Deep in-memory lookahead buffer (up to 6 min / 96 MB on mobile) + [TrackPrefetchManager]
 *    ahead-of-time full-track disk caching into 512 MB [SimpleCache] so car dead zones never cut out.
 * 3. Tunnel-proof network recovery (stays armed indefinitely while offline, evicts stale sockets on
 *    4G/5G/Wi-Fi handovers, and watches silent TCP buffering stalls).
 * 4. Manages [AudioEffectsManager] (10-band DynamicsProcessing EQ + Limiter on API 28+).
 */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    private var audioManager: AudioManager? = null
    private var connectivityManager: ConnectivityManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var hasAudioFocus: Boolean = false
    private var resumeOnFocusGain: Boolean = false
    private var isTvOrLowRam: Boolean = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()

    private var pendingNetworkRecovery: Boolean = false
    private var networkRecoveryAttempts: Int = 0
    private var stallReconnects: Int = 0
    private var lastStallBufferedPosMs: Long = 0L

    private val networkRetryRunnable = Runnable {
        attemptNetworkRecovery("delayed_retry")
    }

    private val bufferingWatchdogRunnable = Runnable {
        checkBufferingStall()
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            ioExecutor.execute { MediaCacheManager.evictIdleConnections() }
            networkRecoveryAttempts = 0
            stallReconnects = 0
            mainHandler.post {
                if (pendingNetworkRecovery) {
                    attemptNetworkRecovery("network_available")
                }
                scheduleUpcomingPrefetch(forceRestart = true)
            }
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) &&
                pendingNetworkRecovery
            ) {
                ioExecutor.execute { MediaCacheManager.evictIdleConnections() }
                mainHandler.post {
                    attemptNetworkRecovery("network_validated")
                }
            }
        }

        override fun onLost(network: Network) {
            ioExecutor.execute { MediaCacheManager.evictIdleConnections() }
        }
    }

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasAudioFocus = false
                resumeOnFocusGain = false
                cancelNetworkRecovery()
                cancelBufferingWatchdog()
                if (::player.isInitialized && player.isPlaying) {
                    player.pause()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                hasAudioFocus = false
                if (::player.isInitialized) {
                    resumeOnFocusGain = player.isPlaying || player.playWhenReady
                    if (player.isPlaying) {
                        player.pause()
                    }
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                if (::player.isInitialized) {
                    val ducked = (AudioEffectsManager.computePlayerVolume() * 0.35f).coerceIn(0.1f, 1.0f)
                    player.volume = ducked
                }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasAudioFocus = true
                if (::player.isInitialized) {
                    applyPlayerVolume()
                    if (resumeOnFocusGain) {
                        resumeOnFocusGain = false
                        player.play()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        registerNetworkMonitor()

        val isTv = isTelevision(this)
        AudioEffectsManager.setTvOutput(isTv)
        val isLowRam = (getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
        isTvOrLowRam = isTv || isLowRam

        val maxBufMs = if (isTvOrLowRam) 60_000 else 360_000
        val minBufMs = if (isTvOrLowRam) 20_000 else 60_000
        val targetBytes = if (isTvOrLowRam) 24 * 1024 * 1024 else 96 * 1024 * 1024
        val rebufferMs = if (isTvOrLowRam) 3_500 else 3_000

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ minBufMs,
                /* maxBufferMs = */ maxBufMs,
                /* bufferForPlaybackMs = */ 1_500,
                /* bufferForPlaybackAfterRebufferMs = */ rebufferMs
            )
            .setTargetBufferBytes(targetBytes)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val retryPolicy = object : DefaultLoadErrorHandlingPolicy(8) {
            override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                val backoff = ((loadErrorInfo.errorCount - 1).coerceAtLeast(0) * 1000L).coerceIn(800L, 5_000L)
                return if (loadErrorInfo.errorCount <= 8) backoff else C.TIME_UNSET
            }
        }

        val mediaSourceFactory = DefaultMediaSourceFactory(MediaCacheManager.buildDataSourceFactory(this))
            .setLoadErrorHandlingPolicy(retryPolicy)

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                // Force 16-bit integer PCM output on Android TV so HDMI/ARC/SPDIF audio HALs never drop float streams
                val safeFloatOutput = if (isTv) false else enableFloatOutput
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessors(arrayOf(MeteringAudioProcessor()))
                    .setEnableFloatOutput(safeFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .build()
            }
        }

        player = ExoPlayer.Builder(this)
            .setRenderersFactory(renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ false
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        val settings = SettingsStore(this)
        TrackPrefetchManager.enabled = settings.getBoolean(SettingsStore.KEY_PREFETCH_NEXT_TRACKS, true)

        applyPlayerVolume()
        AudioEffectsManager.setPlayerVolumeListener { _ ->
            mainHandler.post {
                if (::player.isInitialized) {
                    applyPlayerVolume()
                }
            }
        }

        SleepTimerCoordinator.attachPauseCallback {
            if (::player.isInitialized && (player.isPlaying || player.playWhenReady)) {
                player.pause()
            }
        }

        try {
            AudioEffectsManager.attachAudioSession(player.audioSessionId)
        } catch (_: Throwable) {}

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                try {
                    AudioEffectsManager.attachAudioSession(audioSessionId)
                    applyPlayerVolume()
                } catch (_: Throwable) {}
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (playWhenReady) {
                    ensureAudioFocus()
                    applyPlayerVolume()
                    AudioEffectsManager.onPlaybackResumed()
                    if (player.playbackState == Player.STATE_BUFFERING) {
                        TrackPrefetchManager.cancelAll()
                        armBufferingWatchdog()
                    } else if (player.playbackState == Player.STATE_READY) {
                        scheduleUpcomingPrefetch()
                    }
                } else {
                    cancelNetworkRecovery()
                    cancelBufferingWatchdog()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        cancelNetworkRecovery()
                        cancelBufferingWatchdog()
                        stallReconnects = 0
                        applyPlayerVolume()
                        scheduleUpcomingPrefetch()
                    }
                    Player.STATE_BUFFERING -> {
                        // Give 100% of network bandwidth to the currently playing track while it buffers
                        TrackPrefetchManager.cancelAll()
                        if (player.playWhenReady) {
                            armBufferingWatchdog()
                        } else {
                            cancelBufferingWatchdog()
                        }
                    }
                    Player.STATE_ENDED, Player.STATE_IDLE -> {
                        cancelBufferingWatchdog()
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    ensureAudioFocus()
                    applyPlayerVolume()
                } else {
                    AudioMeterBus.resetLevels()
                }
                notifyWidgetUpdate()
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    SleepTimerCoordinator.handleAutoTrackTransition()
                }
                stallReconnects = 0
                syncReplayGainFromMediaItem(mediaItem)
                applyPlayerVolume()
                notifyWidgetUpdate()
                if (player.playbackState == Player.STATE_READY) {
                    scheduleUpcomingPrefetch()
                } else {
                    TrackPrefetchManager.cancelAll()
                }
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                if (player.playbackState == Player.STATE_READY) {
                    scheduleUpcomingPrefetch()
                }
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                if (player.playbackState == Player.STATE_READY) {
                    scheduleUpcomingPrefetch(forceRestart = true)
                }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                if (player.playbackState == Player.STATE_READY) {
                    scheduleUpcomingPrefetch(forceRestart = true)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                cancelBufferingWatchdog()
                if (!isRecoverableNetworkError(error) || !player.playWhenReady) {
                    cancelNetworkRecovery()
                    return
                }
                pendingNetworkRecovery = true
                if (!hasInternet()) {
                    // Offline tunnel / dead zone: stay armed indefinitely for networkCallback.onAvailable()
                    mainHandler.removeCallbacks(networkRetryRunnable)
                    mainHandler.postDelayed(networkRetryRunnable, OFFLINE_RECHECK_MS)
                } else if (networkRecoveryAttempts < MAX_ONLINE_RECOVERY_ATTEMPTS) {
                    networkRecoveryAttempts++
                    ioExecutor.execute { MediaCacheManager.evictIdleConnections() }
                    val delayMs = (2000L * networkRecoveryAttempts).coerceAtMost(12_000L)
                    mainHandler.removeCallbacks(networkRetryRunnable)
                    mainHandler.postDelayed(networkRetryRunnable, delayMs)
                } else {
                    cancelNetworkRecovery()
                }
            }
        })

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(openAppIntent)
            .build()
    }

    private fun scheduleUpcomingPrefetch(forceRestart: Boolean = false) {
        if (!::player.isInitialized ||
            player.mediaItemCount <= 1 ||
            player.playbackState != Player.STATE_READY
        ) {
            return
        }
        val timeline = player.currentTimeline
        if (timeline.isEmpty) return
        val currentIdx = player.currentMediaItemIndex
        if (currentIdx !in 0 until player.mediaItemCount) return

        val currentKey = player.currentMediaItem?.localConfiguration?.customCacheKey
        val lookaheadCount = if (isTvOrLowRam) 1 else 2
        val targets = ArrayList<PrefetchTarget>(lookaheadCount)
        val visited = HashSet<Int>(lookaheadCount + 1).apply { add(currentIdx) }

        var cursor = currentIdx
        repeat(lookaheadCount) {
            val nextIdx = timeline.getNextWindowIndex(cursor, player.repeatMode, player.shuffleModeEnabled)
            if (nextIdx == C.INDEX_UNSET || !visited.add(nextIdx)) return@repeat
            val item = player.getMediaItemAt(nextIdx)
            val cfg = item.localConfiguration
            val uri = cfg?.uri
            val key = cfg?.customCacheKey ?: "track_${item.mediaId}"
            if (uri != null && key != currentKey) {
                targets += PrefetchTarget(uri = uri, cacheKey = key)
            }
            cursor = nextIdx
        }

        TrackPrefetchManager.schedulePrefetch(this, targets, forceRestart = forceRestart)
    }

    private fun armBufferingWatchdog() {
        if (!::player.isInitialized || !player.playWhenReady) return
        lastStallBufferedPosMs = player.bufferedPosition
        mainHandler.removeCallbacks(bufferingWatchdogRunnable)
        mainHandler.postDelayed(bufferingWatchdogRunnable, BUFFER_STALL_TIMEOUT_MS)
    }

    private fun cancelBufferingWatchdog() {
        mainHandler.removeCallbacks(bufferingWatchdogRunnable)
    }

    private fun checkBufferingStall() {
        if (!::player.isInitialized ||
            player.playbackState != Player.STATE_BUFFERING ||
            !player.playWhenReady ||
            player.mediaItemCount == 0
        ) {
            return
        }
        val currentKey = player.currentMediaItem?.localConfiguration?.customCacheKey.orEmpty()
        if (currentKey.isNotBlank() && MediaCacheManager.isFullyCached(this, currentKey)) {
            return
        }
        val currentBuffered = player.bufferedPosition
        val madeProgress = currentBuffered > lastStallBufferedPosMs + 500L
        if (!madeProgress && hasInternet() && stallReconnects < MAX_STALL_RECONNECTS) {
            stallReconnects++
            ioExecutor.execute { MediaCacheManager.evictIdleConnections() }
            val idx = player.currentMediaItemIndex.coerceIn(0, player.mediaItemCount - 1)
            val pos = player.currentPosition.coerceAtLeast(0L)
            player.seekTo(idx, pos)
            player.prepare()
            player.play()
        } else if (player.playbackState == Player.STATE_BUFFERING && player.playWhenReady) {
            armBufferingWatchdog()
        }
    }

    private fun hasInternet(): Boolean {
        val cm = connectivityManager ?: return false
        return try {
            val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Throwable) {
            false
        }
    }

    private fun isRecoverableNetworkError(error: PlaybackException): Boolean {
        val cause = error.cause
        if (cause is HttpDataSource.InvalidResponseCodeException) {
            val code = cause.responseCode
            if (code in 500..599 || code == 408 || code == 429) return true
        }
        return when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
            PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE,
            PlaybackException.ERROR_CODE_TIMEOUT -> true
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> {
                val code = (cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode ?: 0
                code in 500..599 || code == 408 || code == 429
            }
            else -> cause is IOException || error.errorCodeName.contains("NETWORK", ignoreCase = true)
        }
    }

    private fun attemptNetworkRecovery(@Suppress("UNUSED_PARAMETER") source: String) {
        if (!::player.isInitialized || !pendingNetworkRecovery) return
        if (!player.playWhenReady || player.mediaItemCount == 0) {
            cancelNetworkRecovery()
            return
        }
        if (!hasInternet()) {
            // Still inside tunnel/dead zone: stay armed and recheck gently
            mainHandler.removeCallbacks(networkRetryRunnable)
            mainHandler.postDelayed(networkRetryRunnable, OFFLINE_RECHECK_MS)
            return
        }
        val idx = player.currentMediaItemIndex.coerceIn(0, player.mediaItemCount - 1)
        val pos = player.currentPosition.coerceAtLeast(0L)
        ensureAudioFocus()
        player.seekTo(idx, pos)
        player.prepare()
        player.play()
    }

    private fun cancelNetworkRecovery() {
        pendingNetworkRecovery = false
        networkRecoveryAttempts = 0
        mainHandler.removeCallbacks(networkRetryRunnable)
    }

    private fun registerNetworkMonitor() {
        val cm = connectivityManager ?: return
        try {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, networkCallback)
        } catch (_: Throwable) {}
    }

    private fun syncReplayGainFromMediaItem(mediaItem: MediaItem?) {
        val extras = mediaItem?.mediaMetadata?.extras
        val trackDb = if (extras != null && extras.containsKey("rgTrack")) extras.getFloat("rgTrack") else null
        val albumDb = if (extras != null && extras.containsKey("rgAlbum")) extras.getFloat("rgAlbum") else null
        AudioEffectsManager.setActiveTrackReplayGain(trackDb, albumDb)
    }

    private fun applyPlayerVolume() {
        if (!::player.isInitialized) return
        val targetVol = AudioEffectsManager.computePlayerVolume().coerceIn(0.1f, 1.0f)
        if (kotlin.math.abs(player.volume - targetVol) > 0.001f) {
            player.volume = targetVol
        }
    }

    private fun ensureAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        PlatformAudioAttributes.Builder()
                            .setUsage(PlatformAudioAttributes.USAGE_MEDIA)
                            .setContentType(PlatformAudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    // False allows AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK callback to reach our listener
                    .setWillPauseWhenDucked(false)
                    .setOnAudioFocusChangeListener(audioFocusListener, mainHandler)
                    .build()
                    .also { focusRequest = it }

                val res = am.requestAudioFocus(req)
                hasAudioFocus = (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            } else {
                @Suppress("DEPRECATION")
                val res = am.requestAudioFocus(
                    audioFocusListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
                hasAudioFocus = (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            }
        } catch (_: Throwable) {}
    }

    private fun abandonSmartAudioFocus() {
        val am = audioManager ?: return
        hasAudioFocus = false
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
                focusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(audioFocusListener)
            }
        } catch (_: Throwable) {}
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action != null && ::player.isInitialized) {
            when (action) {
                SoundWaveWidgetProvider.ACTION_PLAY_PAUSE -> {
                    if (player.isPlaying) {
                        player.pause()
                    } else {
                        if (player.mediaItemCount == 0) {
                            restoreSavedQueueIntoPlayer()
                        }
                        if (player.mediaItemCount > 0) {
                            ensureAudioFocus()
                            if (player.playbackState == Player.STATE_IDLE) {
                                player.prepare()
                            }
                            player.play()
                        } else {
                            stopSelf(startId)
                        }
                    }
                    notifyWidgetUpdate()
                }
                SoundWaveWidgetProvider.ACTION_PREV -> {
                    if (player.mediaItemCount == 0) {
                        restoreSavedQueueIntoPlayer()
                    }
                    if (player.mediaItemCount > 0) {
                        ensureAudioFocus()
                        if (player.hasPreviousMediaItem()) {
                            player.seekToPreviousMediaItem()
                        } else {
                            player.seekTo(0L)
                        }
                        if (!player.isPlaying) {
                            if (player.playbackState == Player.STATE_IDLE) player.prepare()
                            player.play()
                        }
                        notifyWidgetUpdate()
                    } else {
                        stopSelf(startId)
                    }
                }
                SoundWaveWidgetProvider.ACTION_NEXT -> {
                    if (player.mediaItemCount == 0) {
                        restoreSavedQueueIntoPlayer()
                    }
                    if (player.mediaItemCount > 0) {
                        ensureAudioFocus()
                        if (player.hasNextMediaItem()) {
                            player.seekToNextMediaItem()
                        }
                        if (!player.isPlaying) {
                            if (player.playbackState == Player.STATE_IDLE) player.prepare()
                            player.play()
                        }
                        notifyWidgetUpdate()
                    } else {
                        stopSelf(startId)
                    }
                }
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    /** Restores last persisted track/queue cleanly when the widget wakes PlaybackService after cold boot. */
    private fun restoreSavedQueueIntoPlayer() {
        val settings = SettingsStore(this)
        val creds = settings.loadCredentials()
        val offline = OfflineManager(this)
        val lastTrack = settings.loadLastTrack() ?: return
        val lastQueue = settings.loadLastQueue().ifEmpty { listOf(lastTrack) }
        val lastIdx = settings.loadLastQueueIndex().coerceIn(0, lastQueue.lastIndex)
        val lastPos = settings.loadLastPositionMs().coerceAtLeast(0L)

        val api = creds?.let { SubsonicApi(it.url, it.username, it.token, it.salt) }
        val backendCodec = settings.getString(SettingsStore.KEY_BACKEND_CODEC, "FLAC Stream")
        val opusRate = settings.getString(SettingsStore.KEY_OPUS_BITRATE, "320k")
        val rate = when (opusRate) {
            "64k" -> 64
            "128k" -> 128
            "192k" -> 192
            "256k" -> 256
            else -> 320
        }
        val format: String? = when (backendCodec) {
            "MP3 (LAME)" -> "mp3"
            "Opus (libopus)" -> "opus"
            "Ogg Vorbis" -> "ogg"
            else -> "raw"
        }
        val bitRate: Int? = if (format == "raw") null else if (format == "mp3") minOf(rate, 320) else rate

        val items = lastQueue.mapNotNull { t ->
            val localPath = offline.getLocalFileUri(t.id)
            val uri = when {
                localPath != null -> Uri.fromFile(File(localPath))
                api != null -> Uri.parse(api.streamUrl(t.id, format, bitRate))
                else -> null
            } ?: return@mapNotNull null

            val extras = Bundle().apply {
                putString("badge", t.badge)
                putString("techLine", t.techLine)
                putString("albumId", t.albumId)
                putString("artistId", t.artistId)
                putString("coverArtId", t.coverArtId)
                putString("suffix", t.suffix)
                putInt("durationSec", t.durationSec)
                putBoolean("hiRes", t.isHiResBadgeCyan)
                if (t.replayGainTrackDb != null) putFloat("rgTrack", t.replayGainTrackDb)
                if (t.replayGainAlbumDb != null) putFloat("rgAlbum", t.replayGainAlbumDb)
            }
            val coverUrl = api?.resolveCoverUrl(t.coverArtId, t.imageUrl, 360) ?: t.imageUrl
            val metadata = MediaMetadata.Builder()
                .setTitle(t.title)
                .setArtist(t.artist)
                .setAlbumTitle(t.album)
                .setArtworkUri(if (coverUrl.isBlank()) null else Uri.parse(coverUrl))
                .setExtras(extras)
                .build()

            val builder = MediaItem.Builder()
                .setMediaId(t.id)
                .setUri(uri)
                .setMediaMetadata(metadata)
            if (localPath == null) {
                builder.setCustomCacheKey(MediaCacheManager.buildTrackCacheKey(t.id, format, bitRate))
            }
            builder.build()
        }

        if (items.isNotEmpty()) {
            player.setMediaItems(items, lastIdx.coerceIn(0, items.lastIndex), lastPos)
        }
    }

    private fun notifyWidgetUpdate() {
        val currentMedia = player.currentMediaItem
        val title = currentMedia?.mediaMetadata?.title?.toString() ?: "SoundWave"
        val artist = currentMedia?.mediaMetadata?.artist?.toString() ?: "Navidrome Hi-Fi"
        SoundWaveWidgetProvider.updateWidgetState(this, title, artist, player.isPlaying)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = mediaSession?.player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        cancelNetworkRecovery()
        cancelBufferingWatchdog()
        TrackPrefetchManager.cancelAll()
        AudioMeterBus.resetLevels()
        try {
            connectivityManager?.unregisterNetworkCallback(networkCallback)
        } catch (_: Throwable) {}
        ioExecutor.shutdownNow()
        SleepTimerCoordinator.clearCallbacksOnDestroy()
        AudioEffectsManager.setPlayerVolumeListener(null)
        abandonSmartAudioFocus()
        AudioEffectsManager.releaseEffects()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    companion object {
        private const val MAX_ONLINE_RECOVERY_ATTEMPTS = 10
        private const val OFFLINE_RECHECK_MS = 15_000L
        private const val BUFFER_STALL_TIMEOUT_MS = 18_000L
        private const val MAX_STALL_RECONNECTS = 4
    }
}
