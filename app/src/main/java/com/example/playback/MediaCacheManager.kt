package com.example.playback

import android.app.ActivityManager
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheKeyFactory
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import com.example.BuildConfig
import com.example.isTelevision
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Manages a single shared Media3 SimpleCache (512 MB LRU on mobile, 160 MB on TV/low-RAM)
 * plus a pooled HTTP/2-capable OkHttp upstream client for audio streaming, proactive prefetching,
 * and Subsonic API calls.
 */
@OptIn(UnstableApi::class)
object MediaCacheManager {
    private const val MOBILE_MAX_CACHE_BYTES = 512L * 1024L * 1024L
    private const val TV_LOW_RAM_MAX_CACHE_BYTES = 160L * 1024L * 1024L
    private const val CACHE_DIR_NAME = "media_stream_cache"
    private const val FRAGMENT_SIZE_BYTES = 2L * 1024L * 1024L

    @Volatile
    private var simpleCache: SimpleCache? = null

    @Volatile
    private var okHttpClient: OkHttpClient? = null

    fun maxCacheBytes(context: Context): Long {
        val appCtx = context.applicationContext
        val isTv = try {
            isTelevision(appCtx)
        } catch (_: Throwable) {
            false
        }
        val isLowRam = try {
            (appCtx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
        } catch (_: Throwable) {
            false
        }
        return if (isTv || isLowRam) TV_LOW_RAM_MAX_CACHE_BYTES else MOBILE_MAX_CACHE_BYTES
    }

    /** Deterministic cache key independent of ephemeral auth query salts or parameter order. */
    fun buildTrackCacheKey(trackId: String, format: String?, maxBitRate: Int?): String {
        val cleanFormat = format?.takeIf { it.isNotBlank() } ?: "raw"
        val cleanBitrate = maxBitRate?.takeIf { it > 0 } ?: 0
        return "track_${trackId}_${cleanFormat}_${cleanBitrate}"
    }

    fun getOkHttpClient(): OkHttpClient {
        okHttpClient?.let { return it }
        return synchronized(this) {
            okHttpClient ?: OkHttpClient.Builder()
                .connectionPool(ConnectionPool(6, 3, TimeUnit.MINUTES))
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .pingInterval(20, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
                .also { okHttpClient = it }
        }
    }

    /** Evicts stale pooled TCP/HTTP2 connections (e.g. during mobile 4G/5G/Wi-Fi handovers). */
    fun evictIdleConnections() {
        try {
            okHttpClient?.connectionPool?.evictAll()
        } catch (_: Throwable) {}
    }

    fun getSimpleCache(context: Context): SimpleCache {
        simpleCache?.let { return it }
        return synchronized(this) {
            simpleCache ?: run {
                val appCtx = context.applicationContext
                val dir = File(appCtx.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
                val dbProvider = StandaloneDatabaseProvider(appCtx)
                SimpleCache(dir, LeastRecentlyUsedCacheEvictor(maxCacheBytes(appCtx)), dbProvider)
                    .also { simpleCache = it }
            }
        }
    }

    private fun buildCacheDataSourceFactory(context: Context): CacheDataSource.Factory {
        val cache = getSimpleCache(context)
        val httpFactory = OkHttpDataSource.Factory(getOkHttpClient())
            .setUserAgent("SoundWave/${BuildConfig.VERSION_NAME} (Android; ExoPlayer)")
        val upstreamFactory = DefaultDataSource.Factory(context.applicationContext, httpFactory)
        val sinkFactory = CacheDataSink.Factory()
            .setCache(cache)
            .setFragmentSize(FRAGMENT_SIZE_BYTES)
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheWriteDataSinkFactory(sinkFactory)
            .setCacheKeyFactory(CacheKeyFactory.DEFAULT)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    fun buildDataSourceFactory(context: Context): DataSource.Factory {
        val appCtx = context.applicationContext
        val cacheFactory = buildCacheDataSourceFactory(appCtx)
        val directFileFactory = DefaultDataSource.Factory(appCtx)
        return DataSource.Factory {
            val cacheDs = cacheFactory.createDataSource()
            val localDs = directFileFactory.createDataSource()
            object : DataSource {
                private var active: DataSource = cacheDs
                override fun addTransferListener(transferListener: androidx.media3.datasource.TransferListener) {
                    cacheDs.addTransferListener(transferListener)
                    localDs.addTransferListener(transferListener)
                }
                override fun open(dataSpec: androidx.media3.datasource.DataSpec): Long {
                    val scheme = dataSpec.uri.scheme?.lowercase()
                    // Never duplicate already-downloaded local files into SimpleCache
                    active = if (scheme == "http" || scheme == "https") cacheDs else localDs
                    return active.open(dataSpec)
                }
                override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                    active.read(buffer, offset, length)
                override fun getUri(): android.net.Uri? = active.uri
                override fun getResponseHeaders(): Map<String, List<String>> = active.responseHeaders
                override fun close() {
                    active.close()
                }
            }
        }
    }

    fun buildPrefetchCacheDataSource(context: Context): CacheDataSource =
        buildCacheDataSourceFactory(context).createDataSource()

    fun isFullyCached(context: Context, cacheKey: String): Boolean {
        if (cacheKey.isBlank()) return false
        return try {
            val cache = getSimpleCache(context)
            val len = ContentMetadata.getContentLength(cache.getContentMetadata(cacheKey))
            len != C.LENGTH_UNSET.toLong() && len > 0L && cache.getCachedBytes(cacheKey, 0L, len) >= len
        } catch (_: Throwable) {
            false
        }
    }

    /** Clears all non-locked cache directories and safely removes resources from live SimpleCache. */
    fun clearAllCaches(context: Context) {
        TrackPrefetchManager.cancelAll()
        val appCtx = context.applicationContext
        val cache = simpleCache
        if (cache != null) {
            try {
                cache.keys.toList().forEach { key ->
                    try {
                        cache.removeResource(key)
                    } catch (_: Throwable) {}
                }
            } catch (_: Throwable) {}
        }
        try {
            appCtx.cacheDir.listFiles()?.forEach { child ->
                if (child.name != CACHE_DIR_NAME || cache == null) {
                    child.deleteRecursively()
                }
            }
        } catch (_: Throwable) {}
    }
}
