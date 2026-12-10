package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HdrStrong
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SpatialAudio
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.SsidChart
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.SoundWaveCatalog
import com.example.playback.AudioEffectsManager
import com.example.ui.SoundWaveUiState
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnSecondary
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.OutlineVariant
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixedDim
import com.example.ui.theme.Surface
import com.example.ui.theme.SurfaceBright
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.Tertiary
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    uiState: SoundWaveUiState,
    onPreampChange: (Float) -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onResetFlat: () -> Unit,
    onInvertBands: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggleAutoGain: (Boolean) -> Unit,
    onToggleMaster: (Boolean) -> Unit = {}
) {
    val s = LocalAppStrings.current
    val activeCurveBands = remember(
        uiState.eqMasterEnabled,
        uiState.eqBands
    ) {
        if (uiState.eqMasterEnabled) {
            AudioEffectsManager.computeEffectiveTenBands(
                uiBands = uiState.eqBands,
                subBassDb = 0f,
                spatial = false
            ).toList()
        } else {
            List(10) { 0f }
        }
    }
    val dspEngineLabel by AudioEffectsManager.engineLabelFlow.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .testTag("equalizer_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hlavný zvukový procesor & Celková hlasitosť (Pre-amp)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerLow)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .shadow(6.dp, CircleShape, spotColor = if (uiState.eqMasterEnabled) Primary else OutlineVariant)
                                    .clip(CircleShape)
                                    .background(if (uiState.eqMasterEnabled) Primary else OutlineVariant)
                            )
                            Column {
                                Text(
                                    text = s.t("Úprava zvuku a hlasitosti", "Sound & Volume Processing", "Klang- & Lautstärkebearbeitung", "Úprava zvuku a hlasitosti"),
                                    color = OnSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dspEngineLabel,
                                    color = if (uiState.eqMasterEnabled) Secondary else OnSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SurfaceContainerHigh)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (uiState.eqMasterEnabled) {
                                        s.t("AKTÍVNE", "ACTIVE", "AKTIV", "AKTIVNÍ")
                                    } else {
                                        s.t("VYPNUTÉ", "OFF", "AUS", "VYPNUTO")
                                    },
                                    color = if (uiState.eqMasterEnabled) Secondary else OnSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Switch(
                                checked = uiState.eqMasterEnabled,
                                onCheckedChange = onToggleMaster,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Primary,
                                    uncheckedThumbColor = OnSurfaceVariant,
                                    uncheckedTrackColor = SurfaceContainerHighest
                                )
                            )
                        }
                    }

                    // Master Pre-amp
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainer)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = s.t("Celkové zosilnenie hlasitosti (Pre-amp)", "Master Pre-amp Gain", "Gesamtverstärkung (Pre-Amp)", "Celkové zesílení hlasitosti (Pre-amp)"),
                                    color = OnSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val preampFormatted = String.format(
                                Locale.US,
                                "%s%.1f dB",
                                if (uiState.preampDb > 0f) "+" else "",
                                uiState.preampDb
                            )
                            Text(
                                text = preampFormatted,
                                color = Primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = s.t(
                                "Posuň doprava (+dB) pre zosilnenie tichých skladieb. Ak pri silných basoch počuješ chrčanie reproduktora, posuň mierne doľava (-dB).",
                                "Slide right (+dB) to boost quiet tracks. If heavy bass causes speaker distortion, lower slightly (-dB).",
                                "Nach rechts (+dB) ziehen für lautere Wiedergabe. Bei Verzerrungen durch starken Bass leicht nach links (-dB) stellen.",
                                "Posuň doprava (+dB) pro zesílení tichých skladeb. Pokud při silných basech slyšíš chrčení, posuň mírně doleva (-dB)."
                            ),
                            color = OnSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        Slider(
                            value = uiState.preampDb,
                            onValueChange = onPreampChange,
                            valueRange = -12f..12f,
                            colors = SliderDefaults.colors(
                                thumbColor = Primary,
                                activeTrackColor = Primary,
                                inactiveTrackColor = SurfaceContainerHighest
                            ),
                            modifier = Modifier.height(32.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.t("-12 dB (Stlmiť proti chrčaniu)", "-12 dB (Prevent clipping)", "-12 dB (Clip-Schutz)", "-12 dB (Ztlumit)"), color = OnSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(s.t("0 dB (Normál)", "0 dB (Normal)", "0 dB (Normal)", "0 dB (Normální)"), color = Primary, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(s.t("+12 dB (Zosilniť)", "+12 dB (Boost)", "+12 dB (Verstärken)", "+12 dB (Zesílit)"), color = OnSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. Interactive Dynamic Frequency Curve Display
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerLow)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SsidChart,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.t("Frekvenčná odozva", "Frequency Response", "Frequenzgang", "Frekvenční odezva"),
                                color = OnSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Secondary)
                            )
                            Text(
                                text = s.t("Akustická krivka v reálnom čase", "Real-time acoustic curve", "Echtzeit-Klangkurve", "Akustická křivka v reálném čase"),
                                color = OnSurfaceVariant,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerLowest)
                            .padding(8.dp)
                    ) {
                        FrequencyResponseCurveCanvas(
                            bands = activeCurveBands,
                            modifier = Modifier.fillMaxSize()
                        )

                        // dB Axis Markers
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("+12 dB", color = OnSurfaceVariant.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("+6 dB", color = OnSurfaceVariant.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("0 dB", color = Primary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            Text("-6 dB", color = OnSurfaceVariant.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("-12 dB", color = OnSurfaceVariant.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        // Frequency Axis Markers
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(start = 32.dp, end = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("20 Hz", "100 Hz", "1 kHz", "10 kHz", "20 kHz").forEach { freq ->
                                Text(
                                    text = freq,
                                    color = OnSurfaceVariant.copy(alpha = 0.7f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 3. 10-Band Graphic Equalizer Faders
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerLow)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.equalizerTitle,
                                color = OnSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.t(
                                    "Vľavo (31–125 Hz) = Basy • Stred (250–4k) = Gitary a spev • Vpravo (8k–16k) = Výšky a činely",
                                    "Left (31–125 Hz) = Bass • Mid (250–4k) = Guitars & vocals • Right (8k–16k) = Treble & cymbals",
                                    "Links (31–125 Hz) = Bass • Mitte (250–4k) = Gitarren & Gesang • Rechts (8k–16k) = Höhen",
                                    "Vlevo (31–125 Hz) = Basy • Střed (250–4k) = Kytary a zpěv • Vpravo (8k–16k) = Výšky a činely"
                                ),
                                color = OnSurfaceVariant,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SurfaceContainerHigh)
                                    .clickable { onResetFlat() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("eq_flat_reset_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HorizontalRule,
                                    contentDescription = null,
                                    tint = OnSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = s.t("Vynulovať (0 dB)", "Flat (0 dB)", "Nullen (0 dB)", "Vynulovat (0 dB)"),
                                    color = OnSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SurfaceContainerHigh)
                                    .clickable { onInvertBands() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("eq_invert_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = null,
                                    tint = OnSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = s.t("Otočiť", "Invert", "Umkehren", "Otočit"),
                                    color = OnSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // 10 Vertical Sliders Shelf
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SoundWaveCatalog.eqBands.forEach { bandInfo ->
                            val value = uiState.eqBands.getOrElse(bandInfo.index) { 0f }
                            VerticalEqBandFader(
                                freqLabel = bandInfo.freqLabel,
                                subLabel = bandInfo.subLabel,
                                valueDb = value,
                                onValueChange = { newDb -> onBandChange(bandInfo.index, newDb) }
                            )
                        }
                    }
                }
            }

            // 4. Presets (Zvukové predvoľby)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Equalizer,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.t("Zvukové predvoľby (Presets)", "Sound Presets", "Klang-Voreinstellungen", "Zvukové předvolby (Presets)"),
                                color = OnSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presetIcons = mapOf(
                            "Audiofil Flat (Referenčný)" to Icons.Default.Straighten,
                            "Jemné basy" to Icons.Default.Equalizer,
                            "Power Metal / Heavy Metal" to Icons.Default.ElectricBolt,
                            "Synthwave / Retrowave" to Icons.Default.GraphicEq,
                            "Elektronika & Bass Boost" to Icons.Default.ElectricBolt,
                            "Vokály & Akustika" to Icons.Default.Mic,
                            "Nočné počúvanie (Loudness)" to Icons.Default.Nightlight
                        )

                        SoundWaveCatalog.eqPresets.keys.forEach { presetName ->
                            val isSelected = uiState.activePresetName == presetName
                            val displayPreset = when (presetName) {
                                "Jemné basy" -> s.t("Jemné basy", "Soft Bass", "Sanfter Bass", "Jemné basy")
                                "Elektronika & Bass Boost" -> s.t("Elektronika & Bass Boost", "Electronic & Bass Boost", "Elektronik & Bass-Boost", "Elektronika & Bass Boost")
                                "Audiofil Flat (Referenčný)" -> s.t("Audiofil Flat (Referenčný)", "Audiophile Flat (Reference)", "Audiophil Flat (Referenz)", "Audiofil Flat (Referenční)")
                                "Vokály & Akustika" -> s.t("Vokály & Akustika", "Vocals & Acoustic", "Gesang & Akustik", "Vokály & Akustika")
                                "Nočné počúvanie (Loudness)" -> s.t("Nočné počúvanie (Loudness)", "Late Night (Loudness)", "Nachtmodus (Loudness)", "Noční poslech (Loudness)")
                                else -> presetName
                            }
                            Row(
                                modifier = Modifier
                                    .then(
                                        if (isSelected) {
                                            Modifier.shadow(10.dp, RoundedCornerShape(50), spotColor = PrimaryContainer)
                                        } else Modifier
                                    )
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isSelected) Primary else SurfaceContainerHigh)
                                    .clickable { onSelectPreset(presetName) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = presetIcons[presetName] ?: Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = if (isSelected) OnPrimary else OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = displayPreset,
                                    color = if (isSelected) OnPrimary else OnSurface,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                )
                            }
                        }

                    }
                }
            }

            // 5. Vylepšenia zvuku (Basy, Priestorový zvuk, Ochrana pred chrčaním, Slúchadlá)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerLow)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.t("Ďalšie nastavenia zvuku", "Audio Enhancements", "Weitere Klangeinstellungen", "Další nastavení zvuku"),
                            color = OnSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Auto-Gain & Limiter Toggle
                    EnhancementToggleCard(
                        icon = Icons.Default.Shield,
                        iconTint = Primary,
                        title = s.t("Ochrana proti chrčaniu (Limiter + Auto-Gain)", "Anti-Clipping Protection (Limiter + Auto-Gain)", "Übersteuerungsschutz (Limiter + Auto-Gain)", "Ochrana proti chrčení (Limiter + Auto-Gain)"),
                        subtitle = s.t(
                            "Odporúčané zapnúť: dynamický obmedzovač špičiek zabráni skresleniu pri silných basoch",
                            "Recommended: dynamic peak limiter prevents distortion during heavy bass",
                            "Empfohlen: Dynamischer Spitzenbegrenzer verhindert Verzerrungen bei starkem Bass",
                            "Doporučeno zapnout: dynamický omezovač špiček zabrání zkreslení při silných basech"
                        ),
                        checked = uiState.autoGainEnabled,
                        onCheckedChange = onToggleAutoGain
                    )
                }
            }
        }

    }
}

@Composable
private fun FrequencyResponseCurveCanvas(
    bands: List<Float>,
    modifier: Modifier = Modifier
) {
    val canvasOnSurface = OnSurface
    val canvasPrimary = Primary
    val canvasPrimaryContainer = PrimaryContainer
    val canvasSecondaryContainer = SecondaryContainer
    val canvasTertiary = Tertiary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val centerY = h / 2f

        // Subtle Grid Lines
        val rows = 4
        val cols = 9
        for (r in 1 until rows) {
            val y = (h / rows) * r
            drawLine(
                color = canvasOnSurface.copy(alpha = 0.08f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }
        for (c in 1..cols) {
            val x = (w / (cols + 1)) * c
            drawLine(
                color = canvasOnSurface.copy(alpha = 0.08f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }

        // 0 dB Center Line
        drawLine(
            color = canvasPrimary.copy(alpha = 0.35f),
            start = Offset(0f, centerY),
            end = Offset(w, centerY),
            strokeWidth = 1.5f
        )

        if (bands.size < 2) return@Canvas

        val padX = w * 0.06f
        val usableW = w - 2 * padX
        val maxAmplitudeY = h * 0.38f

        val points = bands.mapIndexed { idx, db ->
            val x = padX + (idx.toFloat() / (bands.size - 1)) * usableW
            val y = centerY - (db.coerceIn(-12f, 12f) / 12f) * maxAmplitudeY
            Offset(x, y)
        }

        val strokePath = Path().apply {
            moveTo(0f, points.first().y)
            lineTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val mx = (p0.x + p1.x) / 2f
                cubicTo(mx, p0.y, mx, p1.y, p1.x, p1.y)
            }
            lineTo(w, points.last().y)
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    canvasPrimaryContainer.copy(alpha = 0.35f),
                    canvasPrimary.copy(alpha = 0.12f),
                    Color.Transparent
                )
            )
        )

        drawPath(
            path = strokePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    canvasSecondaryContainer,
                    canvasPrimaryContainer,
                    canvasPrimary,
                    canvasTertiary
                )
            ),
            style = Stroke(width = 6.5f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun VerticalEqBandFader(
    freqLabel: String,
    subLabel: String,
    valueDb: Float,
    onValueChange: (Float) -> Unit
) {
    val formattedVal = String.format(
        Locale.US,
        "%s%.1f",
        if (valueDb > 0.05f) "+" else "",
        valueDb
    )
    val valColor = when {
        valueDb > 0.05f -> Primary
        valueDb < -0.05f -> SecondaryFixedDim
        else -> OnSurfaceVariant
    }

    Column(
        modifier = Modifier.width(46.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = formattedVal,
            color = valColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        // Vertical Track Container (Touch drag/tap + Android TV D-pad: OK toggles adjust mode so Up/Down never traps focus)
        var isFocused by remember { mutableStateOf(false) }
        var isAdjusting by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(160.dp)
                .clip(RoundedCornerShape(50))
                .background(SurfaceContainer)
                .then(
                    when {
                        isAdjusting && isFocused -> Modifier.border(2.5.dp, Secondary, RoundedCornerShape(50))
                        isFocused -> Modifier.border(2.dp, Color(0xFFFFEA00), RoundedCornerShape(50))
                        else -> Modifier
                    }
                )
                .onFocusChanged {
                    isFocused = it.hasFocus
                    if (!it.hasFocus) isAdjusting = false
                }
                .focusable()
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.Enter, Key.DirectionCenter -> {
                                isAdjusting = !isAdjusting
                                true
                            }
                            Key.Back, Key.Escape -> {
                                if (isAdjusting) {
                                    isAdjusting = false
                                    true
                                } else false
                            }
                            Key.DirectionUp -> {
                                if (isAdjusting) {
                                    onValueChange((valueDb + 1.0f).coerceIn(-12f, 12f))
                                    true
                                } else false
                            }
                            Key.DirectionDown -> {
                                if (isAdjusting) {
                                    onValueChange((valueDb - 1.0f).coerceIn(-12f, 12f))
                                    true
                                } else false
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val ratio = ((offset.y / size.height) - 0.5f) / -0.38f
                        val newDb = (ratio * 12f).coerceIn(-12f, 12f)
                        onValueChange(newDb)
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val ratio = ((change.position.y / size.height) - 0.5f) / -0.38f
                        val newDb = (ratio * 12f).coerceIn(-12f, 12f)
                        onValueChange(newDb)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Inner Rail
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .padding(vertical = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SurfaceContainerHighest)
            )
            // 0dB Center Notch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(OutlineVariant.copy(alpha = 0.6f))
            )

            // Thumb Knob Position (-12..+12 mapped to vertical offset)
            val normalized = (valueDb.coerceIn(-12f, 12f) / 12f)
            val yOffsetDp = (-normalized * 54f).dp
            val thumbBg = when {
                valueDb > 0.05f -> Primary
                valueDb < -0.05f -> Secondary
                else -> SurfaceBright
            }
            val dotColor = when {
                valueDb > 0.05f -> OnPrimary
                valueDb < -0.05f -> OnSecondary
                else -> OnSurface
            }

            Box(
                modifier = Modifier
                    .offset(y = yOffsetDp)
                    .size(24.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(thumbBg),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = freqLabel,
                color = OnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subLabel,
                color = OnSurfaceVariant,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EnhancementToggleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainer)
            .clickable { onCheckedChange(!checked) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = OnSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = OnSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Primary,
                uncheckedThumbColor = OnSurfaceVariant,
                uncheckedTrackColor = SurfaceContainerHighest
            )
        )
    }
}
