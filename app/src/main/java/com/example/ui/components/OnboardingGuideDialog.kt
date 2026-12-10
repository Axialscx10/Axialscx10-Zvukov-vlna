package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnPrimaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.Surface
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest

private data class OnboardingStep(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val badge: String
)

@Composable
fun OnboardingGuideDialog(
    onDismiss: () -> Unit,
    onStartDemo: () -> Unit,
    onConnectOwnServer: () -> Unit
) {
    val s = com.example.data.LocalAppStrings.current
    var currentStep by remember { mutableIntStateOf(0) }

    val steps = remember(s.lang) {
        listOf(
            OnboardingStep(
                title = s.t("Vitajte v SoundWave", "Welcome to SoundWave", "Willkommen bei SoundWave", "Vítejte v SoundWave"),
                subtitle = s.t("Hi-Res audiofilský prehrávač", "Hi-Res Audiophile Player", "Hi-Res Audiophiler Player", "Hi-Res audiofilský přehrávač"),
                description = s.t(
                    "SoundWave je prémiový hudobný klient navrhnutý pre bezstratové streamovanie vašej hudobnej zbierky, štúdiový zvuk a podporu moderných formátov.",
                    "SoundWave is a premium music client designed for lossless streaming of your music collection, studio-grade audio, and modern formats.",
                    "SoundWave ist ein Premium-Musikclient für verlustfreies Streaming deiner Musiksammlung, Studio-Klangqualität und moderne Audioformate.",
                    "SoundWave je prémiový hudební klient navržený pro bezztrátové streamování vaší hudební sbírky, studiový zvuk a podporu moderních formátů."
                ),
                icon = Icons.Default.GraphicEq,
                badge = s.t("1 / 4 • ÚVOD", "1 / 4 • INTRO", "1 / 4 • START", "1 / 4 • ÚVOD")
            ),
            OnboardingStep(
                title = s.t("Vlastný server alebo Demo?", "Own Server or Demo?", "Eigener Server oder Demo?", "Vlastní server nebo Demo?"),
                subtitle = s.t("Ako SoundWave funguje", "How SoundWave works", "So funktioniert SoundWave", "Jak SoundWave funguje"),
                description = s.t(
                    "Aplikácia je navrhnutá pre pripojenie k vášmu osobnému serveru (Navidrome / Subsonic / LMS).\n\nNemáte vlastný server? Žiadny problém! Môžete okamžite vyskúšať verejné bezplatné Demo.",
                    "This app connects to your personal music server (Navidrome / Subsonic / LMS).\n\nDon't have a server yet? No problem! You can try the free public demo server right away.",
                    "Die App verbindet sich mit deinem eigenen Musikserver (Navidrome / Subsonic / LMS).\n\nKein eigener Server? Kein Problem! Du kannst sofort den kostenlosen öffentlichen Demo-Server testen.",
                    "Aplikace je navržena pro připojení k vašemu osobnímu serveru (Navidrome / Subsonic / LMS).\n\nNemáte vlastní server? Žádný problém! Můžete ihned vyzkoušet bezplatné veřejné Demo."
                ),
                icon = Icons.Default.Dns,
                badge = s.t("2 / 4 • DÔLEŽITÉ", "2 / 4 • IMPORTANT", "2 / 4 • WICHTIG", "2 / 4 • DŮLEŽITÉ")
            ),
            OnboardingStep(
                title = s.t("10-Pásmový Ekvalizér & Čistý výstup", "10-Band Equalizer & Clean Bypass", "10-Band-Equalizer & Direct Bypass", "10pásmový Ekvalizér & Čistý výstup"),
                subtitle = s.t("Špičkový zvuk bez skreslenia", "Studio sound without coloration", "Reiner Klang ohne Verfärbung", "Špičkový zvuk bez zkreslení"),
                description = s.t(
                    "SoundWave hrá predvolene cez priamy bit-transparentný výstup bez zásahov. Keď chceš zvuk doladiť, máš k dispozícii 10-pásmový ekvalizér (vrátane predvoľby Jemné basy) a ReplayGain normalizáciu.",
                    "SoundWave plays bit-transparent by default with zero coloration. Whenever you want to shape sound, a clean 10-band equalizer and ReplayGain normalization are one tap away.",
                    "SoundWave spielt standardmäßig bit-transparent ohne Verfärbung. Bei Bedarf stehen ein 10-Band-Equalizer und ReplayGain-Normalisierung bereit.",
                    "SoundWave hraje ve výchozím stavu přímo bez zásahů do zvuku. Kdykoliv chceš zvuk doladit, máš k dispozici 10pásmový ekvalizér a ReplayGain normalizaci."
                ),
                icon = Icons.Default.Equalizer,
                badge = s.t("3 / 4 • AUDIOFIL", "3 / 4 • AUDIOPHILE", "3 / 4 • AUDIOPHIL", "3 / 4 • AUDIOFIL")
            ),
            OnboardingStep(
                title = s.t("Pripravené na počúvanie!", "Ready to listen!", "Bereit zum Hören!", "Připraveno k poslechu!"),
                subtitle = s.t("Mobil, Tablet aj Google TV", "Phone, Tablet & Google TV", "Smartphone, Tablet & Google TV", "Mobil, Tablet i Google TV"),
                description = s.t(
                    "Aplikácia funguje plynule na telefóne, tablete a vďaka plnej podpore diaľkového ovládača aj priamo na vašom televízore s Google TV / Android TV.",
                    "Works seamlessly on phone, tablet, and with full remote control support directly on your Google TV / Android TV.",
                    "Funktioniert reibungslos auf Smartphone, Tablet und dank vollständiger Fernbedienungs-Unterstützung auch direkt auf Google TV / Android TV.",
                    "Aplikace funguje plynule na telefonu, tabletu a díky plné podpoře dálkového ovladače i přímo na vaší televizi s Google TV / Android TV."
                ),
                icon = Icons.Default.Tv,
                badge = s.t("4 / 4 • HOTOVO", "4 / 4 • READY", "4 / 4 • FERTIG", "4 / 4 • HOTOVO")
            )
        )
    }

    val step = steps[currentStep]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE60D0C12)) // Deep dark frosted backdrop
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFF2C2A38), RoundedCornerShape(24.dp))
                    .testTag("onboarding_guide_modal"),
                color = Surface,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PrimaryContainer.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = step.badge,
                                color = Primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = s.t("Zavrieť sprievodcu", "Close guide", "Anleitung schließen", "Zavřít průvodce"),
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                    slideOutHorizontally { width -> -width } + fadeOut()
                                )
                            } else {
                                (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                    slideOutHorizontally { width -> width } + fadeOut()
                                )
                            }
                        },
                        label = "onboarding_step_animation"
                    ) { stepIndex ->
                        val current = steps[stepIndex]
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Primary.copy(alpha = 0.25f),
                                                SecondaryFixed.copy(alpha = 0.15f)
                                            )
                                        )
                                    )
                                    .border(1.dp, Primary.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = current.icon,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(38.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = current.title,
                                color = OnSurface,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = current.subtitle,
                                color = SecondaryFixed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = current.description,
                                color = OnSurfaceVariant,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                textAlign = TextAlign.Center
                            )

                            if (stepIndex == 1 || stepIndex == 3) {
                                Spacer(modifier = Modifier.height(18.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(PrimaryContainer.copy(alpha = 0.2f))
                                        .border(1.dp, PrimaryContainer, RoundedCornerShape(16.dp))
                                        .clickable { onStartDemo() }
                                        .padding(14.dp)
                                        .testTag("onboarding_start_demo_btn")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.RocketLaunch,
                                                contentDescription = null,
                                                tint = OnPrimaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.t("Vyskúšať verejné Demo (1-klik)", "Try Public Demo (1-tap)", "Öffentliche Demo testen (1-Klick)", "Vyzkoušet veřejné Demo (1 klik)"),
                                                color = OnSurface,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = s.t("Pripojí k demo.navidrome.org bez nutnosti servera", "Connects to demo.navidrome.org without a server", "Verbindet mit demo.navidrome.org ohne eigenen Server", "Připojí k demo.navidrome.org bez vlastního serveru"),
                                                color = OnSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SurfaceContainerHigh)
                                        .border(1.dp, Color(0xFF353444), RoundedCornerShape(16.dp))
                                        .clickable { onConnectOwnServer() }
                                        .padding(14.dp)
                                        .testTag("onboarding_connect_server_btn")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(SurfaceContainerHighest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Dns,
                                                contentDescription = null,
                                                tint = SecondaryFixed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.t("Mám vlastný Navidrome server", "I have my own Navidrome server", "Ich habe einen eigenen Navidrome-Server", "Mám vlastní Navidrome server"),
                                                color = OnSurface,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = s.t("Zadať adresu, používateľa a heslo", "Enter server URL, username & password", "Server-URL, Benutzername & Passwort eingeben", "Zadat adresu, uživatele a heslo"),
                                                color = OnSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        steps.indices.forEach { idx ->
                            val isSelected = idx == currentStep
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .height(6.dp)
                                    .width(if (isSelected) 22.dp else 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isSelected) Primary else OnSurfaceVariant.copy(alpha = 0.35f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep > 0) {
                            OutlinedButton(
                                onClick = { currentStep-- },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = OnSurface
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.t("Späť", "Back", "Zurück", "Zpět"))
                            }
                        } else {
                            TextButton(
                                onClick = onDismiss,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = OnSurfaceVariant
                                )
                            ) {
                                Text(s.t("Preskočiť", "Skip", "Überspringen", "Přeskočit"))
                            }
                        }

                        if (currentStep < steps.lastIndex) {
                            Button(
                                onClick = { currentStep++ },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = OnPrimary
                                )
                            ) {
                                Text(s.t("Ďalej", "Next", "Weiter", "Další"))
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = OnPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.t("Začať počúvať", "Start Listening", "Jetzt hören", "Začít poslouchat"))
                            }
                        }
                    }
                }
            }
        }
    }
}
