package com.ddvoicechanger.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ddvoicechanger.app.audio.OutputRouteMode
import com.ddvoicechanger.app.audio.VoiceEngineController
import com.ddvoicechanger.app.audio.VoiceForegroundService
import com.ddvoicechanger.app.audio.VoiceMode
import com.ddvoicechanger.app.audio.VoiceUiState
import kotlin.math.roundToInt

private val IOSBlue = Color(0xFF0A84FF)
private val IOSPurple = Color(0xFF5E5CE6)
private val IOSPink = Color(0xFFFF2D55)
private val IOSGreen = Color(0xFF30D158)
private val IOSRed = Color(0xFFFF453A)
private val IOSAmber = Color(0xFFFFD60A)
private val IOSBackground = Color(0xFF070A12)
private val IOSCardText = Color(0xFFF5F5F7)
private val IOSMuted = Color(0xFF98A2B3)

@Composable
fun VoiceStudioScreen() {
    val ctx = LocalContext.current
    val state by VoiceEngineController.state.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        VoiceEngineController.init(ctx)
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val micOk = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micOk) {
            VoiceForegroundService.startLiveService(ctx)
        } else {
            Toast.makeText(ctx, "Microphone permission is needed to transform voice", Toast.LENGTH_LONG).show()
        }
    }

    val recordPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            VoiceForegroundService.startVoiceNoteService(ctx)
        } else {
            Toast.makeText(ctx, "Microphone permission required to record", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestPermissionsAndStartLive() {
        val needed = buildList {
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (state.autoCallPromptEnabled &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.READ_PHONE_STATE)
            }
        }
        if (needed.isEmpty()) {
            VoiceForegroundService.startLiveService(ctx)
        } else {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF101828), IOSBackground, Color(0xFF030405))
                )
            )
    ) {
        IOSBackgroundGlow()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            StudioHeader(
                state = state,
                onToggleLive = {
                    if (state.isLiveActive) {
                        VoiceForegroundService.stopServiceAndEngine(ctx)
                    } else {
                        requestPermissionsAndStartLive()
                    }
                },
            )

            IOSSegmentedControl(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (selectedTab == 0) {
                    StudioTabContent(
                        state = state,
                        onToggleRecord = {
                            if (state.isRecordingNote) {
                                VoiceEngineController.stopVoiceNoteRecording(
                                    stopEngineIfSilent = !state.isLiveActive || state.routeMode == OutputRouteMode.QUIET_RECORD
                                )
                            } else {
                                if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    VoiceForegroundService.startVoiceNoteService(ctx)
                                } else {
                                    recordPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        onShareNote = {
                            val intent = VoiceEngineController.buildShareVoiceNoteIntent(ctx)
                            if (intent != null) {
                                ctx.startActivity(Intent.createChooser(intent, "Send Voice Note to WhatsApp / Chat"))
                            }
                        },
                        onActivateCall = { requestPermissionsAndStartLive() },
                    )
                } else {
                    CallsGuideTab()
                }
            }
        }
    }
}

@Composable
private fun IOSBackgroundGlow() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(IOSPurple.copy(alpha = 0.32f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.12f),
                radius = size.width * 0.95f,
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(IOSBlue.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(size.width * 0.95f, size.height * 0.35f),
                radius = size.width * 0.85f,
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(IOSPink.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * 0.55f, size.height * 0.95f),
                radius = size.width * 0.90f,
            )
        )
    }
}

@Composable
private fun StudioHeader(state: VoiceUiState, onToggleLive: () -> Unit) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentPadding = 18.dp,
        accent = if (state.isLiveActive) IOSRed else IOSBlue,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(IOSBlue, IOSPurple))),
                contentAlignment = Alignment.Center,
            ) {
                Text("◉", color = Color.White, fontSize = 23.sp)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    "ddvoicechanger",
                    color = IOSMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    "Voice Studio",
                    color = IOSCardText,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (state.isLiveActive) IOSGreen else IOSMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        state.statusText,
                        color = IOSMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            GlassPill(
                text = if (state.isLiveActive) "DSP ${"%.1f".format(state.procMs)} ms" else "48 kHz · Ready",
                accent = if (state.isLiveActive) IOSGreen else IOSBlue,
            )
        }
        GlassButton(
            text = if (state.isLiveActive) "■  Stop & Restore Clean Mic" else "▶  Start Voice Changer",
            onClick = onToggleLive,
            modifier = Modifier.fillMaxWidth(),
            accent = if (state.isLiveActive) IOSRed else IOSBlue,
        )
    }
}

@Composable
private fun IOSSegmentedControl(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf("Studio", "Calls").forEachIndexed { index, label ->
            val selected = selectedTab == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (selected) Color.White else IOSMuted,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioTabContent(
    state: VoiceUiState,
    onToggleRecord: () -> Unit,
    onShareNote: () -> Unit,
    onActivateCall: () -> Unit,
) {
    val ctx = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AnimatedVisibility(visible = state.callPromptPending) {
            LiquidGlassCard(accent = IOSBlue) {
                Text(
                    "Call Active on Clean Mic",
                    color = IOSCardText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Text(
                    "Activate ${state.mode.title}?",
                    color = IOSMuted,
                    fontSize = 12.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton("Activate Live", onActivateCall, accent = IOSGreen)
                    GlassButton(
                        "Keep Clean Mic",
                        { VoiceEngineController.dismissCallPrompt(ctx) },
                        secondary = true,
                    )
                }
            }
        }

        if (state.errorText != null) {
            LiquidGlassCard(accent = IOSRed) {
                Text(
                    state.errorText.orEmpty(),
                    color = Color(0xFFFFD7D5),
                    fontSize = 12.sp,
                )
            }
        }

        if (state.routeMode == OutputRouteMode.MONITOR_HEADSET && !state.hasHeadsetOrUsbConnected) {
            LiquidGlassCard(accent = IOSAmber) {
                Text(
                    "Plug wired earphones or choose Silent / Voice Note Only so the speaker does not echo into the mic.",
                    color = Color(0xFFFFF3C4),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        SectionHeader("Voice Presets", "${VoiceMode.entries.size} modes")
        val modes = VoiceMode.entries
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            modes.chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowModes.forEach { mode ->
                        VoicePresetCard(mode, state.mode == mode, Modifier.weight(1f)) {
                            VoiceEngineController.selectMode(mode)
                        }
                    }
                    if (rowModes.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        LiquidGlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Voice Tuning", color = IOSCardText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { VoiceEngineController.resetDefaults() }) {
                    Text("↺ Reset", color = IOSBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            TuningSliderRow(
                label = "Pitch Shift",
                value = state.pitchSt,
                range = -12f..16f,
                display = "${if (state.pitchSt >= 0) "+" else ""}${"%.1f".format(state.pitchSt)} st",
                onChange = { VoiceEngineController.updateTuning(pitchSt = (it * 2f).roundToInt() / 2f) },
            )
            TuningSliderRow(
                label = "Formant / Tilt",
                value = state.formantSt,
                range = -6f..6f,
                display = "${if (state.formantSt >= 0) "+" else ""}${"%.1f".format(state.formantSt)} st",
                onChange = { VoiceEngineController.updateTuning(formantSt = (it * 2f).roundToInt() / 2f) },
            )
            TuningSliderRow(
                label = "Noise Gate",
                value = state.gateDb,
                range = -65f..-25f,
                display = "${state.gateDb.roundToInt()} dB",
                onChange = { VoiceEngineController.updateTuning(gateDb = it.roundToInt().toFloat()) },
            )
        }

        LiquidGlassCard {
            Text("Live Audio Monitor", color = IOSCardText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.20f))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                state.spectrumBars.forEach { bar ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((6f + bar * 40f).dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        if (state.mode == VoiceMode.INDIAN_FEMALE) IOSPink else IOSBlue,
                                        IOSPurple,
                                    )
                                )
                            )
                    )
                }
            }
            DbMeterRow("Mic In", state.micInDb, IOSBlue)
            DbMeterRow("Voice Out", state.voiceOutDb, IOSGreen)
        }

        LiquidGlassCard {
            Text("Voice Note", color = IOSCardText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Share to WhatsApp, Telegram, or Discord",
                color = IOSMuted,
                fontSize = 12.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(
                    text = if (state.isRecordingNote) "■  Stop Recording" else "●  Record Voice Note",
                    onClick = onToggleRecord,
                    modifier = Modifier.weight(1f),
                    accent = if (state.isRecordingNote) IOSRed else IOSBlue,
                    secondary = !state.isRecordingNote,
                )
                if (state.hasRecordedNote) {
                    GlassButton(
                        text = if (state.isPlayingNote) "■  Stop" else "▶  ${"%.1f".format(state.recordedDurationSec)}s",
                        onClick = { VoiceEngineController.togglePreviewPlayback() },
                        secondary = true,
                    )
                }
            }
            if (state.hasRecordedNote) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GlassButton(
                        text = "Share to Chats",
                        onClick = onShareNote,
                        modifier = Modifier.weight(1f),
                        accent = IOSGreen,
                    )
                    GlassButton(
                        text = "Clear",
                        onClick = { VoiceEngineController.deleteRecordedNote() },
                        secondary = true,
                    )
                }
            }
        }

        LiquidGlassCard {
            Text("Routing & Automation", color = IOSCardText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutputRouteMode.entries.forEach { route ->
                    FilterChip(
                        selected = state.routeMode == route,
                        onClick = { VoiceEngineController.setRouteMode(route) },
                        label = { Text(route.label, fontSize = 11.sp) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IOSBlue.copy(alpha = 0.28f),
                            selectedLabelColor = Color.White,
                            labelColor = IOSMuted,
                        ),
                    )
                }
            }
            ToggleRow("Hear Transformed Output", state.monitorEnabled) {
                VoiceEngineController.setMonitorEnabled(it)
            }
            ToggleRow("Call-Aware Prompt", state.autoCallPromptEnabled) {
                VoiceEngineController.setAutoCallPrompt(it)
            }
            ToggleRow("Keep Running in Background", state.keepAliveInBackground) {
                VoiceEngineController.setKeepAliveInBackground(it)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun VoicePresetCard(
    mode: VoiceMode,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val accent = if (mode == VoiceMode.INDIAN_FEMALE) IOSPink else IOSBlue
    LiquidGlassCard(
        modifier = modifier,
        active = active,
        accent = accent,
        contentPadding = 14.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(modeIcon(mode), color = accent, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                mode.badge,
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (active) {
                Text("✓", color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(mode.title, color = IOSCardText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(
            mode.description,
            color = IOSMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun modeIcon(mode: VoiceMode): String = when (mode) {
    VoiceMode.INDIAN_FEMALE, VoiceMode.CWE -> "✦"
    VoiceMode.DEEP_BASS, VoiceMode.CWO -> "▼"
    VoiceMode.BROADCAST -> "●"
    VoiceMode.BYPASS -> "○"
    VoiceMode.ROBOT -> "R"
    VoiceMode.ALIEN -> "A"
    VoiceMode.MONSTER -> "M"
    VoiceMode.ECHO -> "≈"
}

@Composable
private fun SectionHeader(title: String, trailing: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = IOSCardText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        if (trailing != null) {
            Text(trailing, color = IOSMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    active: Boolean = false,
    accent: Color = IOSBlue,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (active) 0.18f else 0.11f),
                        accent.copy(alpha = if (active) 0.16f else 0.07f),
                        Color.White.copy(alpha = 0.04f),
                    )
                )
            )
            .border(
                width = if (active) 1.5.dp else 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (active) 0.55f else 0.28f),
                        accent.copy(alpha = if (active) 0.65f else 0.12f),
                        Color.White.copy(alpha = 0.08f),
                    )
                ),
                shape = shape,
            )
            .then(clickModifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.42f),
                                Color.Transparent,
                            )
                        )
                    )
            )
            content()
        }
    }
}

@Composable
private fun GlassPill(text: String, accent: Color = IOSBlue) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = IOSBlue,
    secondary: Boolean = false,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(999.dp)
    val background = if (secondary) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.06f),
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                accent.copy(alpha = 0.95f),
                accent.copy(alpha = 0.72f),
            )
        )
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(
                1.dp,
                Color.White.copy(alpha = if (secondary) 0.20f else 0.28f),
                shape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun TuningSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, color = IOSCardText, fontSize = 13.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text(display, color = Color(0xFFD7E3FF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = IOSBlue,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f),
            ),
        )
    }
}

@Composable
private fun DbMeterRow(label: String, db: Float, color: Color) {
    val norm = ((db + 60f) / 60f).coerceIn(0f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, color = IOSMuted, fontSize = 11.sp, modifier = Modifier.width(64.dp))
        LinearProgressIndicator(
            progress = { norm },
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.12f),
        )
        Text(
            "${db.roundToInt()} dB",
            color = Color(0xFFD7E3FF),
            fontSize = 10.sp,
            modifier = Modifier.width(44.dp),
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = Color(0xFFE5E7EB),
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = IOSGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.18f),
            ),
        )
    }
}

@Composable
private fun CallsGuideTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader("Calls & Sharing", "iOS Glass Guide")
        LiquidGlassCard(accent = IOSAmber) {
            Text(
                "Panggilan cellular biasa tidak bisa diubah",
                color = IOSCardText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Android tanpa root membatasi app mengakses mic panggilan. Gunakan headset untuk real-time, rekaman voice note, atau aplikasi VoIP yang mendukung virtual microphone.",
                color = Color(0xFFFFF3C4),
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
        GuideCard(
            number = "1",
            title = "WhatsApp, Telegram & Discord Voice Notes",
            body = "Open Studio, choose a voice, tap Record Voice Note, preview the result, then share it directly to your favorite chat app.",
        )
        GuideCard(
            number = "2",
            title = "Live Phone, WhatsApp & Discord Calls",
            body = "Stock unrooted Android does not allow apps to replace another app's internal microphone stream cleanly. For real-time live calls:\n" +
                "• USB-C / TRRS Loopback Adapter: choose Headset / USB-C Loopback and route the adapter output to your calling headset.\n" +
                "• External / Second-Device Call: choose Speakerphone (External Call) when calling on a nearby phone or PC.\n" +
                "• Windows Virtual Cable: for internal desktop WhatsApp, Discord & Phone Link calls, use the PC ddvoicechanger app.",
        )
        GuideCard(
            number = "3",
            title = "Clean Mic Guarantee",
            body = "Whenever you tap Stop & Restore Clean Mic or hang up a call, the app releases AudioRecord/AudioTrack and restores Android AudioManager.MODE_NORMAL so normal calls always hear your natural voice.",
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun GuideCard(number: String, title: String, body: String) {
    LiquidGlassCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(IOSBlue.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(number, color = IOSBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(title, color = IOSCardText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(body, color = IOSMuted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}
