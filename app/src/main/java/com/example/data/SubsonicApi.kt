package com.example.data

import com.example.playback.MediaCacheManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

import androidx.compose.runtime.Immutable

/** Error returned by the server or while talking to it. [message] is already user-readable (Slovak). */
class SubsonicException(message: String, val code: Int = 0) : Exception(message)

data class PingInfo(
    val apiVersion: String,
    val serverType: String,
    val serverVersion: String,
    val openSubsonic: Boolean
)

@Immutable
data class SearchResult(
    val artists: List<ArtistItem>,
    val albums: List<AlbumItem>,
    val tracks: List<TrackItem>
)

data class ScanStatus(val scanning: Boolean, val count: Long)

data class StreamProbe(val firstByteMs: Long, val totalMs: Long, val bytes: Int, val contentType: String)

/**
 * Minimal Subsonic / OpenSubsonic (Navidrome) REST client.
 *
 * Authentication uses the salted token scheme: t = md5(password + salt), s = salt.
 * The password itself is never needed after the first login.
 *
 * Ids in the returned list models carry a prefix so the UI can route clicks:
 * "pl:" playlist, "al:" album, "ar:" artist. Track ids are raw server ids.
 */
class SubsonicApi(
    baseUrl: String,
    val username: String,
    private val token: String,
    private val salt: String
) {
    val baseUrl: String = normalizeUrl(baseUrl)

    // ---------------------------------------------------------------------------------------------
    // URL building
    // ---------------------------------------------------------------------------------------------

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    fun buildUrl(method: String, params: List<Pair<String, String>> = emptyList(), json: Boolean = true): String {
        val sb = StringBuilder()
        sb.append(baseUrl).append("/rest/").append(method).append(".view?")
        sb.append("u=").append(enc(username))
        sb.append("&t=").append(enc(token))
        sb.append("&s=").append(enc(salt))
        sb.append("&v=").append(API_VERSION)
        sb.append("&c=").append(CLIENT_NAME)
        if (json) sb.append("&f=json")
        for ((k, v) in params) {
            sb.append('&').append(enc(k)).append('=').append(enc(v))
        }
        return sb.toString()
    }

    /** Cover art URL. Allows up to 800px so detail headers and 4K Android TV artwork stay crisp. */
    fun coverUrl(coverArtId: String, size: Int = 180): String {
        if (coverArtId.isBlank()) return ""
        val safeSize = size.coerceIn(100, 800)
        return buildUrl("getCoverArt", listOf("id" to coverArtId, "size" to safeSize.toString()), json = false)
    }

    /** Rebuilds a signed cover URL from [coverArtId], preserving non-Subsonic external URLs cleanly. */
    fun resolveCoverUrl(coverArtId: String, fallbackUrl: String = "", size: Int = 180): String {
        if (coverArtId.isNotBlank()) return coverUrl(coverArtId, size)
        return if (fallbackUrl.isNotBlank() && !fallbackUrl.contains("/rest/")) fallbackUrl else ""
    }

    /**
     * Stream URL. [format] null = server default (original file unless the user's server profile
     * transcodes), "raw" = never transcode, "mp3" / "opus" = transcode with [maxBitRate] kbps.
     */
    fun streamUrl(trackId: String, format: String? = null, maxBitRate: Int? = null): String {
        val params = mutableListOf("id" to trackId)
        if (!format.isNullOrBlank()) params += "format" to format
        if (maxBitRate != null && maxBitRate > 0) params += "maxBitRate" to maxBitRate.toString()
        // Only send estimateContentLength for raw/untranscoded streams; VBR transcodes can mismatch estimated lengths
        if (format.isNullOrBlank() || format == "raw") {
            params += "estimateContentLength" to "true"
        }
        return buildUrl("stream", params, json = false)
    }

    /** Download URL for downloading raw original audio files from the server for offline caching. */
    fun downloadUrl(trackId: String): String =
        buildUrl("download", listOf("id" to trackId), json = false)

    // ---------------------------------------------------------------------------------------------
    // HTTP
    // ---------------------------------------------------------------------------------------------

    private val httpClient: OkHttpClient by lazy {
        MediaCacheManager.getOkHttpClient().newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private fun httpGet(url: String): String {
        try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) throw SubsonicException(httpMessage(resp.code), resp.code)
                return resp.body?.string().orEmpty()
            }
        } catch (e: SubsonicException) {
            throw e
        } catch (e: UnknownHostException) {
            throw SubsonicException("Server sa nenašiel. Skontroluj adresu servera.")
        } catch (e: SocketTimeoutException) {
            throw SubsonicException("Server neodpovedá (vypršal čas). Skontroluj adresu, port a pripojenie.")
        } catch (e: ConnectException) {
            throw SubsonicException("Server odmieta spojenie. Skontroluj adresu a port.")
        } catch (e: SSLException) {
            throw SubsonicException("Problém so zabezpečeným spojením (HTTPS / certifikát). Skús http:// ak je server len v lokálnej sieti.")
        } catch (e: MalformedURLException) {
            throw SubsonicException("Neplatná adresa servera.")
        } catch (e: IOException) {
            throw SubsonicException("Nepodarilo sa pripojiť k serveru: ${e.message ?: "neznáma chyba"}")
        } catch (e: IllegalArgumentException) {
            throw SubsonicException("Neplatná adresa servera.")
        }
    }

    private fun httpMessage(code: Int): String = when (code) {
        401, 403 -> "Prístup zamietnutý (HTTP $code)."
        404 -> "Na tejto adrese sa nenašlo Navidrome / Subsonic API (HTTP 404). Skontroluj adresu."
        502, 503, 504 -> "Server je momentálne nedostupný (HTTP $code)."
        else -> "Server vrátil chybu HTTP $code."
    }

    private fun errorMessage(code: Int, serverMessage: String?): String = when (code) {
        40 -> "Nesprávne používateľské meno alebo heslo."
        41 -> "Server nepodporuje prihlásenie tokenom."
        50 -> "Na túto akciu nemáš oprávnenie."
        70 -> "Požadovaná položka sa na serveri nenašla."
        else -> serverMessage?.takeIf { it.isNotBlank() } ?: "Chyba servera (kód $code)."
    }

    private suspend fun call(method: String, params: List<Pair<String, String>> = emptyList()): JSONObject =
        withContext(Dispatchers.IO) {
            val body = httpGet(buildUrl(method, params))
            val root = try {
                JSONObject(body).getJSONObject("subsonic-response")
            } catch (e: JSONException) {
                throw SubsonicException("Server neodpovedá ako Navidrome / Subsonic API. Skontroluj adresu a port.")
            }
            if (root.optString("status") != "ok") {
                val err = root.optJSONObject("error")
                val code = err?.optInt("code") ?: 0
                throw SubsonicException(errorMessage(code, err?.optString("message")), code)
            }
            root
        }

    // ---------------------------------------------------------------------------------------------
    // API calls
    // ---------------------------------------------------------------------------------------------

    suspend fun ping(): PingInfo {
        val r = call("ping")
        return PingInfo(
            apiVersion = r.optString("version"),
            serverType = r.optString("type").ifBlank { "Subsonic" },
            serverVersion = r.optString("serverVersion"),
            openSubsonic = r.optBoolean("openSubsonic", false)
        )
    }

    @Volatile
    private var cachedTrackPool: List<TrackItem>? = null
    private val catalogPoolMutex = Mutex()

    @Volatile
    private var cachedAlbumPool: List<AlbumItem>? = null
    private val albumPoolMutex = Mutex()

    @Volatile
    private var cachedRawGenres: List<GenreItem>? = null

    @Volatile
    private var cachedEnrichedGenres: List<GenreItem>? = null

    @Volatile
    private var cachedArtists: List<ArtistItem>? = null
    private val artistsMutex = Mutex()

    @Volatile
    private var cachedPlaylists: List<PlaylistItem>? = null
    private val playlistsMutex = Mutex()

    private suspend fun rawGenres(): List<GenreItem> = withContext(Dispatchers.IO) {
        cachedRawGenres?.let { if (it.isNotEmpty()) return@withContext it }
        val r = call("getGenres")
        val list = r.optJSONObject("genres")?.arr("genre").orEmpty()
            .map { GenreItem(it.optString("value").trim(), it.optInt("songCount")) }
            .filter { it.name.isNotBlank() }
            .sortedByDescending { it.songCount }
        if (list.isNotEmpty()) cachedRawGenres = list
        list
    }

    /**
     * Loads and caches up to 220 tracks from the server in a Mutex-protected background pool
     * so smart genres can rescue songs that were tagged simply as "Rock" or left untagged,
     * without overloading Smart TV CPU/RAM.
     */
    suspend fun getOrLoadCatalogPool(): List<TrackItem> = withContext(Dispatchers.IO) {
        cachedTrackPool?.let { if (it.isNotEmpty()) return@withContext it }
        catalogPoolMutex.withLock {
            cachedTrackPool?.let { if (it.isNotEmpty()) return@withLock it }
            val raw = try { rawGenres() } catch (_: Exception) { emptyList() }

            val searchTracks = try {
                val r = call(
                    "search3",
                    listOf(
                        "query" to "",
                        "artistCount" to "0",
                        "albumCount" to "0",
                        "songCount" to "220",
                        "songOffset" to "0"
                    )
                )
                r.optJSONObject("searchResult3")?.arr("song").orEmpty().map(::songFrom)
            } catch (_: Exception) {
                emptyList()
            }

            val topGenre = raw.firstOrNull()
            val fallbackTracks = if (topGenre != null && searchTracks.size < 100) {
                try {
                    val r = call(
                        "getSongsByGenre",
                        listOf(
                            "genre" to topGenre.name,
                            "count" to "220",
                            "offset" to "0"
                        )
                    )
                    r.optJSONObject("songsByGenre")?.arr("song").orEmpty().map(::songFrom)
                } catch (_: Exception) {
                    emptyList()
                }
            } else {
                emptyList()
            }

            val combined = (searchTracks + fallbackTracks).distinctBy { it.id }
            if (combined.isNotEmpty()) {
                cachedTrackPool = combined
                cachedEnrichedGenres = null
            }
            combined
        }
    }

    suspend fun getOrLoadAlbumsPool(): List<AlbumItem> = withContext(Dispatchers.IO) {
        cachedAlbumPool?.let { if (it.isNotEmpty()) return@withContext it }
        albumPoolMutex.withLock {
            cachedAlbumPool?.let { if (it.isNotEmpty()) return@withLock it }
            val pages = try {
                val r = call(
                    "getAlbumList2",
                    listOf(
                        "type" to "alphabeticalByName",
                        "size" to "150",
                        "offset" to "0"
                    )
                )
                r.optJSONObject("albumList2")?.arr("album").orEmpty().map(::albumFrom).distinctBy { it.id }
            } catch (_: Exception) {
                emptyList()
            }
            if (pages.isNotEmpty()) {
                cachedAlbumPool = pages
            }
            pages
        }
    }

    /** type: newest, recent, frequent, random, alphabeticalByName, byGenre... */
    suspend fun albumList(
        type: String,
        size: Int = 30,
        offset: Int = 0,
        genre: String? = null,
        allowSmartFallback: Boolean = true
    ): List<AlbumItem> = withContext(Dispatchers.IO) {
        if (type == "byGenre" && !genre.isNullOrBlank()) {
            val spec = if (allowSmartFallback) SmartGenreCatalog.findSpec(genre) else null
            val direct = try {
                val params = listOf("type" to type, "size" to size.toString(), "offset" to offset.toString(), "genre" to genre)
                val r = call("getAlbumList2", params)
                r.optJSONObject("albumList2")?.arr("album").orEmpty().map(::albumFrom)
            } catch (_: Exception) {
                emptyList()
            }
            if (spec != null && direct.size < size && offset == 0) {
                val poolAlbums = cachedAlbumPool.orEmpty()
                if (poolAlbums.isNotEmpty()) {
                    val matched = poolAlbums.filter { SmartGenreCatalog.matchesAlbum(it, spec) }
                    return@withContext (direct + matched).distinctBy { it.id }.take(size)
                }
            }
            return@withContext direct
        }
        val params = mutableListOf("type" to type, "size" to size.toString(), "offset" to offset.toString())
        if (!genre.isNullOrBlank()) params += "genre" to genre
        val r = call("getAlbumList2", params)
        val parsed = r.optJSONObject("albumList2")?.arr("album").orEmpty().map(::albumFrom)
        if (type == "alphabeticalByName" && offset == 0 && parsed.size >= 100 && cachedAlbumPool == null) {
            cachedAlbumPool = parsed
        }
        parsed
    }

    suspend fun randomSongs(size: Int = 40, genre: String? = null): List<TrackItem> = withContext(Dispatchers.IO) {
        if (!genre.isNullOrBlank()) {
            val spec = SmartGenreCatalog.findSpec(genre)
            val direct = try {
                val r = call("getRandomSongs", listOf("size" to size.toString(), "genre" to genre))
                r.optJSONObject("randomSongs")?.arr("song").orEmpty().map(::songFrom)
            } catch (_: Exception) {
                emptyList()
            }
            if (spec != null && direct.size < size) {
                val pool = cachedTrackPool.orEmpty()
                if (pool.isNotEmpty()) {
                    val matched = pool.filter { SmartGenreCatalog.matchesTrack(it, spec) }.shuffled()
                    return@withContext (direct + matched).distinctBy { it.id }.take(size)
                }
            }
            return@withContext direct
        }
        val params = mutableListOf("size" to size.toString())
        val r = call("getRandomSongs", params)
        r.optJSONObject("randomSongs")?.arr("song").orEmpty().map(::songFrom)
    }

    suspend fun artists(): List<ArtistItem> = withContext(Dispatchers.IO) {
        cachedArtists?.let { if (it.isNotEmpty()) return@withContext it }
        artistsMutex.withLock {
            cachedArtists?.let { if (it.isNotEmpty()) return@withLock it }
            val r = call("getArtists")
            val indexes = r.optJSONObject("artists")?.arr("index").orEmpty()
            val parsed = indexes.flatMap { it.arr("artist") }.map(::artistFrom)
            if (parsed.isNotEmpty()) cachedArtists = parsed
            parsed
        }
    }

    suspend fun playlists(forceRefresh: Boolean = false): List<PlaylistItem> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            cachedPlaylists?.let { if (it.isNotEmpty()) return@withContext it }
        }
        playlistsMutex.withLock {
            if (!forceRefresh) {
                cachedPlaylists?.let { if (it.isNotEmpty()) return@withLock it }
            }
            val r = call("getPlaylists")
            val parsed = r.optJSONObject("playlists")?.arr("playlist").orEmpty().map(::playlistFrom)
            if (parsed.isNotEmpty()) cachedPlaylists = parsed
            parsed
        }
    }

    /**
     * Returns an enriched list of genres combining Smart Genres with raw server genres.
     * Fast & non-blocking on startup: uses `rawGenres()` (1 tiny HTTP call) + any already-cached
     * track pool without downloading thousands of tracks during app launch!
     */
    suspend fun genres(): List<GenreItem> = withContext(Dispatchers.IO) {
        cachedEnrichedGenres?.let { if (it.isNotEmpty()) return@withContext it }
        val raw = try { rawGenres() } catch (_: Exception) { emptyList() }
        val pool = cachedTrackPool.orEmpty()

        val smartItems = SmartGenreCatalog.specs.map { spec ->
            val matchingServerTagNames = SmartGenreCatalog.matchingServerGenres(spec.canonicalName, raw, spec)
                .map { it.lowercase(Locale.ROOT) }
                .toSet()
            val rawTagSum = raw
                .filter { it.name.trim().lowercase(Locale.ROOT) in matchingServerTagNames }
                .sumOf { it.songCount }
            val poolMatches = if (pool.isNotEmpty()) {
                pool.count { SmartGenreCatalog.matchesTrack(it, spec) }
            } else {
                0
            }
            val totalCount = maxOf(rawTagSum, poolMatches)
            GenreItem(spec.canonicalName, totalCount)
        }

        val coveredNames = SmartGenreCatalog.specs.flatMap {
            it.aliases + it.canonicalName.lowercase(Locale.ROOT)
        }.toSet()

        val remainingServerGenres = raw.filter { g ->
            g.name.trim().lowercase(Locale.ROOT) !in coveredNames && g.songCount > 0
        }

        val result = (remainingServerGenres + smartItems)
            .distinctBy { it.name.lowercase(Locale.ROOT) }
            .sortedWith(compareByDescending<GenreItem> { it.songCount > 0 }.thenByDescending { it.songCount })
        if (result.isNotEmpty()) {
            cachedEnrichedGenres = result
        }
        result
    }

    suspend fun search(query: String, artistCount: Int = 10, albumCount: Int = 16, songCount: Int = 40): SearchResult =
        withContext(Dispatchers.IO) {
            val r = call(
                "search3",
                listOf(
                    "query" to query,
                    "artistCount" to artistCount.toString(),
                    "albumCount" to albumCount.toString(),
                    "songCount" to songCount.toString()
                )
            )
            val res = r.optJSONObject("searchResult3")
            SearchResult(
                artists = res?.arr("artist").orEmpty().map(::artistFrom),
                albums = res?.arr("album").orEmpty().map(::albumFrom),
                tracks = res?.arr("song").orEmpty().map(::songFrom)
            )
        }

    suspend fun starredTracks(): List<TrackItem> = withContext(Dispatchers.IO) {
        val r = call("getStarred2")
        r.optJSONObject("starred2")?.arr("song").orEmpty().map(::songFrom)
    }

    suspend fun star(id: String) {
        call("star", listOf("id" to id))
    }

    suspend fun unstar(id: String) {
        call("unstar", listOf("id" to id))
    }

    /** submission = false only reports "now playing"; true registers a finished play. */
    suspend fun scrobble(id: String, submission: Boolean = true) {
        call(
            "scrobble",
            listOf("id" to id, "submission" to submission.toString(), "time" to System.currentTimeMillis().toString())
        )
    }

    /**
     * Downloads the first [maxBytes] of a stream URL and reports timing. Used by the diagnostics
     * button to check that (transcoded) streaming really works and how fast the server is.
     */
    suspend fun probeStream(url: String, maxBytes: Int = 262_144): StreamProbe = withContext(Dispatchers.IO) {
        try {
            val start = System.nanoTime()
            val req = Request.Builder().url(url).build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw SubsonicException(httpMessage(resp.code), resp.code)
                val body = resp.body ?: return@use StreamProbe(0L, 0L, 0, "")
                val type = body.contentType()?.toString() ?: resp.header("Content-Type").orEmpty()
                val input = body.byteStream()
                val buf = ByteArray(16_384)
                var total = 0
                var firstByteMs = -1L
                while (total < maxBytes) {
                    val n = input.read(buf)
                    if (n < 0) break
                    if (firstByteMs < 0) firstByteMs = (System.nanoTime() - start) / 1_000_000
                    total += n
                }
                val totalMs = (System.nanoTime() - start) / 1_000_000
                StreamProbe(firstByteMs.coerceAtLeast(0), totalMs, total, type)
            }
        } catch (e: SubsonicException) {
            throw e
        } catch (e: IOException) {
            throw SubsonicException("Test streamu zlyhal: ${e.message ?: "chyba siete"}")
        } catch (e: IllegalArgumentException) {
            throw SubsonicException("Test streamu zlyhal: Neplatná adresa.")
        }
    }

    /**
     * Discovers matching bands in the user's actual server library for [spec] (e.g. Power Metal)
     * and fetches their top/best tracks in parallel so genre mixes and "Podobné" play a true
     * multi-band "Best of" selection instead of getting stuck on a single band.
     */
    suspend fun fetchBestTracksForGenreSpec(
        spec: SmartGenreSpec,
        maxArtists: Int = 10,
        perArtist: Int = 6,
        excludeArtist: String? = null
    ): List<TrackItem> = withContext(Dispatchers.IO) {
        val allArtists = try { artists() } catch (_: Exception) { emptyList() }
        val excludedNorm = excludeArtist?.trim()?.lowercase(Locale.ROOT).orEmpty()

        val matchingServerArtists = allArtists
            .filter { SmartGenreCatalog.matchesArtistName(it.name, spec) }
            .sortedWith(
                compareBy<ArtistItem> { it.name.trim().lowercase(Locale.ROOT) == excludedNorm }
                    .thenBy { it.name.lowercase(Locale.ROOT) }
            )
            .take(maxArtists)

        if (matchingServerArtists.isEmpty()) return@withContext emptyList()

        coroutineScope {
            matchingServerArtists.map { artist ->
                async(Dispatchers.IO) {
                    val topSongs = try {
                        val r = call(
                            "getTopSongs",
                            listOf("artist" to artist.name, "count" to perArtist.toString())
                        )
                        r.optJSONObject("topSongs")?.arr("song").orEmpty().map(::songFrom)
                    } catch (_: Exception) {
                        emptyList()
                    }
                    if (topSongs.isNotEmpty()) {
                        topSongs.take(perArtist)
                    } else {
                        try {
                            val r = call(
                                "search3",
                                listOf(
                                    "query" to artist.name,
                                    "artistCount" to "0",
                                    "albumCount" to "0",
                                    "songCount" to (perArtist * 2).toString()
                                )
                            )
                            val found = r.optJSONObject("searchResult3")?.arr("song").orEmpty().map(::songFrom)
                            found.filter { t ->
                                t.artist.contains(artist.name, ignoreCase = true) ||
                                    SmartGenreCatalog.matchesTrack(t, spec)
                            }.take(perArtist)
                        } catch (_: Exception) {
                            emptyList()
                        }
                    }
                }
            }.flatMap { it.await() }
        }.distinctBy { it.id }
    }

    suspend fun similarSongs(id: String, count: Int = 20): List<TrackItem> =
        similarSongs(TrackItem(id = id, title = "", artist = "", album = "", duration = "", badge = "", imageUrl = ""), count)

    /**
     * Smart "Podobné" (Related / Similar Songs) algorithm:
     * 1. Queries Navidrome's `getSimilarSongs2`.
     * 2. Detects when Navidrome returns mostly the exact same band (common when Last.fm agent is offline)
     *    and enriches the mix with top tracks from other bands in the same genre/sub-genre (e.g. Power Metal).
     * 3. Caps tracks per band and interleaves round-robin across artists so every consecutive track is a different band.
     */
    suspend fun similarSongs(track: TrackItem, count: Int = 25): List<TrackItem> = withContext(Dispatchers.IO) {
        if (track.id.isBlank()) return@withContext emptyList()

        val rawSimilar = try {
            val r = call("getSimilarSongs2", listOf("id" to track.id, "count" to (count * 2).toString()))
            r.optJSONObject("similarSongs2")?.arr("song").orEmpty().map(::songFrom)
        } catch (_: Exception) {
            emptyList()
        }.filter { it.id != track.id }

        val currentArtistNorm = track.artist.trim().lowercase(Locale.ROOT)
        val otherArtistCount = rawSimilar
            .map { it.artist.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() && it != currentArtistNorm }
            .distinct()
            .size

        val matchingSpecs = if (track.artist.isNotBlank() || track.title.isNotBlank()) {
            SmartGenreCatalog.findSpecsForTrack(track)
        } else {
            emptyList()
        }
        val primarySpec = matchingSpecs.firstOrNull()

        val genreBandTracks = if (primarySpec != null && otherArtistCount < 5) {
            try {
                val fromBands = fetchBestTracksForGenreSpec(
                    spec = primarySpec,
                    maxArtists = 10,
                    perArtist = 4,
                    excludeArtist = track.artist
                )
                val fromPool = cachedTrackPool.orEmpty()
                    .filter { it.id != track.id && SmartGenreCatalog.matchesTrack(it, primarySpec) }
                (fromBands + fromPool).distinctBy { it.id }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val combined = (rawSimilar + genreBandTracks)
            .filter { it.id != track.id }
            .distinctBy { it.id }

        val fallbackTracks = if (combined.size < 8) {
            try {
                randomSongs(size = count).filter { it.id != track.id }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val allCandidates = (combined + fallbackTracks).distinctBy { it.id }
        SmartGenreCatalog.interleaveByArtist(
            tracks = allCandidates,
            maxPerArtist = 3,
            prioritizeArtistOutside = track.artist
        ).take(count)
    }

    /**
     * Lyrics. Prefers time-synced lyrics (OpenSubsonic getLyricsBySongId); falls back to plain
     * getLyrics. Unsynced lines have startMs = -1.
     */
    suspend fun lyrics(track: TrackItem): List<LyricLine> {
        try {
            val r = call("getLyricsBySongId", listOf("id" to track.id))
            val list = r.optJSONObject("lyricsList")?.arr("structuredLyrics").orEmpty()
            val chosen = list.firstOrNull { it.optBoolean("synced") } ?: list.firstOrNull()
            if (chosen != null) {
                val synced = chosen.optBoolean("synced")
                val lines = chosen.arr("line").mapNotNull { l ->
                    val text = l.optString("value")
                    if (text.isBlank()) null
                    else LyricLine(if (synced) l.optLong("start", 0L) else -1L, text.trim())
                }
                if (lines.isNotEmpty()) return lines
            }
        } catch (e: SubsonicException) {
            // Old servers without OpenSubsonic: fall through to the legacy call.
        }
        return try {
            val r = call("getLyrics", listOf("artist" to track.artist, "title" to track.title))
            val text = r.optJSONObject("lyrics")?.optString("value").orEmpty()
            text.lines().map { it.trim() }.filter { it.isNotBlank() }.map { LyricLine(-1L, it) }
        } catch (e: SubsonicException) {
            emptyList()
        }
    }

    suspend fun createPlaylist(name: String, songIds: List<String> = emptyList()) {
        val params = mutableListOf("name" to name)
        songIds.forEach { params += "songId" to it }
        call("createPlaylist", params)
        cachedPlaylists = null
    }

    suspend fun startScan(): ScanStatus {
        val r = call("startScan")
        return scanStatusFrom(r)
    }

    suspend fun scanStatus(): ScanStatus = scanStatusFrom(call("getScanStatus"))

    private fun scanStatusFrom(root: JSONObject): ScanStatus {
        val s = root.optJSONObject("scanStatus")
        return ScanStatus(s?.optBoolean("scanning") ?: false, s?.optLong("count") ?: 0L)
    }

    // ---------------------------------------------------------------------------------------------
    // Detail pages (always returned as CollectionDetail)
    // ---------------------------------------------------------------------------------------------

    suspend fun albumDetail(rawId: String): CollectionDetail = withContext(Dispatchers.IO) {
        val a = call("getAlbum", listOf("id" to rawId)).optJSONObject("album")
            ?: throw SubsonicException("Album sa nenašiel.")
        val tracks = a.arr("song").map(::songFrom)
        val cover = a.optString("coverArt").ifBlank { "al-$rawId" }
        val year = a.optInt("year")
        val rawArtist = cleanArtistName(a.optString("artist"))
        val subtitle = listOf(rawArtist, if (year > 0) year.toString() else "")
            .filter { it.isNotBlank() }.joinToString(" • ")
        CollectionDetail(
            id = "al:$rawId",
            kind = "Album",
            title = cleanDisplayTitle(a.optString("name")),
            subtitle = subtitle,
            coverUrl = coverUrl(cover, 800),
            metaLine = metaLine(tracks),
            tracks = tracks
        )
    }

    suspend fun playlistDetail(rawId: String): CollectionDetail = withContext(Dispatchers.IO) {
        val p = call("getPlaylist", listOf("id" to rawId)).optJSONObject("playlist")
            ?: throw SubsonicException("Playlist sa nenašiel.")
        val tracks = p.arr("entry").map(::songFrom)
        val cover = p.optString("coverArt").ifBlank { "pl-$rawId" }
        val owner = p.optString("owner")
        CollectionDetail(
            id = "pl:$rawId",
            kind = "Playlist",
            title = p.optString("name"),
            subtitle = if (owner.isNotBlank()) "Vytvoril $owner" else p.optString("comment"),
            coverUrl = coverUrl(cover, 800),
            metaLine = metaLine(tracks),
            tracks = tracks
        )
    }

    /** Artist page: lists the artist's albums and songs (loaded in parallel on IO dispatcher). */
    suspend fun artistDetail(rawId: String): CollectionDetail = withContext(Dispatchers.IO) {
        val a = call("getArtist", listOf("id" to rawId)).optJSONObject("artist")
            ?: throw SubsonicException("Interpret sa nenašiel.")
        val albums = a.arr("album")
        val albumItems = albums.map(::albumFrom)
        val tracks = coroutineScope {
            albums.take(12).map { al ->
                async(Dispatchers.IO) {
                    try {
                        val songs = call("getAlbum", listOf("id" to al.optString("id")))
                            .optJSONObject("album")?.arr("song").orEmpty()
                        songs.map(::songFrom)
                    } catch (e: SubsonicException) {
                        emptyList<TrackItem>()
                    }
                }
            }.awaitAll().flatten()
        }
        val cover = a.optString("coverArt").ifBlank { "ar-$rawId" }
        CollectionDetail(
            id = "ar:$rawId",
            kind = "Interpret",
            title = a.optString("name"),
            subtitle = "${albums.size} ${plural(albums.size, "album", "albumy", "albumov")}",
            coverUrl = coverUrl(cover, 800),
            metaLine = metaLine(tracks),
            tracks = tracks,
            albums = albumItems
        )
    }

    /**
     * Resolves an artist by name when a track in a mix/queue has an empty or compilation artistId.
     */
    suspend fun artistDetailByName(rawName: String): CollectionDetail = withContext(Dispatchers.IO) {
        val cleaned = cleanArtistName(rawName).trim()
        val primary = cleaned
            .split(ARTIST_FEAT_SPLIT_REGEX)
            .firstOrNull()?.trim()
            .orEmpty()
            .ifBlank { cleaned }
        val query = primary.ifBlank { rawName.trim() }
        if (query.isBlank() || query.equals("Neznámy interpret", ignoreCase = true)) {
            throw SubsonicException("Interpret nie je pri tejto skladbe uvedený.")
        }

        val sr = search(query, artistCount = 25, albumCount = 50, songCount = 150)
        val matchedArtist = sr.artists.firstOrNull { it.name.equals(cleaned, ignoreCase = true) }
            ?: sr.artists.firstOrNull { it.name.equals(primary, ignoreCase = true) }
            ?: sr.artists.firstOrNull {
                it.name.contains(primary, ignoreCase = true) || primary.contains(it.name, ignoreCase = true)
            }
            ?: sr.artists.firstOrNull()

        if (matchedArtist != null) {
            val rawId = matchedArtist.id.removePrefix("ar:")
            if (rawId.isNotBlank()) {
                try {
                    val detail = artistDetail(rawId)
                    if (detail.tracks.isNotEmpty() || detail.albums.isNotEmpty()) {
                        return@withContext detail
                    }
                } catch (_: SubsonicException) {
                    // Fall back to search results below if getArtist fails
                }
            }
        }

        val matchingAlbums = sr.albums.filter {
            it.subtitle.contains(primary, ignoreCase = true) ||
                it.title.contains(primary, ignoreCase = true)
        }.ifEmpty { sr.albums }

        val matchingTracks = sr.tracks.filter {
            it.artist.contains(primary, ignoreCase = true) ||
                it.title.contains(primary, ignoreCase = true)
        }.ifEmpty { sr.tracks }

        if (matchingAlbums.isEmpty() && matchingTracks.isEmpty()) {
            throw SubsonicException("Pre interpreta „$query“ sa na serveri nenašli žiadne skladby ani albumy.")
        }

        val displayTitle = matchedArtist?.name ?: cleaned.ifBlank { query }
        val subtitleText = if (matchingAlbums.isNotEmpty()) {
            "${matchingAlbums.size} ${plural(matchingAlbums.size, "album", "albumy", "albumov")}"
        } else {
            "Skladby interpreta"
        }
        val cover = matchedArtist?.imageUrl?.takeIf { it.isNotBlank() }
            ?: matchingAlbums.firstOrNull()?.imageUrl?.takeIf { it.isNotBlank() }
            ?: matchingTracks.firstOrNull()?.imageUrl.orEmpty()

        CollectionDetail(
            id = "ar_name:$query",
            kind = "Interpret",
            title = displayTitle,
            subtitle = subtitleText,
            coverUrl = cover,
            metaLine = metaLine(matchingTracks),
            tracks = matchingTracks,
            albums = matchingAlbums
        )
    }

    /**
     * Resolves an album by name when a track in a mix/queue has an empty albumId.
     */
    suspend fun albumDetailByName(rawAlbumName: String): CollectionDetail = withContext(Dispatchers.IO) {
        val cleaned = cleanAlbumName(rawAlbumName).trim().ifBlank { rawAlbumName.trim() }
        if (cleaned.isBlank()) throw SubsonicException("Názov albumu nie je uvedený.")
        val sr = search(cleaned, artistCount = 5, albumCount = 25, songCount = 100)
        val matchedAlbum = sr.albums.firstOrNull { it.title.equals(cleaned, ignoreCase = true) }
            ?: sr.albums.firstOrNull {
                it.title.contains(cleaned, ignoreCase = true) || cleaned.contains(it.title, ignoreCase = true)
            }
            ?: sr.albums.firstOrNull()

        if (matchedAlbum != null) {
            val rawId = matchedAlbum.id.removePrefix("al:")
            if (rawId.isNotBlank()) {
                return@withContext albumDetail(rawId)
            }
        }

        val matchingTracks = sr.tracks.filter {
            it.album.equals(cleaned, ignoreCase = true) || it.album.contains(cleaned, ignoreCase = true)
        }.ifEmpty { sr.tracks }

        if (matchingTracks.isEmpty()) {
            throw SubsonicException("Album „$cleaned“ sa na serveri nenašiel.")
        }

        CollectionDetail(
            id = "al_name:$cleaned",
            kind = "Album",
            title = cleaned,
            subtitle = matchingTracks.firstOrNull()?.artist.orEmpty(),
            coverUrl = matchingTracks.firstOrNull()?.imageUrl.orEmpty(),
            metaLine = metaLine(matchingTracks),
            tracks = matchingTracks
        )
    }

    suspend fun favoritesDetail(): CollectionDetail = withContext(Dispatchers.IO) {
        val tracks = starredTracks()
        CollectionDetail(
            id = "fav",
            kind = "Zbierka",
            title = "Obľúbené skladby",
            subtitle = "Skladby označené srdiečkom",
            coverUrl = tracks.firstOrNull()?.imageUrl.orEmpty(),
            metaLine = metaLine(tracks),
            tracks = tracks
        )
    }

    suspend fun genreDetail(genre: String, maxTracks: Int = 250): CollectionDetail = withContext(Dispatchers.IO) {
        val spec = SmartGenreCatalog.findSpec(genre)
        val serverGenres = try { rawGenres() } catch (_: Exception) { emptyList() }
        val matchingTags = SmartGenreCatalog.matchingServerGenres(genre, serverGenres, spec)
            .distinctBy { it.lowercase(Locale.ROOT) }

        val (tracksByTag, albumsByTag) = coroutineScope {
            val tracksByTagDeferred = async(Dispatchers.IO) {
                val allSongs = mutableListOf<TrackItem>()
                for (tag in matchingTags.take(2)) {
                    if (allSongs.size >= maxTracks) break
                    val page = try {
                        val r = call(
                            "getSongsByGenre",
                            listOf(
                                "genre" to tag,
                                "count" to maxTracks.toString(),
                                "offset" to "0"
                            )
                        )
                        r.optJSONObject("songsByGenre")?.arr("song").orEmpty().map(::songFrom)
                    } catch (_: Exception) {
                        emptyList()
                    }
                    allSongs += page
                }
                allSongs.distinctBy { it.id }
            }

            val albumsByTagDeferred = async(Dispatchers.IO) {
                val allAlbums = mutableListOf<AlbumItem>()
                for (tag in matchingTags.take(2)) {
                    if (allAlbums.size >= 150) break
                    val page = try {
                        albumList("byGenre", size = 150, offset = 0, genre = tag, allowSmartFallback = false)
                    } catch (_: Exception) {
                        emptyList()
                    }
                    allAlbums += page
                }
                allAlbums.distinctBy { it.id }
            }

            tracksByTagDeferred.await() to albumsByTagDeferred.await()
        }

        val distinctTagArtists = tracksByTag
            .map { it.artist.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() }
            .toSet()

        // Query matching bands on the server + smart catalog pool whenever raw ID3 genre tags
        // return fewer than 60 tracks OR cover fewer than 6 distinct bands (e.g. when only 1 band
        // has the literal "Power Metal" ID3 tag while other Power Metal bands are tagged "Rock"/"Metal").
        val smartBandTracks = if (spec != null && (tracksByTag.size < 60 || distinctTagArtists.size < 6)) {
            try {
                fetchBestTracksForGenreSpec(spec, maxArtists = 14, perArtist = 8)
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val smartPoolTracks = if (spec != null && (tracksByTag.size + smartBandTracks.size) < 60) {
            try {
                getOrLoadCatalogPool().filter { SmartGenreCatalog.matchesTrack(it, spec) }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val smartPoolAlbums = if (spec != null && albumsByTag.size < 20) {
            try {
                getOrLoadAlbumsPool().filter { SmartGenreCatalog.matchesAlbum(it, spec) }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        var tracks = SmartGenreCatalog.interleaveByArtist(
            (smartBandTracks + tracksByTag + smartPoolTracks).distinctBy { it.id }
        ).take(maxTracks)
        var apiAlbums = (albumsByTag + smartPoolAlbums)
            .distinctBy { it.id }

        if (spec == null && tracks.size < 20) {
            try {
                val normGenre = SmartGenreCatalog.normalize(genre)
                val rescued = getOrLoadCatalogPool().filter { t ->
                    SmartGenreCatalog.normalize("${t.artist} ${t.album} ${t.title}").contains(normGenre)
                }
                tracks = SmartGenreCatalog.interleaveByArtist(
                    (tracks + rescued).distinctBy { it.id }
                ).take(maxTracks)
            } catch (_: Exception) { }
        }

        if (tracks.isEmpty() && apiAlbums.isEmpty()) {
            try {
                val sr = search(spec?.title ?: genre, artistCount = 30, albumCount = 80, songCount = 300)
                tracks = SmartGenreCatalog.interleaveByArtist(sr.tracks)
                apiAlbums = sr.albums
            } catch (_: Exception) {
                // Keep empty
            }
        }

        // Build complete list of albums / movies / games / sources from both getAlbumList2 and the tracks themselves
        val derivedAlbums = tracks
            .groupBy { t ->
                val cleanAlb = t.album.trim()
                val hasValidAlbum = cleanAlb.isNotBlank()
                when {
                    t.albumId.isNotBlank() && hasValidAlbum -> "al:${t.albumId}"
                    hasValidAlbum -> "al_group:$cleanAlb"
                    else -> {
                        val cleanArt = t.artist.trim()
                            .ifBlank {
                                if (t.title.contains(" - ")) t.title.substringBefore(" - ").trim() else "Rôzne"
                            }
                        "al_group:$cleanArt"
                    }
                }
            }
            .map { (groupKey, groupTracks) ->
                val first = groupTracks.first()
                val cleanAlb = first.album.trim()
                val displayTitle = cleanAlb.ifBlank {
                    first.artist.trim().ifBlank { "Nezaradené" }
                }
                val artistSubtitle = first.artist.trim()
                val sub = listOf(
                    artistSubtitle.takeIf { !it.equals(displayTitle, ignoreCase = true) }.orEmpty(),
                    if (first.year > 0) first.year.toString() else ""
                ).filter { it.isNotBlank() }.joinToString(" • ")

                AlbumItem(
                    id = groupKey,
                    title = displayTitle,
                    subtitle = sub,
                    techSpec = "${groupTracks.size} ${plural(groupTracks.size, "skladba", "skladby", "skladieb")}",
                    badge = first.badge,
                    imageUrl = first.imageUrl
                )
            }

        val existingIds = apiAlbums.map { it.id }.toSet()
        val existingTitles = apiAlbums.map { it.title.lowercase(Locale.ROOT) }.toSet()
        val mergedAlbums = (apiAlbums + derivedAlbums.filter {
            it.id !in existingIds && it.title.lowercase(Locale.ROOT) !in existingTitles
        }).sortedBy { it.title.lowercase(Locale.ROOT) }

        val countPart = if (mergedAlbums.isNotEmpty()) {
            "${mergedAlbums.size} ${plural(mergedAlbums.size, "album / dielo", "albumy / diela", "albumov / diel")} • ${tracks.size} ${plural(tracks.size, "skladba", "skladby", "skladieb")}"
        } else {
            "${tracks.size} ${plural(tracks.size, "skladba", "skladby", "skladieb")}"
        }
        val subtitleText = if (spec != null && spec.subtitle.isNotBlank()) {
            "${spec.subtitle} • $countPart"
        } else {
            countPart
        }

        CollectionDetail(
            id = "ge:$genre",
            kind = "Žáner",
            title = spec?.title ?: genre,
            subtitle = subtitleText,
            coverUrl = mergedAlbums.firstOrNull { it.imageUrl.isNotBlank() }?.imageUrl
                ?: tracks.firstOrNull()?.imageUrl.orEmpty(),
            metaLine = metaLine(tracks),
            tracks = tracks,
            albums = mergedAlbums
        )
    }

    // ---------------------------------------------------------------------------------------------
    // JSON -> models
    // ---------------------------------------------------------------------------------------------

    private fun songFrom(o: JSONObject): TrackItem {
        val id = o.optString("id")
        val suffix = o.optString("suffix").lowercase(Locale.ROOT)
        val bitRate = o.optInt("bitRate")
        val bitDepth = o.optInt("bitDepth")
        val samplingRate = o.optInt("samplingRate")
        val durationSec = o.optInt("duration")
        val albumId = o.optString("albumId")
        val lossless = suffix in LOSSLESS_SUFFIXES
        val cover = o.optString("coverArt")
            .ifBlank { if (albumId.isNotBlank()) "al-$albumId" else id }

        val badge = when {
            lossless && bitDepth > 0 -> "${suffix.uppercase(Locale.ROOT)} $bitDepth-BIT"
            lossless -> suffix.uppercase(Locale.ROOT)
            bitRate > 0 -> "$bitRate KBPS"
            else -> suffix.uppercase(Locale.ROOT)
        }
        val techParts = mutableListOf<String>()
        if (suffix.isNotBlank()) techParts += suffix.uppercase(Locale.ROOT)
        if (bitDepth > 0) techParts += "$bitDepth-bit"
        if (samplingRate > 0) techParts += "${formatKhz(samplingRate)} kHz"
        if (bitRate > 0) techParts += "$bitRate kbps"

        val plays = o.optInt("playCount")
        val cleanTitle = cleanDisplayTitle(o.optString("title").ifBlank { "Bez názvu" })
        var cleanArtist = cleanArtistName(o.optString("artist"))
        val cleanAlbum = cleanAlbumName(o.optString("album"))
        if (cleanArtist.isBlank() && cleanTitle.contains(" - ")) {
            val parts = cleanTitle.split(" - ", limit = 2)
            if (parts[0].trim().isNotBlank()) {
                cleanArtist = parts[0].trim()
            }
        }
        val finalArtist = cleanArtist.ifBlank { "Neznámy interpret" }

        val rgObj = o.optJSONObject("replayGain")
        val rgTrack = rgObj?.takeIf { it.has("trackGain") }?.optDouble("trackGain")?.takeIf { !it.isNaN() }?.toFloat()
        val rgAlbum = rgObj?.takeIf { it.has("albumGain") }?.optDouble("albumGain")?.takeIf { !it.isNaN() }?.toFloat()

        return TrackItem(
            id = id,
            title = cleanTitle,
            artist = finalArtist,
            album = cleanAlbum,
            duration = formatDuration(durationSec),
            badge = badge,
            imageUrl = coverUrl(cover, 360),
            playCount = if (plays > 0) "$plays prehratí" else null,
            isLiked = o.has("starred"),
            isHiResBadgeCyan = lossless,
            albumId = albumId,
            artistId = o.optString("artistId"),
            durationSec = durationSec,
            suffix = suffix,
            bitRate = bitRate,
            bitDepth = bitDepth,
            samplingRate = samplingRate,
            year = o.optInt("year"),
            coverArtId = cover,
            techLine = techParts.joinToString(" • "),
            replayGainTrackDb = rgTrack,
            replayGainAlbumDb = rgAlbum
        )
    }

    private fun albumFrom(o: JSONObject): AlbumItem {
        val id = o.optString("id")
        val cover = o.optString("coverArt").ifBlank { "al-$id" }
        val year = o.optInt("year")
        val songs = o.optInt("songCount")
        val dur = o.optInt("duration")
        val rawArtist = cleanArtistName(o.optString("artist"))
        val subtitle = listOf(rawArtist, if (year > 0) year.toString() else "")
            .filter { it.isNotBlank() }.joinToString(" • ")
        val spec = buildString {
            if (songs > 0) append("$songs ${plural(songs, "skladba", "skladby", "skladieb")}")
            if (dur > 0) {
                if (isNotEmpty()) append(" • ")
                append(formatTotal(dur))
            }
        }
        return AlbumItem(
            id = "al:$id",
            title = cleanDisplayTitle(o.optString("name").ifBlank { o.optString("title") }.ifBlank { "Bez názvu" }),
            subtitle = subtitle,
            techSpec = spec,
            badge = "",
            imageUrl = coverUrl(cover, 240),
            coverArtId = cover
        )
    }

    private fun artistFrom(o: JSONObject): ArtistItem {
        val id = o.optString("id")
        val albums = o.optInt("albumCount")
        val cover = o.optString("coverArt").ifBlank { "ar-$id" }
        return ArtistItem(
            id = "ar:$id",
            name = o.optString("name").ifBlank { "Neznámy interpret" },
            trackCount = if (albums > 0) "$albums ${plural(albums, "album", "albumy", "albumov")}" else "",
            imageUrl = coverUrl(cover, 240),
            coverArtId = cover
        )
    }

    private fun playlistFrom(o: JSONObject): PlaylistItem {
        val id = o.optString("id")
        val songs = o.optInt("songCount")
        val dur = o.optInt("duration")
        val cover = o.optString("coverArt").ifBlank { "pl-$id" }
        val owner = o.optString("owner")
        return PlaylistItem(
            id = "pl:$id",
            title = o.optString("name").ifBlank { "Bez názvu" },
            subtitle = if (owner.isNotBlank()) owner else o.optString("comment"),
            trackCount = "$songs ${plural(songs, "skladba", "skladby", "skladieb")}",
            durationOrExtra = if (dur > 0) formatTotal(dur) else "",
            imageUrl = coverUrl(cover, 240),
            coverArtId = cover
        )
    }

    private fun metaLine(tracks: List<TrackItem>): String {
        if (tracks.isEmpty()) return "Žiadne skladby"
        val total = tracks.sumOf { it.durationSec }
        val count = "${tracks.size} ${plural(tracks.size, "skladba", "skladby", "skladieb")}"
        return if (total > 0) "$count • ${formatTotal(total)}" else count
    }

    companion object {
        const val API_VERSION = "1.16.1"
        const val CLIENT_NAME = "SoundWave"

        private val LOSSLESS_SUFFIXES = setOf("flac", "alac", "wav", "aiff", "aif", "ape", "wv", "dsf", "dff")
        private val ARTIST_FEAT_SPLIT_REGEX = Regex("(?i)\\s+(feat\\.?|ft\\.?|with|vs\\.?)\\s+|[,;/&]")

        /**
         * Normalizes user-entered server addresses:
         * - Public domains without scheme default to `https://` so auth tokens aren't sent in cleartext.
         * - Private LAN / Tailscale / localhost / `.local` hosts default to `http://`.
         * - Explicit `http://` or `https://` is always preserved.
         */
        fun normalizeUrl(input: String): String {
            var s = input.trim()
            if (s.isEmpty()) return ""
            if (!s.startsWith("http://", ignoreCase = true) && !s.startsWith("https://", ignoreCase = true)) {
                val hostPart = s.substringBefore('/').substringBefore(':').lowercase(Locale.ROOT)
                val scheme = if (isLocalOrPrivateHost(hostPart)) "http" else "https"
                s = "$scheme://$s"
            }
            return s.trimEnd('/')
        }

        private fun isLocalOrPrivateHost(host: String): Boolean {
            if (host == "localhost" || host == "127.0.0.1" || host.endsWith(".local") || host.endsWith(".lan") || host.endsWith(".home")) {
                return true
            }
            val octets = host.split('.')
            if (octets.size == 4 && octets.all { it.toIntOrNull() in 0..255 }) {
                val a = octets[0].toInt()
                val b = octets[1].toInt()
                return a == 10 ||
                    a == 127 ||
                    (a == 192 && b == 168) ||
                    (a == 172 && b in 16..31) ||
                    (a == 100 && b in 64..127)
            }
            return false
        }

        /** Removes tokenized Subsonic query credentials before persisting URLs to local storage. */
        fun sanitizeStoredUrl(url: String): String {
            if (url.isBlank()) return ""
            return if (url.contains("/rest/", ignoreCase = true) &&
                (url.contains("t=") || url.contains("&s="))
            ) {
                ""
            } else {
                url
            }
        }

        fun md5(input: String): String {
            val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun newSalt(): String {
            val bytes = ByteArray(8)
            SecureRandom().nextBytes(bytes)
            return bytes.joinToString("") { "%02x".format(it) }
        }

        /** Computes the token for the salted-token auth scheme. */
        fun tokenFor(password: String, salt: String): String = md5(password + salt)
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

// -------------------------------------------------------------------------------------------------
// Helpers shared with the UI / ViewModel
// -------------------------------------------------------------------------------------------------

/** The Subsonic JSON uses either an array or (rarely) a single object, or omits the key. */
private fun JSONObject.arr(key: String): List<JSONObject> {
    return when (val v = opt(key)) {
        is JSONArray -> (0 until v.length()).mapNotNull { v.optJSONObject(it) }
        is JSONObject -> listOf(v)
        else -> emptyList()
    }
}

fun formatDuration(totalSec: Int): String {
    if (totalSec <= 0) return "0:00"
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

fun formatMs(ms: Long): String = formatDuration((ms / 1000L).toInt())

/** "3 h 12 min" / "47 min" */
fun formatTotal(totalSec: Int): String {
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    return when {
        h > 0 -> "$h h $m min"
        m > 0 -> "$m min"
        else -> "$totalSec s"
    }
}

private fun formatKhz(samplingRate: Int): String {
    return if (samplingRate % 1000 == 0) (samplingRate / 1000).toString()
    else String.format(Locale.US, "%.1f", samplingRate / 1000.0)
}

/** Slovak plural: 1 skladba, 2-4 skladby, 5+ skladieb. */
fun plural(n: Int, one: String, few: String, many: String): String = when {
    n == 1 -> one
    n in 2..4 -> few
    else -> many
}

/** Albums and artists can be shown in the same list rows as playlists. */
fun AlbumItem.toRow(): PlaylistItem = PlaylistItem(
    id = id,
    title = title,
    subtitle = subtitle,
    trackCount = techSpec,
    imageUrl = imageUrl,
    coverArtId = coverArtId
)

fun ArtistItem.toRow(): PlaylistItem = PlaylistItem(
    id = id,
    title = name,
    subtitle = "Interpret",
    trackCount = trackCount,
    imageUrl = imageUrl,
    coverArtId = coverArtId
)
