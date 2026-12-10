package com.example.playback

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.CacheWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PrefetchTarget(
    val uri: Uri,
    val cacheKey: String
)

data class PrefetchStatus(
    val cachedAheadCount: Int = 0,
    val isPrefetching: Boolean = false
)

/**
 * Proactively downloads upcoming queue tracks into Media3's [SimpleCache] via [CacheWriter]
 * while network signal is strong, so car trips through dead zones or tunnels continue playing
 * seamlessly without audio dropouts.
 */
@OptIn(UnstableApi::class, ExperimentalCoroutinesApi::class)
object TrackPrefetchManager {

    private val prefetchDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + prefetchDispatcher)

    private val _status = MutableStateFlow(PrefetchStatus())
    val status: StateFlow<PrefetchStatus> = _status.asStateFlow()

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var prefetchJob: Job? = null

    @Volatile
    private var activeWriter: CacheWriter? = null

    @Volatile
    private var lastSignature: String = ""

    fun schedulePrefetch(context: Context, targets: List<PrefetchTarget>, forceRestart: Boolean = false) {
        val appCtx = context.applicationContext
        val cleanTargets = targets
            .filter { target ->
                val scheme = target.uri.scheme.orEmpty().lowercase()
                (scheme == "http" || scheme == "https") && target.cacheKey.isNotBlank()
            }
            .distinctBy { it.cacheKey }

        if (!enabled || cleanTargets.isEmpty()) {
            cancelAll()
            return
        }

        val signature = cleanTargets.joinToString("|") { "${it.cacheKey}@${it.uri}" }
        val activeJob = prefetchJob
        if (!forceRestart && signature == lastSignature && activeJob?.isActive == true) {
            return
        }
        lastSignature = signature

        activeWriter?.cancel()
        prefetchJob?.cancel()

        prefetchJob = scope.launch {
            var cachedCount = cleanTargets.count { MediaCacheManager.isFullyCached(appCtx, it.cacheKey) }
            val needsWork = cleanTargets.any { !MediaCacheManager.isFullyCached(appCtx, it.cacheKey) }
            _status.value = PrefetchStatus(cachedAheadCount = cachedCount, isPrefetching = needsWork)
            if (!needsWork) return@launch

            val scratchBuffer = ByteArray(64 * 1024)
            var currentCount = 0
            for (target in cleanTargets) {
                if (!isActive || !enabled) break
                if (MediaCacheManager.isFullyCached(appCtx, target.cacheKey)) {
                    currentCount++
                    _status.value = PrefetchStatus(cachedAheadCount = maxOf(cachedCount, currentCount), isPrefetching = true)
                    continue
                }

                var completed = false
                val dataSource = MediaCacheManager.buildPrefetchCacheDataSource(appCtx)
                val dataSpec = DataSpec.Builder()
                    .setUri(target.uri)
                    .setKey(target.cacheKey)
                    .build()
                val writer = CacheWriter(dataSource, dataSpec, scratchBuffer, null)
                synchronized(this@TrackPrefetchManager) {
                    if (!isActive || !enabled || lastSignature != signature) {
                        writer.cancel()
                        return@launch
                    }
                    activeWriter = writer
                }
                try {
                    writer.cache()
                    completed = true
                } catch (ce: CancellationException) {
                    writer.cancel()
                    throw ce
                } catch (_: Throwable) {
                    // Transient error on one track: continue trying next target unless cancelled
                    if (!isActive || !enabled) break
                    continue
                } finally {
                    synchronized(this@TrackPrefetchManager) {
                        if (activeWriter === writer) activeWriter = null
                    }
                }

                if (completed) {
                    currentCount++
                    cachedCount = maxOf(cachedCount, currentCount)
                    _status.value = PrefetchStatus(cachedAheadCount = cachedCount, isPrefetching = true)
                }
            }

            val finalCached = cleanTargets.count { MediaCacheManager.isFullyCached(appCtx, it.cacheKey) }
            _status.value = PrefetchStatus(cachedAheadCount = finalCached, isPrefetching = false)
        }
    }

    fun cancelAll() {
        synchronized(this) {
            lastSignature = ""
            try {
                activeWriter?.cancel()
            } catch (_: Throwable) {}
            activeWriter = null
            prefetchJob?.cancel()
            prefetchJob = null
        }
        _status.value = PrefetchStatus(cachedAheadCount = 0, isPrefetching = false)
    }
}
