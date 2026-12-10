package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import com.example.ui.components.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SoundWaveUiState
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.OutlineVariant
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.PrimaryFixedDim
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
import java.util.Locale

@Composable
fun StreamingSettingsScreen(
    uiState: SoundWaveUiState,
    onOpenServerLogin: () -> Unit,
    onToggleCellularTranscoding: () -> Unit,
    onSelectOpusBitrate: (String) -> Unit,
    onSelectBackendCodec: (String) -> Unit,
    onCycleSampleRate: () -> Unit,
    onToggleHardwareAccel: () -> Unit,
    onToggleBitPerfect: () -> Unit,
    onToggleReplayGain: () -> Unit,
    onSelectReplayGainMode: (String) -> Unit,
    onReplayGainPreampChange: (Float) -> Unit,
    onToggleGapless: () -> Unit,
    onCrossfadeChange: (Int) -> Unit,
    onClearCache: () -> Unit,
    onRunDiagnostics: () -> Unit,
    onClearDownloads: () -> Unit = {},
    onThemeModeChange: (String) -> Unit = {},
    onLanguageChange: (String) -> Unit = {},
    onToggleSimpleMode: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onSelectQualityPreset: (String, String) -> Unit = { _, _ -> },
    onTogglePrefetchNextTracks: () -> Unit = {}
) {
    val s = com.example.data.LocalAppStrings.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .testTag("streaming_settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Server Connection Status Ribbon (Click to open Server Login)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerLow)
                    .clickable { onOpenServerLogin() }
                    .padding(16.dp)
                    .testTag("open_server_login_ribbon"),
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
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Secondary)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (uiState.isLoggedIn) uiState.serverHost else s.serverDisconnected,
                                color = OnSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SurfaceContainerHighest)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = when {
                                        !uiState.isLoggedIn -> s.t("PRIHLÁSIŤ", "SIGN IN", "ANMELDEN", "PŘIHLÁSIT")
                                        uiState.pingMs >= 0 -> "ONLINE"
                                        else -> s.t("NEDOSTUPNÝ", "OFFLINE", "OFFLINE", "NEDOSTUPNÝ")
                                    },
                                    color = Secondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = uiState.serverInfoText.ifBlank {
                                s.t(
                                    "Klikni a pripoj sa k Navidrome serveru",
                                    "Tap to connect to your Navidrome server",
                                    "Tippen, um mit deinem Navidrome-Server zu verbinden",
                                    "Klikni a připoj se k Navidrome serveru"
                                )
                            },
                            color = Outline,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = SecondaryFixed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (uiState.pingMs >= 0) "${uiState.pingMs} ms" else "— ms",
                            color = SecondaryFixed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (uiState.serverUrl.startsWith("https://")) "HTTPS" else "HTTP",
                        color = Outline,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Section: VZHĽAD A MOTÍV (Svetlý / Tmavý / Amoled / Systémový + Zjednodušený režim)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerLow)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = s.t("Jazyk a téma aplikácie", "Language & App Theme", "Sprache & App-Theme", "Jazyk a motiv aplikace"),
                        color = OnSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 4 Theme Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val themes = listOf(
                        Triple("DARK", s.t("Tmavý", "Dark", "Dunkel", "Tmavý"), Icons.Default.DarkMode),
                        Triple("LIGHT", s.t("Svetlý", "Light", "Hell", "Světlý"), Icons.Default.LightMode),
                        Triple("AMOLED", "Amoled", Icons.Default.Brightness4),
                        Triple("SYSTEM", s.t("Systém", "System", "System", "Systém"), Icons.Default.BrightnessAuto)
                    )

                    themes.forEach { (mode, label, icon) ->
                        val isSelected = uiState.themeMode == mode
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Primary.copy(alpha = 0.2f) else SurfaceContainerHigh)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Primary else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("theme_btn_${mode.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) Primary else OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                color = if (isSelected) Primary else OnSurface,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(SurfaceContainerHighest)
                )

                // App Language selector
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${s.sectionLanguage} / Language",
                                color = OnSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // 5 Language Buttons: Auto, English, Deutsch, Slovenčina, Čeština
                    val languages = listOf(
                        Triple("SYSTEM", s.t("Systém", "Auto", "Auto", "Systém"), "🌐"),
                        Triple("en", "English", "🇬🇧"),
                        Triple("de", "Deutsch", "🇩🇪"),
                        Triple("sk", "Slovenčina", "🇸🇰"),
                        Triple("cs", "Čeština", "🇨🇿")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        languages.forEach { (code, label, flag) ->
                            val isSelected = uiState.appLanguage.equals(code, ignoreCase = true)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Primary.copy(alpha = 0.22f) else SurfaceContainerHigh)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Primary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onLanguageChange(code) }
                                    .padding(vertical = 10.dp, horizontal = 2.dp)
                                    .testTag("lang_btn_${code.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = flag,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = label,
                                    color = if (isSelected) Primary else OnSurface,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(SurfaceContainerHighest)
                )

                // Simple Mode Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleSimpleMode() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (uiState.isSimpleMode) SecondaryFixed else OnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.simpleModeTitle,
                                color = OnSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (uiState.isSimpleMode) {
                                s.t(
                                    "Zapnuté: Skryté zložité audiofilské parametre pre čistý zážitok",
                                    "Enabled: Advanced audiophile parameters hidden for a clean experience",
                                    "Aktiviert: Komplexe audiophile Optionen für eine klare Ansicht ausgeblendet",
                                    "Zapnuto: Skryté složité audiofilské parametry pro čistý zážitek"
                                )
                            } else {
                                s.t(
                                    "Vypnuté: Zobrazujú sa detailné technické audio parametre a FFmpeg",
                                    "Disabled: Detailed technical audio parameters and codec options visible",
                                    "Deaktiviert: Detaillierte Audio-Parameter und Codec-Optionen sichtbar",
                                    "Vypnuto: Zobrazují se detailní technické audio parametry a FFmpeg"
                                )
                            },
                            color = OnSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = uiState.isSimpleMode,
                        onCheckedChange = { onToggleSimpleMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Primary,
                            checkedTrackColor = PrimaryContainer.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }

        // Section: Quick Tools (Equalizer & Guide)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainerLow)
                        .clickable { onOpenEqualizer() }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Equalizer,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = s.t("Ekvalizér & DSP", "Equalizer & DSP", "Equalizer & DSP", "Ekvalizér & DSP"),
                            color = OnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.t("10 pásiem & predvoľby", "10 bands & presets", "10 Bänder & Presets", "10 pásem & předvolby"),
                            color = OnSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainerLow)
                        .clickable { onOpenGuide() }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = SecondaryFixed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = s.t("Sprievodca", "Guide", "Anleitung", "Průvodce"),
                            color = OnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.t("Interaktívny manuál", "Interactive manual", "Interaktives Handbuch", "Interaktivní manuál"),
                            color = OnSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Section 1: Streaming Quality
        item {
            val isRawOriginal = uiState.backendCodec == "FLAC Stream"
            val currentRate = uiState.opusBitrateTarget
            val kbps = currentRate.replace("k", "")
            val activeQualitySummary = when {
                isRawOriginal && uiState.cellularTranscodingEnabled ->
                    s.t(
                        "Originál / FLAC na Wi-Fi • Na mobilných dátach MP3 ($kbps kbps)",
                        "Original / FLAC on Wi-Fi • MP3 ($kbps kbps) on cellular",
                        "Original / FLAC über WLAN • MP3 ($kbps kbps) über Mobilfunk",
                        "Originál / FLAC na Wi-Fi • Na mobilních datech MP3 ($kbps kbps)"
                    )
                isRawOriginal -> s.t(
                    "Originál / FLAC (Bez straty kvality – Direct Play)",
                    "Original / FLAC (Lossless Direct Play)",
                    "Original / FLAC (Verlustfrei – Direct Play)",
                    "Originál / FLAC (Bezztrátový Direct Play)"
                )
                uiState.backendCodec == "MP3 (LAME)" -> s.t(
                    "Prekódovanie: MP3 • $kbps kbps",
                    "Transcoding: MP3 • $kbps kbps",
                    "Transkodierung: MP3 • $kbps kbps",
                    "Překódování: MP3 • $kbps kbps"
                )
                uiState.backendCodec == "Opus (libopus)" -> s.t(
                    "Prekódovanie: Opus • $kbps kbps",
                    "Transcoding: Opus • $kbps kbps",
                    "Transkodierung: Opus • $kbps kbps",
                    "Překódování: Opus • $kbps kbps"
                )
                else -> s.t(
                    "Prekódovanie: Ogg Vorbis • $kbps kbps",
                    "Transcoding: Ogg Vorbis • $kbps kbps",
                    "Transkodierung: Ogg Vorbis • $kbps kbps",
                    "Překódování: Ogg Vorbis • $kbps kbps"
                )
            }
            val hasPlayingTrack = uiState.currentTrack.id.isNotBlank()
            val sourceSuffix = uiState.currentTrack.suffix.uppercase(Locale.ROOT).ifBlank {
                s.t("NEZNÁMY", "UNKNOWN", "UNBEKANNT", "NEZNÁMÝ")
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.sectionStreaming,
                            color = OnSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = s.t("PREPÍNA NAŽIVO", "LIVE SWITCH", "LIVE-WECHSEL", "PŘEPÍNÁ ŽIVĚ"),
                        color = SecondaryFixed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerHigh)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.t("AKTÍVNY REŽIM STREAMU", "ACTIVE STREAM MODE", "AKTIVER STREAM-MODUS", "AKTIVNÍ REŽIM STREAMU"),
                            color = SecondaryFixed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PrimaryContainer)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isRawOriginal) s.t("ORIGINÁL (FLAC / RAW)", "ORIGINAL (FLAC / RAW)", "ORIGINAL (FLAC / RAW)", "ORIGINÁL (FLAC / RAW)") else "${uiState.backendCodec.substringBefore(" ")} ${currentRate.uppercase()}",
                                color = OnPrimaryContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Text(
                        text = activeQualitySummary,
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (hasPlayingTrack) {
                        Text(
                            text = s.t(
                                "Práve hrá: „${uiState.currentTrack.title}“ • Súbor na serveri: $sourceSuffix (${uiState.currentTrack.techLine.ifBlank { "štandard" }})",
                                "Now playing: \"${uiState.currentTrack.title}\" • Server file: $sourceSuffix (${uiState.currentTrack.techLine.ifBlank { "standard" }})",
                                "Läuft gerade: „${uiState.currentTrack.title}“ • Server-Datei: $sourceSuffix (${uiState.currentTrack.techLine.ifBlank { "Standard" }})",
                                "Právě hraje: „${uiState.currentTrack.title}“ • Soubor na serveru: $sourceSuffix (${uiState.currentTrack.techLine.ifBlank { "standard" }})"
                            ),
                            color = OnSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        if (sourceSuffix == "MP3" && isRawOriginal) {
                            Text(
                                text = s.t(
                                    "ℹ️ Táto skladba je na serveri uložená ako MP3. Prepnutie na FLAC nemôže zvýšiť kvalitu pôvodného MP3 súboru.",
                                    "ℹ️ This track is stored as MP3 on your server. Direct Play streams the original file without upscaling.",
                                    "ℹ️ Dieser Titel ist auf dem Server als MP3 gespeichert. Direct Play streamt die Originaldatei unverändert.",
                                    "ℹ️ Tato skladba je na serveru uložena jako MP3. Přepnutí na FLAC nemůže zvýšit kvalitu původního MP3 souboru."
                                ),
                                color = SecondaryFixed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 15.sp
                            )
                        }
                    } else {
                        Text(
                            text = s.t(
                                "Keď pustíš skladbu a klikneš na ľubovoľnú kvalitu nižšie, zvuk sa okamžite prepne počas hrania.",
                                "Selecting any quality preset below switches the stream live while playing.",
                                "Wenn du unten eine Qualität auswählst, wird der Stream live während der Wiedergabe umgeschaltet.",
                                "Když pustíš skladbu a klikneš na libovolnou kvalitu níže, zvuk se okamžitě přepne během přehrávání."
                            ),
                            color = OnSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainer)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.t("Vyber si kvalitu jedným kliknutím:", "Choose quality with one tap:", "Qualität mit einem Tipp wählen:", "Vyber si kvalitu jedním kliknutím:"),
                        color = OnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    val presets = listOf(
                        Triple(
                            s.t("ORIGINÁL / FLAC (Bez straty kvality)", "ORIGINAL / FLAC (Lossless)", "ORIGINAL / FLAC (Verlustfrei)", "ORIGINÁL / FLAC (Bezztrátově)"),
                            s.t("Odporúčané pre TV a Wi-Fi • Pôvodný súbor zo servera bez kompresie", "Recommended for Wi-Fi & TV • Streams original file untouched", "Empfohlen für WLAN & TV • Originaldatei ohne Kompression", "Doporučeno pro TV a Wi-Fi • Původní soubor bez komprese"),
                            isRawOriginal
                        ) to {
                            onSelectQualityPreset("FLAC Stream", currentRate)
                        },
                        Triple(
                            s.t("Vysoká kvalita (MP3 • 320 kbps)", "High Quality (MP3 • 320 kbps)", "Hohe Qualität (MP3 • 320 kbps)", "Vysoká kvalita (MP3 • 320 kbps)"),
                            s.t("Čistý zvuk a plná kompatibilita • Menšia veľkosť dát ako pri FLAC", "Crisp audio & wide compatibility • Smaller size than FLAC", "Klarer Klang & volle Kompatibilität • Weniger Daten als FLAC", "Čistý zvuk a plná kompatibilita • Menší objem dat než FLAC"),
                            !isRawOriginal && uiState.backendCodec == "MP3 (LAME)" && currentRate == "320k"
                        ) to {
                            onSelectQualityPreset("MP3 (LAME)", "320k")
                        },
                        Triple(
                            s.t("Štandardná kvalita (MP3 • 128 kbps)", "Standard Quality (MP3 • 128 kbps)", "Standardqualität (MP3 • 128 kbps)", "Standardní kvalita (MP3 • 128 kbps)"),
                            s.t("Ideálne na mobilné dáta alebo bežné Bluetooth reproduktory", "Ideal for mobile data or everyday Bluetooth speakers", "Ideal für mobile Daten oder Bluetooth-Lautsprecher", "Ideální pro mobilní data nebo Bluetooth reproduktory"),
                            !isRawOriginal && uiState.backendCodec == "MP3 (LAME)" && currentRate == "128k"
                        ) to {
                            onSelectQualityPreset("MP3 (LAME)", "128k")
                        },
                        Triple(
                            s.t("Nízka kvalita / Úspora dát (MP3 • 64 kbps)", "Data Saver (MP3 • 64 kbps)", "Datensparmodus (MP3 • 64 kbps)", "Nízká kvalita / Úspora dat (MP3 • 64 kbps)"),
                            s.t("Maximálna úspora dát na slabom mobilnom signále", "Maximum data savings on weak cellular connections", "Maximale Dateneinsparung bei schwachem Mobilfunknetz", "Maximální úspora dat při slabém mobilním signálu"),
                            !isRawOriginal && currentRate == "64k"
                        ) to {
                            onSelectQualityPreset("MP3 (LAME)", "64k")
                        }
                    )

                    presets.forEach { (info, action) ->
                        val (title, subtitle, selected) = info
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Primary.copy(alpha = 0.18f) else SurfaceContainerLow)
                                .clickable { action() }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    color = if (selected) Primary else OnSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = if (selected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                contentDescription = title,
                                tint = if (selected) Primary else Outline,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerLow)
                            .clickable { onToggleCellularTranscoding() }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SignalCellularAlt,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = s.t("Automaticky šetriť mobilné dáta mimo Wi-Fi", "Auto-save mobile data off Wi-Fi", "Mobile Daten außerhalb von WLAN sparen", "Automaticky šetřit mobilní data mimo Wi-Fi"),
                                    color = OnSurface,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = s.t("Mimo Wi-Fi automaticky prepne stream na MP3", "Switches to MP3 automatically on cellular", "Wechselt im Mobilfunknetz automatisch zu MP3", "Mimo Wi-Fi automaticky přepne stream na MP3"),
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Switch(
                            checked = uiState.cellularTranscodingEnabled,
                            onCheckedChange = { onToggleCellularTranscoding() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnPrimary,
                                checkedTrackColor = PrimaryContainer,
                                uncheckedThumbColor = OnSurfaceVariant,
                                uncheckedTrackColor = SurfaceContainerHighest
                            )
                        )
                    }
                }
            }
        }

        // Section 2: Manual Codec & Bitrate
        if (!uiState.isSimpleMode) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainer)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.t("Ručné nastavenie formátu a dátového toku (kbps)", "Manual Codec & Bitrate (kbps)", "Manuelle Codec- & Bitraten-Auswahl", "Ruční nastavení formátu a datového toku (kbps)"),
                            color = OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CodecRadioCard(
                            title = s.t("Originál (FLAC)", "Original (FLAC)", "Original (FLAC)", "Originál (FLAC)"),
                            subtitle = s.t("Bez kompresie", "Uncompressed", "Unkomprimiert", "Bez komprese"),
                            selected = uiState.backendCodec == "FLAC Stream",
                            onClick = { onSelectBackendCodec("FLAC Stream") },
                            modifier = Modifier.weight(1f)
                        )
                        CodecRadioCard(
                            title = "MP3 (LAME)",
                            subtitle = s.t("Najlepšia podpora", "Best compatibility", "Beste Kompatibilität", "Nejlepší podpora"),
                            selected = uiState.backendCodec == "MP3 (LAME)",
                            onClick = { onSelectBackendCodec("MP3 (LAME)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CodecRadioCard(
                            title = "Opus",
                            subtitle = s.t("Moderná kompresia", "Modern codec", "Moderner Codec", "Moderní komprese"),
                            selected = uiState.backendCodec == "Opus (libopus)",
                            onClick = { onSelectBackendCodec("Opus (libopus)") },
                            modifier = Modifier.weight(1f)
                        )
                        CodecRadioCard(
                            title = "Ogg Vorbis",
                            subtitle = s.t("Alternatívny formát", "Alternative format", "Alternatives Format", "Alternativní formát"),
                            selected = uiState.backendCodec == "Ogg Vorbis",
                            onClick = { onSelectBackendCodec("Ogg Vorbis") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = s.t("Dátový tok pri prekódovaní (MP3 / Opus / Ogg):", "Transcoding target bitrate (MP3 / Opus / Ogg):", "Ziel-Bitrate beim Transkodieren (MP3 / Opus / Ogg):", "Datový tok při překódování (MP3 / Opus / Ogg):"),
                        color = OnSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceContainerLow)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("64k", "128k", "192k", "256k", "320k").forEach { rate ->
                            val selected = uiState.opusBitrateTarget == rate && uiState.backendCodec != "FLAC Stream"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Primary else Color.Transparent)
                                    .clickable { onSelectOpusBitrate(rate) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rate.replace("k", " kbps"),
                                    color = if (selected) OnPrimary else OnSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Navidrome Info
        if (!uiState.isSimpleMode) {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = SecondaryFixed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.t("Tipy pre Navidrome transkódovanie", "Navidrome Transcoding Tips", "Tipps für Navidrome-Transkodierung", "Tipy pro Navidrome překódování"),
                            color = OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = s.t(
                            "• V režime „Originál / FLAC“ nie je v Navidrome potrebné nič nastavovať.\n• Pre zmenšenie dát cez MP3/Opus zapni v Navidrome webovom rozhraní (Prehrávače → SoundWave) požadovaný profil transkódovania.",
                            "• In Original / FLAC mode no extra Navidrome setup is needed.\n• To transcode FLAC to MP3/Opus, enable transcoding in Navidrome Web UI under Players → SoundWave.",
                            "• Im Modus „Original / FLAC“ ist in Navidrome keine zusätzliche Einrichtung nötig.\n• Um FLAC in MP3/Opus umzuwandeln, aktiviere Transkodierung in Navidrome unter Player → SoundWave.",
                            "• V režimu „Originál / FLAC“ není v Navidrome potřeba nic nastavovat.\n• Pro transkódování do MP3/Opus povol překódování ve webovém rozhraní Navidrome (Přehrávače → SoundWave)."
                        ),
                        color = OnSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Section 4: ReplayGain
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainer)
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
                            text = s.t("Vyrovnávanie hlasitosti (ReplayGain)", "Volume Normalization (ReplayGain)", "Lautstärke-Anpassung (ReplayGain)", "Vyrovnávání hlasitosti (ReplayGain)"),
                            color = OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.t(
                                "Automaticky vyrovná hlasitosť medzi tichšími a hlasnejšími skladbami",
                                "Automatically balances volume between quieter and louder tracks",
                                "Gleicht die Lautstärke zwischen leiseren und lauteren Titeln automatisch an",
                                "Automaticky vyrovná hlasitost mezi tiššími a hlasitějšími skladbami"
                            ),
                            color = OnSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                    Switch(
                        checked = uiState.replayGainEnabled,
                        onCheckedChange = { onToggleReplayGain() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimary,
                            checkedTrackColor = PrimaryContainer,
                            uncheckedThumbColor = OnSurfaceVariant,
                            uncheckedTrackColor = SurfaceContainerHighest
                        )
                    )
                }

                if (uiState.replayGainEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceContainerLow)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val rgModes = listOf(
                            "Album Gain (Zachová dynamiku)" to "Album Gain",
                            "Track Gain (Jednotná hlasitosť)" to "Track Gain"
                        )
                        rgModes.forEach { (modeValue, label) ->
                            val isSelected = uiState.replayGainMode.contains(label, ignoreCase = true) ||
                                uiState.replayGainMode == modeValue
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Primary else Color.Transparent)
                                    .clickable { onSelectReplayGainMode(modeValue) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) OnPrimary else OnSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.t("Doladenie hlasitosti (Pre-amp)", "Pre-amp gain", "Vorverstärkung (Pre-Amp)", "Doladění hlasitosti (Pre-amp)"),
                            color = OnSurfaceVariant,
                            fontSize = 12.sp
                        )
                        Text(
                            text = String.format(Locale.US, "%s%.1f dB", if (uiState.replayGainPreampDb > 0f) "+" else "", uiState.replayGainPreampDb),
                            color = Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = uiState.replayGainPreampDb,
                        onValueChange = onReplayGainPreampChange,
                        valueRange = -6f..6f,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryFixed,
                            activeTrackColor = Primary,
                            inactiveTrackColor = SurfaceContainerHighest
                        ),
                        modifier = Modifier.height(28.dp)
                    )
                }
            }
        }

        // Section 5: Storage & Cache
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainer)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.sectionOffline,
                    color = OnSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceContainerHigh)
                        .clickable { onTogglePrefetchNextTracks() }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.t(
                                "Prednačítanie skladieb do pamäte (Do auta)",
                                "Preload upcoming tracks into cache (Car mode)",
                                "Nächste Titel im Voraus cachen (Auto-Modus)",
                                "Přednačítání skladeb do paměti (Do auta)"
                            ),
                            color = OnSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val prefetchStatusText = when {
                            !uiState.prefetchNextTracksEnabled -> s.t(
                                "Vypnuté – sťahuje sa len aktuálna skladba",
                                "Off – buffers only the current track",
                                "Aus – puffert nur den aktuellen Titel",
                                "Vypnuto – stahuje se jen aktuální skladba"
                            )
                            uiState.isPrefetching -> s.t(
                                "Prednačítavam ďalšie skladby do pamäte… (${uiState.cachedAheadCount} hotových)",
                                "Caching upcoming tracks… (${uiState.cachedAheadCount} ready)",
                                "Nächste Titel werden zwischengespeichert… (${uiState.cachedAheadCount} bereit)",
                                "Přednačítám další skladby do paměti… (${uiState.cachedAheadCount} hotových)"
                            )
                            uiState.cachedAheadCount > 0 -> s.t(
                                "Pripravené dopredu v pamäti: ${uiState.cachedAheadCount}",
                                "Ready ahead in cache: ${uiState.cachedAheadCount}",
                                "Im Voraus zwischengespeichert: ${uiState.cachedAheadCount}",
                                "Připraveno dopředu v paměti: ${uiState.cachedAheadCount}"
                            )
                            else -> s.t(
                                "Sťahuje aktuálnu a nasledujúce 2 skladby dopredu proti výpadkom signálu",
                                "Caches current + next 2 tracks ahead for dead zones & tunnels",
                                "Speichert aktuellen + 2 nächste Titel vorab für Funklöcher & Tunnel",
                                "Stahuje aktuální a následující 2 skladby dopředu proti výpadkům signálu"
                            )
                        }
                        Text(
                            text = prefetchStatusText,
                            color = if (uiState.prefetchNextTracksEnabled) SecondaryFixed else Outline,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = uiState.prefetchNextTracksEnabled,
                        onCheckedChange = { onTogglePrefetchNextTracks() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimary,
                            checkedTrackColor = PrimaryContainer,
                            uncheckedThumbColor = OnSurfaceVariant,
                            uncheckedTrackColor = SurfaceContainerHighest
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceContainerHigh)
                        .clickable { onClearCache() }
                        .padding(12.dp)
                        .testTag("clear_cache_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            tint = Outline,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = s.t("Vymazať dočasnú vyrovnávaciu pamäť", "Clear temporary stream cache", "Temporären Stream-Cache leeren", "Vymazat dočasnou mezipaměť"),
                                color = OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = uiState.cacheSizeText,
                                color = Outline,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Outline,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceContainerHigh)
                        .clickable { onClearDownloads() }
                        .padding(12.dp)
                        .testTag("clear_downloads_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = s.t("Vymazať stiahnuté offline skladby", "Delete downloaded offline tracks", "Heruntergeladene Offline-Titel löschen", "Vymazat stažené offline skladby"),
                                color = OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = s.t(
                                    "${uiState.downloadedTracks.size} skladieb zaberá ${uiState.downloadedSizeText}",
                                    "${uiState.downloadedTracks.size} tracks using ${uiState.downloadedSizeText}",
                                    "${uiState.downloadedTracks.size} Titel belegen ${uiState.downloadedSizeText}",
                                    "${uiState.downloadedTracks.size} skladeb zabírá ${uiState.downloadedSizeText}"
                                ),
                                color = Outline,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Section 6: Diagnostics Button
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .shadow(14.dp, RoundedCornerShape(50), spotColor = PrimaryContainer)
                        .clip(RoundedCornerShape(50))
                        .background(Primary)
                        .clickable { onRunDiagnostics() }
                        .testTag("test_diagnostics_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (uiState.isTestingDiagnostics) Icons.Default.Sync else Icons.Default.NetworkCheck,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isTestingDiagnostics) {
                            s.t("Testujem spojenie a formát...", "Testing connection & stream...", "Verbindung & Stream werden getestet...", "Testuji spojení a formát...")
                        } else {
                            s.t("Otestovať kvalitu a pripojenie servera", "Test Server Stream & Connection", "Server-Stream & Verbindung testen", "Otestovat kvalitu a připojení serveru")
                        },
                        color = OnPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(visible = uiState.diagnosticResultVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerHigh)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = uiState.diagnosticResultText,
                            color = OnSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Section: About SoundWave
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerLow)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.sectionAbout,
                        color = OnSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = s.t(
                        "Verzia ${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE}) • Pripravené pre Google TV a smartfóny",
                        "Version ${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE}) • Ready for Google TV & smartphones",
                        "Version ${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE}) • Für Google TV & Smartphones",
                        "Verze ${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE}) • Připraveno pro Google TV a smartphony"
                    ),
                    color = OnSurfaceVariant,
                    fontSize = 12.sp
                )
                Text(
                    text = s.t(
                        "Navidrome / Subsonic API v1.16.1 • Bezstratové FLAC & živé prepínanie kvality • 10-pásmový ekvalizér & čistý bypass",
                        "Navidrome / Subsonic API v1.16.1 • Lossless FLAC & live quality switch • 10-band EQ & clean bypass",
                        "Navidrome / Subsonic API v1.16.1 • Verlustfreies FLAC & Live-Qualitätswechsel • 10-Band-EQ & Bypass",
                        "Navidrome / Subsonic API v1.16.1 • Bezztrátové FLAC & živé přepínání kvality • 10pásmový EQ & čistý bypass"
                    ),
                    color = Outline,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun CodecRadioCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) SurfaceContainerHigh else SurfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = OnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Outline,
                fontSize = 10.sp
            )
        }
        Icon(
            imageVector = if (selected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) Primary else Outline,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun ServerLoginScreen(
    uiState: SoundWaveUiState,
    onServerUrlChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleTokenHint: () -> Unit,
    onToggleAdvancedAccordion: () -> Unit,
    onToggleOfflineCache: () -> Unit,
    onTogglePreferFlac: () -> Unit,
    onCycleTranscodeOption: () -> Unit,
    onConnectServer: () -> Unit,
    onFillDemoServer: () -> Unit,
    onLogout: () -> Unit,
    onThemeModeChange: (String) -> Unit = {},
    onLanguageChange: (String) -> Unit = {}
) {
    val s = com.example.data.LocalAppStrings.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .testTag("server_login_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 60.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick Language & Theme Bar (available even before logging in)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainerLow)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val loginLangs = listOf(
                        Triple("SYSTEM", "Auto", "🌐"),
                        Triple("en", "EN", "🇬🇧"),
                        Triple("de", "DE", "🇩🇪"),
                        Triple("sk", "SK", "🇸🇰"),
                        Triple("cs", "CS", "🇨🇿")
                    )
                    loginLangs.forEach { (code, label, flag) ->
                        val selected = uiState.appLanguage.equals(code, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Primary.copy(alpha = 0.2f) else SurfaceContainerHigh)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) Primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onLanguageChange(code) }
                                .padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$flag $label",
                                color = if (selected) Primary else OnSurface,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val loginThemes = listOf(
                        Triple("DARK", s.t("Tmavý", "Dark", "Dunkel", "Tmavý"), Icons.Default.DarkMode),
                        Triple("LIGHT", s.t("Svetlý", "Light", "Hell", "Světlý"), Icons.Default.LightMode),
                        Triple("AMOLED", "Amoled", Icons.Default.Brightness4),
                        Triple("SYSTEM", s.t("Systém", "System", "System", "Systém"), Icons.Default.BrightnessAuto)
                    )
                    loginThemes.forEach { (mode, label, icon) ->
                        val selected = uiState.themeMode == mode
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Primary.copy(alpha = 0.2f) else SurfaceContainerHigh)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) Primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) Primary else OnSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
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

        // Visual Hero & Vinyl Emblem
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .shadow(20.dp, CircleShape, ambientColor = PrimaryContainer, spotColor = PrimaryContainer)
                        .clip(CircleShape)
                        .background(SurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerLowest),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainer.copy(alpha = 0.5f))
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerLowest)
                        )
                        Icon(
                            imageVector = Icons.Default.Album,
                            contentDescription = null,
                            tint = PrimaryFixed,
                            modifier = Modifier.size(28.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Primary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = s.t("Pripojenie k Navidrome", "Connect to Navidrome", "Mit Navidrome verbinden", "Připojení k Navidrome"),
                    color = OnSurface,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = s.t(
                        "Zadajte údaje vášho osobného hudobného servera pre streamovanie bezstratového zvuku (FLAC/MP3).",
                        "Enter your personal music server credentials for lossless audio streaming (FLAC/MP3).",
                        "Gib die Zugangsdaten deines persönlichen Musikservers für verlustfreies Streaming (FLAC/MP3) ein.",
                        "Zadejte údaje vašeho osobního hudebního serveru pro streamování bezztrátového zvuku (FLAC/MP3)."
                    ),
                    color = OnSurfaceVariant,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        // Server Address Input Field
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.t("URL Servera", "Server URL", "Server-URL", "URL Serveru"),
                        color = OnSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "SUBSONIC V1.16+",
                        color = Primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainerLow)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = null,
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BasicTextField(
                        value = uiState.serverUrl,
                        onValueChange = onServerUrlChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSans,
                            color = OnSurface,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(Primary),
                        decorationBox = { innerTextField ->
                            if (uiState.serverUrl.isEmpty()) {
                                Text(
                                    text = "https://music.example.com:4533",
                                    color = OnSurfaceVariant.copy(alpha = 0.5f),
                                    fontSize = 14.sp,
                                    fontFamily = PlusJakartaSans
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("login_server_url_input")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = SecondaryFixedDim,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = s.t(
                            "Podporuje SSL (HTTPS), Tailscale aj lokálnu sieť",
                            "Supports SSL (HTTPS), Tailscale & local network",
                            "Unterstützt SSL (HTTPS), Tailscale & lokales Netzwerk",
                            "Podporuje SSL (HTTPS), Tailscale i lokální síť"
                        ),
                        color = OnSurfaceVariant.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Username Input Field
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = s.t("Používateľské meno", "Username", "Benutzername", "Uživatelské jméno"),
                    color = OnSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainerLow)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BasicTextField(
                        value = uiState.username,
                        onValueChange = onUsernameChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSans,
                            color = OnSurface,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(Primary),
                        decorationBox = { innerTextField ->
                            if (uiState.username.isEmpty()) {
                                Text(
                                    text = s.t("Používateľské meno", "Username", "Benutzername", "Uživatelské jméno"),
                                    color = OnSurfaceVariant.copy(alpha = 0.5f),
                                    fontSize = 14.sp,
                                    fontFamily = PlusJakartaSans
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("login_username_input")
                    )
                }
            }
        }

        // Password / App Token Field
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.t("Heslo alebo API Token", "Password or API Token", "Passwort oder API-Token", "Heslo nebo API Token"),
                        color = OnSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = s.t("Čo je App Token?", "What is App Token?", "Was ist ein Token?", "Co je App Token?"),
                        color = SecondaryFixed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onToggleTokenHint() }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainerLow)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BasicTextField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        singleLine = true,
                        visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSans,
                            color = OnSurface,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(Primary),
                        decorationBox = { innerTextField ->
                            if (uiState.password.isEmpty()) {
                                Text(
                                    text = s.t("Heslo k vášmu účtu", "Your account password", "Dein Kontopasswort", "Heslo k vašemu účtu"),
                                    color = OnSurfaceVariant.copy(alpha = 0.5f),
                                    fontSize = 14.sp,
                                    fontFamily = PlusJakartaSans
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("login_password_input")
                    )
                    IconButton(
                        onClick = onTogglePasswordVisibility,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = s.t("Prepnúť viditeľnosť hesla", "Toggle password visibility", "Passwort-Sichtbarkeit umschalten", "Přepnout viditelnost hesla"),
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = uiState.showTokenHint) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SecondaryContainer.copy(alpha = 0.12f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = s.t(
                                "Zadaj heslo svojho Navidrome účtu. Aplikácia heslo neukladá – zapamätá si len bezpečnostný token (MD5 hash so soľou).",
                                "Enter your Navidrome password. The app never stores your plaintext password – only a salted MD5 auth token.",
                                "Gib dein Navidrome-Passwort ein. Die App speichert kein Klartext-Passwort – nur ein gesalzenes MD5-Token.",
                                "Zadej heslo svého Navidrome účtu. Aplikace heslo neukládá – zapamatuje si jen bezpečnostní token (MD5 hash se solí)."
                            ),
                            color = Secondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Advanced Settings Collapsible Accordion
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainerLow.copy(alpha = 0.75f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleAdvancedAccordion() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.t("Pokročilé nastavenia zvuku", "Advanced Audio Settings", "Erweiterte Audio-Einstellungen", "Pokročilá nastavení zvuku"),
                            color = OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = if (uiState.showAdvancedAudioAccordion) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = uiState.showAdvancedAudioAccordion) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.t("Offline vyrovnávacia pamäť", "Offline Stream Cache", "Offline-Stream-Cache", "Offline mezipaměť"),
                                    color = OnSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = s.t("Ukladať práve počúvané skladby", "Cache recently played tracks", "Gehörte Titel zwischenspeichern", "Ukládat právě poslouchané skladby"),
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = uiState.loginOfflineCacheEnabled,
                                onCheckedChange = { onToggleOfflineCache() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnPrimaryContainer,
                                    checkedTrackColor = PrimaryContainer
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.t("Preferovať bezstratové FLAC", "Prefer Lossless FLAC", "Verlustfreies FLAC bevorzugen", "Preferovat bezztrátové FLAC"),
                                    color = OnSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = s.t("Streamovať bez kompresie", "Stream uncompressed audio", "Unkomprimiertes Audio streamen", "Streamovat bez komprese"),
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = uiState.loginPreferFlacEnabled,
                                onCheckedChange = { onTogglePreferFlac() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnPrimaryContainer,
                                    checkedTrackColor = PrimaryContainer
                                )
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.t("Maximálny dátový tok (Transcoding)", "Max Bitrate (Transcoding)", "Maximale Bitrate (Transkodierung)", "Maximální datový tok (Transcoding)"),
                                color = OnSurfaceVariant,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceContainer)
                                    .clickable { onCycleTranscodeOption() }
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.loginTranscodeOption,
                                    color = OnSurface,
                                    fontSize = 12.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.UnfoldMore,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary Connect Button + Demo Server Link
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val btnBg = if (uiState.isServerConnectedSuccess) SecondaryContainer else PrimaryContainer
                val btnFg = if (uiState.isServerConnectedSuccess) OnSecondaryContainer else OnPrimaryContainer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(18.dp, RoundedCornerShape(50), spotColor = PrimaryContainer)
                        .clip(RoundedCornerShape(50))
                        .background(btnBg)
                        .clickable { onConnectServer() }
                        .testTag("login_connect_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (uiState.isServerConnectedSuccess) Icons.Default.CheckCircle else Icons.Default.Bolt,
                        contentDescription = null,
                        tint = btnFg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            uiState.isConnectingServer -> s.t("Pripájam...", "Connecting...", "Verbinde...", "Připojuji...")
                            uiState.isServerConnectedSuccess -> s.t("Pripojené úspešne!", "Connected!", "Verbunden!", "Připojeno úspěšně!")
                            else -> s.t("Pripojiť k serveru", "Connect to Server", "Mit Server verbinden", "Připojit k serveru")
                        },
                        color = btnFg,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = s.t("Vyskúšať demo server", "Try demo server", "Demo-Server testen", "Vyzkoušet demo server"),
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onFillDemoServer() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("login_demo_server_btn")
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHighest)
                    )
                    Text(
                        text = s.t("Pomocník", "Help", "Hilfe", "Nápověda"),
                        color = OnSurfaceVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleTokenHint() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (uiState.connectionError != null) {
                    Text(
                        text = uiState.connectionError ?: "",
                        color = PrimaryFixedDim,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_error_text")
                    )
                }

                AnimatedVisibility(visible = uiState.isConnectingServer || uiState.isServerConnectedSuccess) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceContainer)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isServerConnectedSuccess) Icons.Default.CloudDone else Icons.Default.Sync,
                            contentDescription = null,
                            tint = SecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (uiState.isServerConnectedSuccess) {
                                    s.t("Prihlásenie overené", "Login verified", "Anmeldung bestätigt", "Přihlášení ověřeno")
                                } else {
                                    s.t("Overujem prihlásenie na serveri...", "Verifying credentials...", "Überprüfe Zugangsdaten...", "Ověřuji přihlášení na serveru...")
                                },
                                color = OnSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (uiState.isServerConnectedSuccess) {
                                    buildString {
                                        if (uiState.pingMs >= 0) append("Ping: ${uiState.pingMs} ms")
                                        if (uiState.serverInfoText.isNotBlank()) {
                                            if (isNotEmpty()) append(" • ")
                                            append(uiState.serverInfoText)
                                        }
                                    }
                                } else {
                                    s.t("Čakám na odpoveď servera…", "Waiting for server response…", "Warte auf Serverantwort…", "Čekám na odpověď serveru…")
                                },
                                color = OnSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Security Footnote
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainerLowest.copy(alpha = 0.65f))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PrimaryFixedDim,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Text(
                    text = s.t(
                        "Heslo sa neukladá. Aplikácia si zapamätá len prihlasovací token (MD5 hash so soľou) v súkromnom úložisku. Komunikuje výhradne s tvojím serverom.",
                        "Your password is never stored. Only a salted MD5 auth token is saved in private app storage. SoundWave communicates exclusively with your server.",
                        "Dein Passwort wird nie gespeichert. Nur ein gesalzenes MD5-Token wird lokal im privaten App-Speicher abgelegt. SoundWave kommuniziert ausschließlich mit deinem Server.",
                        "Heslo se neukládá. Aplikace si zapamatuje jen přihlašovací token (MD5 hash se solí) v soukromém úložišti. Komunikuje výhradně s tvým serverem."
                    ),
                    color = OnSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        if (uiState.isLoggedIn) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(50))
                        .background(SurfaceContainerHigh)
                        .clickable { onLogout() }
                        .testTag("login_logout_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.t("Odhlásiť sa a zabudnúť server", "Sign out & forget server", "Abmelden & Server vergessen", "Odhlásit se a zapomenout server"),
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
