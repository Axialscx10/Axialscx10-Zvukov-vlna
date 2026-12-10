package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SoundWave", appName)
  }

  @Test
  fun `playback position and queue are saved and restored properly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = com.example.data.SettingsStore(context)
    val track = com.example.data.TrackItem(
      id = "track_123",
      title = "Midnight City",
      artist = "M83",
      album = "Hurry Up, We're Dreaming",
      duration = "4:03",
      badge = "FLAC 24-bit",
      imageUrl = "https://example.com/cover.jpg",
      durationSec = 243
    )

    store.savePlaybackState(track, 125000L, listOf(track), 0)

    val restoredTrack = store.loadLastTrack()
    assertEquals("track_123", restoredTrack?.id)
    assertEquals("Midnight City", restoredTrack?.title)
    assertEquals(125000L, store.loadLastPositionMs())

    store.savePositionOnly(130000L)
    assertEquals(130000L, store.loadLastPositionMs())
  }

  @Test
  fun `history persistence tracks played songs and allows clearing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = com.example.data.SettingsStore(context)
    store.clearHistory()

    val t1 = com.example.data.TrackItem(id = "1", title = "Song 1", artist = "Artist 1", album = "A1", duration = "3:00", badge = "MP3", imageUrl = "")
    val t2 = com.example.data.TrackItem(id = "2", title = "Song 2", artist = "Artist 2", album = "A2", duration = "3:30", badge = "FLAC", imageUrl = "")

    store.addTrackToHistory(t1)
    store.addTrackToHistory(t2)

    val history = store.loadHistory()
    assertEquals(2, history.size)
    assertEquals("2", history[0].id)
    assertEquals("1", history[1].id)

    store.clearHistory()
    assertEquals(0, store.loadHistory().size)
  }

  @Test
  fun `widget state update works properly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.widget.SoundWaveWidgetProvider.updateWidgetState(context, "Midnight City", "M83", true)
  }

  @Test
  fun `multi-language localization bundles provide valid translations`() {
    val sk = com.example.data.AppStrings.forLanguage("sk")
    val en = com.example.data.AppStrings.forLanguage("en")
    val de = com.example.data.AppStrings.forLanguage("de")
    val cs = com.example.data.AppStrings.forLanguage("cs")
    val fallback = com.example.data.AppStrings.forLanguage("SYSTEM", systemLocaleOverride = "fr")

    assertEquals("Domov", sk.navHome)
    assertEquals("Home", en.navHome)
    assertEquals("Start", de.navHome)
    assertEquals("Domů", cs.navHome)
    assertEquals("Home", fallback.navHome)

    assertEquals("Nastavení", cs.navSettings)
    assertEquals("Einstellungen", de.navSettings)
    assertEquals("Alle", de.localizeChip("Všetko"))
    assertEquals("All", en.localizeChip("Všetko"))

    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.ui.SoundWaveViewModel(app)
    vm.setAppLanguage("de")
    assertEquals("de", vm.uiState.value.appLanguage)
    assertEquals("Einstellungen", vm.uiState.value.strings.navSettings)
    vm.setAppLanguage("en")
    assertEquals("en", vm.uiState.value.appLanguage)
    assertEquals("Settings", vm.uiState.value.strings.navSettings)
  }

  @Test
  fun `viewModel initializes without throwing exception`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.ui.SoundWaveViewModel(app)
    org.junit.Assert.assertNotNull(vm.uiState.value)
    assertEquals("TESLA_VU", vm.uiState.value.tvVisualizerModeId)
    assertTrue(vm.uiState.value.prefetchNextTracksEnabled)
    assertFalse(vm.uiState.value.cellularTranscodingEnabled)
  }

  @Test
  fun `normalizeUrl defaults public hosts to https and LAN IPs to http`() {
    assertEquals("https://hudba.beamvid.com", com.example.data.SubsonicApi.normalizeUrl("hudba.beamvid.com/"))
    assertEquals("http://192.168.68.66:4533", com.example.data.SubsonicApi.normalizeUrl("192.168.68.66:4533"))
    assertEquals("http://100.67.160.126:4533", com.example.data.SubsonicApi.normalizeUrl("100.67.160.126:4533"))
    assertEquals("http://hudba.beamvid.com", com.example.data.SubsonicApi.normalizeUrl("http://hudba.beamvid.com"))
  }

  @Test
  fun `token urls are stripped on persist and cleared on logout`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = com.example.data.SettingsStore(context)
    val tokenizedCover = "https://hudba.beamvid.com/rest/getCoverArt.view?u=vlado&t=secret123&s=salt99&id=al-1&size=360"
    val track = com.example.data.TrackItem(
      id = "t1",
      title = "Song",
      artist = "Band",
      album = "Album",
      duration = "3:00",
      badge = "FLAC",
      imageUrl = tokenizedCover,
      coverArtId = "al-1",
      durationSec = 180
    )
    store.saveCredentials(com.example.data.SavedCredentials("https://hudba.beamvid.com", "vlado", "secret123", "salt99"))
    store.savePlaybackState(track, 5000L, listOf(track), 0)
    store.addTrackToHistory(track)

    val loaded = store.loadLastTrack()
    assertEquals("", loaded?.imageUrl)
    assertEquals("al-1", loaded?.coverArtId)

    store.clearCredentials()
    assertNull(store.loadCredentials())
    assertNull(store.loadLastTrack())
    assertTrue(store.loadHistory().isEmpty())
    assertTrue(store.loadLastQueue().isEmpty())
  }

  @Test
  fun `audio effects manager handles single preamp, band mapping, sub-bass shelf, and flat bypass`() {
    val fx = com.example.playback.AudioEffectsManager
    fx.resetForTest()
    try {
      // Out of the box, EQ is OFF -> pure bit-transparent bypass and unity player volume
      assertFalse(fx.needsDspAttachment())
      assertEquals(1.0f, fx.computePlayerVolume(), 0.001f)

      // Enable master EQ with flat curve and negative preamp -> bypassed AudioEffect, single volume attenuation in ExoPlayer
      fx.setMasterEnabled(true)
      fx.setBands(List(10) { 0f }, -6f)
      assertFalse(fx.needsDspAttachment())
      val vol = fx.computePlayerVolume()
      assertTrue("Expected ~0.501 but was $vol", abs(vol - 0.5012f) < 0.02f)

      // Boosting an EQ band activates DSP attachment
      val boostedBands = listOf(8f, 0f, 0f, 0f, 6f, 0f, 0f, 0f, 0f, 0f)
      fx.setBands(boostedBands, 0f)
      assertTrue(fx.needsDspAttachment())

      // Turning master OFF without positive ReplayGain returns cleanly to bypass
      fx.setMasterEnabled(false)
      assertFalse(fx.needsDspAttachment())
      fx.setMasterEnabled(true)

      // All 10 UI bands (including 31 Hz & 500 Hz) contribute into a 5-band HW EQ
      val hwFreqs = floatArrayOf(60f, 230f, 910f, 3600f, 14000f)
      val mapped = fx.mapUiBandsToHwBands(boostedBands, hwFreqs, subBassDb = 0f, spatial = false)
      assertTrue("Expected 31Hz to boost first HW band, got ${mapped[0]}", mapped[0] > 2.0f)
      assertTrue("Expected 500Hz to lift 910Hz HW band, got ${mapped[2]}", mapped[2] > 1.0f)

      // Poweramp-style "Jemné basy" preset is available with exact clean curve
      val softBass = com.example.data.SoundWaveCatalog.eqPresets["Jemné basy"]
      assertEquals(listOf(3.0f, 3.0f, 3.0f, 0.0f, -3.0f, -3.0f, 0.0f, 0.0f, 0.0f, 0.0f), softBass)

      // On Android TV output, DynamicsProcessing is bypassed so HDMI/ARC HALs never mute audio
      fx.setTvOutput(true)
      fx.attachAudioSession(42)
      assertFalse(fx.activeEngineLabel().contains("DynamicsProcessing"))
    } finally {
      fx.resetForTest()
    }
  }

  @Test
  fun `catalog cache persists home snapshot without tokens and rehydrates with current api`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val cache = com.example.data.CatalogCacheStore(context)
    cache.clearAll()
    val api = com.example.data.SubsonicApi("https://hudba.beamvid.com", "vlado", "tok1", "sal1")
    val track = com.example.data.TrackItem(
      id = "tr-1",
      title = "Track",
      artist = "HammerFall",
      album = "Legacy",
      duration = "4:00",
      badge = "FLAC",
      imageUrl = api.coverUrl("al-77"),
      coverArtId = "al-77",
      durationSec = 240
    )
    cache.saveHome(
      api.baseUrl,
      api.username,
      com.example.data.CachedHomeSnapshot(
        quickPicks = listOf(track),
        listenAgain = emptyList(),
        newest = emptyList(),
        genres = listOf(com.example.data.GenreItem("Power Metal", 50)),
        playlists = emptyList()
      )
    )
    val loaded = cache.loadHome(api)
    org.junit.Assert.assertNotNull(loaded)
    assertEquals(1, loaded!!.quickPicks.size)
    assertEquals("al-77", loaded.quickPicks[0].coverArtId)
    assertTrue(loaded.quickPicks[0].imageUrl.contains("t=tok1"))
    cache.clearAll()
  }

  @Test
  fun `audio meter bus calibrates rms dbfs and tracks resets cleanly`() {
    val bus = com.example.playback.AudioMeterBus
    bus.resetLevels()
    try {
      assertEquals(com.example.playback.AudioMeterBus.VU_MIN_DB, bus.rmsToVuDb(0f), 0.001f)
      assertEquals(0f, bus.rmsToVuDb(0.375837f), 0.1f) // -8.5 dBFS = 0 VU
      assertEquals(-5.5f, bus.rmsToVuDb(0.199526f), 0.15f) // -14 dBFS = -5.5 VU
      assertTrue(bus.rmsToVuDb(2.0f) <= com.example.playback.AudioMeterBus.VU_MAX_DB + 0.51f)
      assertEquals(11, com.example.ui.components.TvVisualizerMode.entries.size)

      val testBands = FloatArray(16) { idx -> (idx + 1) / 20f }
      bus.publish(leftRms = 0.2f, rightRms = 0.1f, leftPeak = 0.85f, rightPeak = 0.4f, bands16 = testBands)

      val outBands = FloatArray(16)
      val snap = bus.readSnapshot(outBands)
      assertTrue(snap.isActive)
      assertTrue(snap.leftVuDb > snap.rightVuDb)
      assertEquals(testBands[0], outBands[0], 0.001f)
      assertEquals(testBands[15], outBands[15], 0.001f)

      bus.resetLevels()
      val afterReset = bus.readSnapshot(outBands)
      assertFalse(afterReset.isActive)
      assertEquals(com.example.playback.AudioMeterBus.VU_MIN_DB, afterReset.leftVuDb, 0.001f)
      assertEquals(0f, outBands[0], 0.001f)
    } finally {
      bus.resetLevels()
    }
  }

  @Test
  @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
  fun `metering audio processor passes pcm through bit-for-bit and publishes live levels`() {
    val bus = com.example.playback.AudioMeterBus
    bus.resetLevels()
    val processor = com.example.playback.MeteringAudioProcessor()
    try {
      val fmt = androidx.media3.common.audio.AudioProcessor.AudioFormat(
        48_000,
        2,
        androidx.media3.common.C.ENCODING_PCM_16BIT
      )
      val configured = processor.configure(fmt)
      assertEquals(fmt, configured)
      processor.flush()

      val frames = 2048
      val input = java.nio.ByteBuffer.allocateDirect(frames * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN)
      val originalBytes = ByteArray(frames * 4)
      for (i in 0 until frames) {
        val sample = (kotlin.math.sin(2.0 * kotlin.math.PI * 1000.0 * i / 48_000.0) * 16_000.0).toInt().toShort()
        input.putShort(sample)
        input.putShort(sample)
      }
      input.flip()
      input.duplicate().get(originalBytes)

      processor.queueInput(input)
      val output = processor.output
      val outBytes = ByteArray(output.remaining())
      output.get(outBytes)

      org.junit.Assert.assertArrayEquals(originalBytes, outBytes)
      val bands = FloatArray(16)
      val snap = bus.readSnapshot(bands)
      assertTrue("Expected AudioMeterBus active after 2048 PCM frames", snap.isActive)
      assertTrue("Expected mid/high 1kHz band energy > 0.1f, got ${bands[7]}", bands[7] > 0.1f)
    } finally {
      processor.reset()
      bus.resetLevels()
    }
  }

  @Test
  fun `tesla vu angle mapping and ballistics remain monotonic and bounded`() {
    val aMin = com.example.ui.components.vuDbToAngleDeg(-20f)
    val aMid = com.example.ui.components.vuDbToAngleDeg(-3f)
    val aZero = com.example.ui.components.vuDbToAngleDeg(0f)
    val aMax = com.example.ui.components.vuDbToAngleDeg(3f)
    assertTrue(aMin < aMid && aMid < aZero && aZero < aMax)
    assertEquals(-44f, aMin, 0.01f)
    assertEquals(23f, aZero, 0.01f)
    assertEquals(44f, aMax, 0.01f)

    var needle = -20f
    repeat(10) {
      val prev = needle
      needle = com.example.ui.components.stepVuNeedle(needle, 0f, 0.016f)
      assertFalse(needle.isNaN())
      assertTrue(needle > prev && needle <= 0.01f)
    }
    repeat(10) {
      val prev = needle
      needle = com.example.ui.components.stepVuNeedle(needle, -20f, 0.016f)
      assertTrue(needle < prev && needle >= -20f)
    }
  }

  @Test
  fun `media cache keys are deterministic and distinct across transcode profiles`() {
    val rawKey1 = com.example.playback.MediaCacheManager.buildTrackCacheKey("song42", "raw", null)
    val rawKey2 = com.example.playback.MediaCacheManager.buildTrackCacheKey("song42", null, 0)
    val mp3Key = com.example.playback.MediaCacheManager.buildTrackCacheKey("song42", "mp3", 320)
    val opusKey = com.example.playback.MediaCacheManager.buildTrackCacheKey("song42", "opus", 192)

    assertEquals(rawKey1, rawKey2)
    assertTrue(rawKey1 != mp3Key && mp3Key != opusKey)
  }

  @Test
  fun `sliceQueueWindow preserves preceding album tracks when starting mid-album`() {
    val albumTracks = (1..12).map { idx ->
      com.example.data.TrackItem(id = "t$idx", title = "Track $idx", artist = "Band", album = "Album", duration = "3:30", badge = "FLAC", imageUrl = "")
    }
    val (smallWindow, smallIdx) = com.example.ui.sliceQueueWindow(albumTracks, startIndex = 4, maxSize = 100)
    assertEquals(12, smallWindow.size)
    assertEquals(4, smallIdx)
    assertEquals("t1", smallWindow.first().id)

    val bigList = (1..150).map { idx ->
      com.example.data.TrackItem(id = "b$idx", title = "Track $idx", artist = "Band", album = "Big", duration = "3:30", badge = "FLAC", imageUrl = "")
    }
    val (largeWindow, largeIdx) = com.example.ui.sliceQueueWindow(bigList, startIndex = 50, maxSize = 100)
    assertEquals(100, largeWindow.size)
    assertEquals(20, largeIdx)
    assertEquals("b51", largeWindow[largeIdx].id)
    assertEquals("b31", largeWindow.first().id)
  }

  @Test
  fun `audio meter bus publishes and clears stereo waveforms safely`() {
    val bus = com.example.playback.AudioMeterBus
    bus.resetLevels()
    val outL = FloatArray(com.example.playback.AudioMeterBus.WAVEFORM_SIZE) { 0.5f }
    val outR = FloatArray(com.example.playback.AudioMeterBus.WAVEFORM_SIZE) { -0.5f }
    try {
      assertFalse(bus.readWaveform(outL, outR))
      assertEquals(0f, outL[0], 0.001f)
      assertEquals(0f, outR[0], 0.001f)

      val inL = FloatArray(com.example.playback.AudioMeterBus.WAVEFORM_SIZE) { i ->
        if (i == 0) 2.5f else kotlin.math.sin(i * 0.25).toFloat()
      }
      val inR = FloatArray(com.example.playback.AudioMeterBus.WAVEFORM_SIZE) { i ->
        if (i == 0) -2.5f else kotlin.math.cos(i * 0.25).toFloat()
      }
      bus.publish(
        leftRms = 0.25f,
        rightRms = 0.20f,
        leftPeak = 0.8f,
        rightPeak = 0.7f,
        bands16 = FloatArray(16) { 0.2f },
        waveLeft = inL,
        waveRight = inR
      )

      assertTrue(bus.readWaveform(outL, outR))
      assertEquals(1.0f, outL[0], 0.001f)
      assertEquals(-1.0f, outR[0], 0.001f)
      assertEquals(inL[17], outL[17], 0.001f)
      assertEquals(inR[17], outR[17], 0.001f)

      bus.resetLevels()
      assertFalse(bus.readWaveform(outL, outR))
      assertEquals(0f, outL[17], 0.001f)
    } finally {
      bus.resetLevels()
    }
  }

  @Test
  @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
  fun `metering audio processor captures zero-crossing aligned stereo waveform`() {
    val bus = com.example.playback.AudioMeterBus
    bus.resetLevels()
    val processor = com.example.playback.MeteringAudioProcessor()
    try {
      val fmt = androidx.media3.common.audio.AudioProcessor.AudioFormat(
        48_000,
        2,
        androidx.media3.common.C.ENCODING_PCM_16BIT
      )
      processor.configure(fmt)
      processor.flush()

      val frames = 2048
      val input = java.nio.ByteBuffer.allocateDirect(frames * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN)
      val originalBytes = ByteArray(frames * 4)
      for (i in 0 until frames) {
        val sampleL = (kotlin.math.sin(2.0 * kotlin.math.PI * 1000.0 * i / 48_000.0) * 18_000.0).toInt().toShort()
        val sampleR = (kotlin.math.sin(2.0 * kotlin.math.PI * 500.0 * i / 48_000.0) * 12_000.0).toInt().toShort()
        input.putShort(sampleL)
        input.putShort(sampleR)
      }
      input.flip()
      input.duplicate().get(originalBytes)

      processor.queueInput(input)
      val output = processor.output
      val outBytes = ByteArray(output.remaining())
      output.get(outBytes)
      org.junit.Assert.assertArrayEquals(originalBytes, outBytes)

      val wL = FloatArray(com.example.playback.AudioMeterBus.WAVEFORM_SIZE)
      val wR = FloatArray(com.example.playback.AudioMeterBus.WAVEFORM_SIZE)
      assertTrue(bus.readWaveform(wL, wR))
      // Triggered on rising zero-crossing of L -> starts positive or near zero and rises on next point
      assertTrue("Expected rising zero-crossing on wL[0..1], got ${wL[0]} -> ${wL[1]}", wL[1] > wL[0] && wL[0] >= 0f)
      assertTrue("Expected non-trivial L waveform energy", wL.maxOf { kotlin.math.abs(it) } > 0.4f)
      assertTrue("Expected non-trivial R waveform energy", wR.maxOf { kotlin.math.abs(it) } > 0.25f)
    } finally {
      processor.reset()
      bus.resetLevels()
    }
  }

  @Test
  fun `disco club uses full-bleed canvas mode while studio decks keep analog flag`() {
    assertFalse(com.example.ui.components.TvVisualizerMode.DISCO_CLUB.isAnalogDeck)
    assertTrue(com.example.ui.components.TvVisualizerMode.TESLA_VU.isAnalogDeck)
    assertTrue(com.example.ui.components.TvVisualizerMode.MCINTOSH_BLUE.isAnalogDeck)
    assertTrue(com.example.ui.components.TvVisualizerMode.REEL_TO_REEL.isAnalogDeck)
  }

  @Test
  fun `subsonic cover allows 800px and stream avoids estimateContentLength for transcodes`() {
    val api = com.example.data.SubsonicApi("https://hudba.beamvid.com", "vlado", "tok", "salt")
    assertTrue(api.coverUrl("al-99", 800).contains("size=800"))
    assertTrue(api.streamUrl("tr-1", "raw", null).contains("estimateContentLength=true"))
    assertFalse(api.streamUrl("tr-1", "opus", 192).contains("estimateContentLength=true"))
    assertFalse(api.streamUrl("tr-1", "mp3", 320).contains("estimateContentLength=true"))
  }
}
