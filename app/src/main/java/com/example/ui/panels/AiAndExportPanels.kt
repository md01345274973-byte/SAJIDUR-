package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BackgroundConfig
import com.example.data.model.BackgroundMode
import com.example.data.model.EnhanceConfig
import com.example.data.model.ExportResolution
import com.example.data.model.ExportSettings
import com.example.data.model.MediaClip
import com.example.engine.DeviceCapabilities
import com.example.engine.ExportState
import com.example.engine.MediaUtils
import com.example.ui.components.SajidurBrandMark
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioSlider
import com.example.ui.components.ToolActionChip
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StudioTheme
import java.io.File

private val STUDIO_BG_COLORS = listOf(0xFFFFFFFFL, 0xFF0A1628L, 0xFF1A1026L, 0xFF0D2818L, 0xFF2563EBL, 0xFFF97316L)

@Composable
fun AiBackgroundPanel(
    clip: MediaClip?,
    isProcessing: Boolean,
    statusNote: String?,
    onUpdateBackground: ((BackgroundConfig) -> BackgroundConfig) -> Unit,
    onRunSegmentation: () -> Unit,
    onClearAi: () -> Unit,
    onImportCustomBackground: () -> Unit
) {
    val palette = StudioTheme.palette
    if (clip == null) {
        Text("Import a clip to use ML Kit Subject Segmentation or Chroma Key.", color = palette.textSecondary, modifier = Modifier.padding(16.dp))
        return
    }
    val bg = clip.background

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.primaryGlow,
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = statusNote ?: "Powered by on-device ML Kit Selfie Segmentation & Chroma Keying (offline preview). Full per-frame video matting requires extra cloud GPU resources.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BackgroundMode.entries) { mode ->
                FilterChip(
                    selected = bg.mode == mode,
                    onClick = {
                        onUpdateBackground { it.copy(mode = mode) }
                        if (mode == BackgroundMode.NONE) onClearAi()
                    },
                    label = { Text(mode.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primaryGlow,
                        selectedLabelColor = palette.primary,
                        containerColor = palette.surfaceHigh,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onRunSegmentation,
                enabled = !isProcessing && bg.mode != BackgroundMode.NONE,
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimaryAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isProcessing) "Processing…" else "Detect Subject & Apply", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            ToolActionChip(
                icon = Icons.Rounded.AddPhotoAlternate,
                label = "Custom BG",
                accent = palette.secondary,
                onClick = onImportCustomBackground
            )
        }

        if (bg.mode == BackgroundMode.IMAGE_PRESET || bg.mode == BackgroundMode.CHROMA_GREEN || bg.mode == BackgroundMode.CHROMA_BLUE) {
            Text("Studio Backdrops", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("cinematic", "City Noir", R.drawable.img_template_cinematic),
                    Triple("neon", "Cyber Neon", R.drawable.img_template_neon),
                    Triple("golden", "Golden Peak", R.drawable.img_template_golden)
                ).forEach { (key, label, resId) ->
                    val chosen = bg.presetBackdropKey == key
                    Surface(
                        onClick = { onUpdateBackground { it.copy(presetBackdropKey = key, customBgUri = null) } },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface,
                        border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) palette.primary else palette.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column {
                            AsyncImage(
                                model = resId,
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            )
                            Text(label, fontSize = 10.sp, color = if (chosen) palette.primary else palette.textPrimary, modifier = Modifier.padding(5.dp))
                        }
                    }
                }
            }
        }

        if (bg.mode == BackgroundMode.SOLID_COLOR) {
            Text("Studio Solid Color", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(STUDIO_BG_COLORS) { hex ->
                    val chosen = bg.solidColorHex == hex
                    Surface(
                        onClick = { onUpdateBackground { it.copy(solidColorHex = hex) } },
                        shape = CircleShape,
                        color = Color(hex),
                        border = BorderStroke(if (chosen) 3.dp else 1.dp, if (chosen) palette.primary else palette.outline),
                        modifier = Modifier.size(38.dp)
                    ) {}
                }
            }
        }

        if (bg.mode == BackgroundMode.BLUR) {
            StudioSlider("Background Blur Strength", bg.blurRadius, 4f..36f, valueLabel = "${bg.blurRadius.toInt()} px", onValueChange = { v -> onUpdateBackground { it.copy(blurRadius = v) } })
        }

        if (bg.mode == BackgroundMode.CHROMA_GREEN || bg.mode == BackgroundMode.CHROMA_BLUE) {
            StudioSlider("Chroma Tolerance", bg.chromaTolerance, 0.1f..0.75f, accentColor = palette.emerald, onValueChange = { v -> onUpdateBackground { it.copy(chromaTolerance = v) } })
            StudioSlider("Edge Feathering", bg.chromaFeather, 0.02f..0.35f, accentColor = palette.emerald, onValueChange = { v -> onUpdateBackground { it.copy(chromaFeather = v) } })
        }

        if (bg.mode != BackgroundMode.NONE) {
            StudioSlider("Background Scale", bg.bgScale, 0.8f..2.2f, valueLabel = "${(bg.bgScale * 100).toInt()}%", accentColor = palette.secondary, onValueChange = { v -> onUpdateBackground { it.copy(bgScale = v) } })
            StudioSlider("Background Offset X", bg.bgOffsetX, -0.5f..0.5f, accentColor = palette.secondary, onValueChange = { v -> onUpdateBackground { it.copy(bgOffsetX = v) } })
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun AiEnhancePanel(
    clip: MediaClip?,
    compareBeforeAfter: Boolean,
    onToggleCompare: () -> Unit,
    onUpdateEnhance: ((EnhanceConfig) -> EnhanceConfig) -> Unit
) {
    val palette = StudioTheme.palette
    if (clip == null) {
        Text("Select a clip to enhance lighting, clarity, and sharpness.", color = palette.textSecondary, modifier = Modifier.padding(16.dp))
        return
    }
    val e = clip.enhance

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI Quality Enhancement", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                StudioBadge(if (e.enabled) "ACTIVE" else "OFF", if (e.enabled) palette.emerald else palette.textTertiary)
            }
            Switch(
                checked = e.enabled,
                onCheckedChange = { on -> onUpdateEnhance { it.copy(enabled = on) } },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.emerald)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToolActionChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "One-Tap Restore",
                    selected = e.enabled && e.lowLightLift > 0.4f,
                    accent = palette.emerald,
                    onClick = { onUpdateEnhance { it.copy(enabled = true, lowLightLift = 0.55f, noiseReduction = 0.40f, sharpen = 0.48f) } }
                )
            }
            item {
                ToolActionChip(
                    icon = Icons.Rounded.Compare,
                    label = if (compareBeforeAfter) "Comparing Split" else "Before / After",
                    selected = compareBeforeAfter,
                    accent = palette.primary,
                    onClick = onToggleCompare
                )
            }
        }

        StudioSlider("Natural Low-Light Lift", e.lowLightLift, 0f..1f, accentColor = palette.secondary, onValueChange = { v -> onUpdateEnhance { it.copy(enabled = true, lowLightLift = v) } })
        StudioSlider("Noise Reduction", e.noiseReduction, 0f..1f, accentColor = palette.emerald, onValueChange = { v -> onUpdateEnhance { it.copy(enabled = true, noiseReduction = v) } })
        StudioSlider("AI Sharpening & Clarity", e.sharpen, 0f..1f, onValueChange = { v -> onUpdateEnhance { it.copy(enabled = true, sharpen = v) } })

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Video Stabilization (Experimental)", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Text("Applies edge crop margin for steady framing on export.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
            Switch(checked = e.stabilizeEnabled, onCheckedChange = { on -> onUpdateEnhance { it.copy(enabled = true, stabilizeEnabled = on) } })
        }

        Text("Export Upscaling Target", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Off", "1080p", "2K", "4K")) { tgt ->
                FilterChip(
                    selected = e.upscaleTarget == tgt,
                    onClick = { onUpdateEnhance { it.copy(enabled = tgt != "Off", upscaleTarget = tgt) } },
                    label = { Text(tgt, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.violet.copy(alpha = 0.16f),
                        selectedLabelColor = palette.violet,
                        containerColor = palette.surfaceHigh,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    settings: ExportSettings,
    capabilities: DeviceCapabilities,
    totalDurationMs: Long,
    exportState: ExportState,
    onUpdateSettings: ((ExportSettings) -> ExportSettings) -> Unit,
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onShareFile: (File) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = StudioTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val estSizeMb = ((settings.bitrateMbps * (totalDurationMs / 1000f)) / 8f).coerceAtLeast(0.4f)

    ModalBottomSheet(
        onDismissRequest = { if (exportState !is ExportState.Running) onDismiss() },
        sheetState = sheetState,
        containerColor = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // New Brand Logo Header on Export Screen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SajidurBrandMark(compact = true)
                    Text(
                        text = "Export MP4 • Media3 Hardware Encoder",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = palette.primary
                    )
                }
                StudioBadge("EST. %.1f MB".format(estSizeMb), palette.secondary)
            }

            when (exportState) {
                is ExportState.Running -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceHigh,
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(exportState.stage, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${exportState.progressPercent}%", fontFamily = JetBrainsMonoFamily, color = palette.primary, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { exportState.progressPercent / 100f },
                                color = palette.primary,
                                trackColor = palette.outline,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            OutlinedButton(
                                onClick = onCancelExport,
                                border = BorderStroke(1.dp, palette.rose),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Close, null, tint = palette.rose)
                                Spacer(Modifier.width(6.dp))
                                Text("Cancel Export", color = palette.rose)
                            }
                        }
                    }
                }

                is ExportState.Completed -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.emerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, palette.emerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = palette.emerald, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Export Complete!", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    Text(
                                        text = if (exportState.galleryUri != null) "Saved to Gallery • Movies/SajidurPro" else "Saved locally",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.emerald
                                    )
                                }
                            }
                            Text(
                                text = "%.2f MB • %s".format(exportState.fileSizeMb, MediaUtils.formatShortDuration(exportState.durationMs)),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onShareFile(exportState.file) },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimaryAccent),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share MP4", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                                    Text("Done", color = palette.textPrimary)
                                }
                            }
                        }
                    }
                }

                is ExportState.Failed -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.rose.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, palette.rose),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, null, tint = palette.rose)
                                Spacer(Modifier.width(8.dp))
                                Text("Export Failed", style = MaterialTheme.typography.titleSmall, color = palette.rose)
                            }
                            Text(exportState.message, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                            Button(
                                onClick = onStartExport,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimaryAccent),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Retry Export", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                ExportState.Idle -> {
                    Text("Resolution", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ExportResolution.entries) { res ->
                            val supported = when (res) {
                                ExportResolution.UHD_4K -> capabilities.supports4kExport
                                ExportResolution.QHD_2K -> capabilities.supports2kExport
                                else -> true
                            }
                            FilterChip(
                                selected = settings.resolution == res,
                                onClick = { onUpdateSettings { it.copy(resolution = res) } },
                                label = {
                                    Column {
                                        Text(res.label, fontSize = 11.sp)
                                        Text(
                                            if (supported) res.badge else "CHECK",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 8.sp,
                                            color = if (supported) palette.secondary else palette.rose
                                        )
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primaryGlow,
                                    selectedLabelColor = palette.primary,
                                    containerColor = palette.surfaceHigh,
                                    labelColor = palette.textSecondary
                                )
                            )
                        }
                    }

                    Text("Frame Rate (FPS)", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(24, 30, 60).forEach { fps ->
                            val supported = fps != 60 || capabilities.supports60Fps
                            FilterChip(
                                selected = settings.fps == fps,
                                enabled = supported,
                                onClick = { onUpdateSettings { it.copy(fps = fps) } },
                                label = { Text("$fps FPS", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.secondaryGlow,
                                    selectedLabelColor = palette.secondary,
                                    containerColor = palette.surfaceHigh,
                                    labelColor = palette.textSecondary
                                )
                            )
                        }
                    }

                    StudioSlider(
                        label = "Video Bitrate",
                        value = settings.bitrateMbps.toFloat(),
                        valueRange = 4f..40f,
                        valueLabel = "${settings.bitrateMbps} Mbps",
                        onValueChange = { v -> onUpdateSettings { it.copy(bitrateMbps = v.toInt()) } }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Include Audio Tracks", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                        Switch(checked = settings.includeAudio, onCheckedChange = { on -> onUpdateSettings { it.copy(includeAudio = on) } })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Burn Text & Subtitles", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                        Switch(checked = settings.burnSubtitles, onCheckedChange = { on -> onUpdateSettings { it.copy(burnSubtitles = on) } })
                    }

                    Button(
                        onClick = onStartExport,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(BrandBlue, BrandCyan, BrandAmber)))
                            .testTag("start_export_button")
                    ) {
                        Icon(Icons.Rounded.FileDownload, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Export MP4 to Device",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
