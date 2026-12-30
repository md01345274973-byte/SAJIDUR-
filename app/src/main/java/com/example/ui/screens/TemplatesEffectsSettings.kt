package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StudioPreferences
import com.example.data.model.BUILTIN_SFX
import com.example.data.model.BUILTIN_TEMPLATES
import com.example.data.model.ColorPreset
import com.example.data.model.SoundEffectItem
import com.example.data.model.StudioTemplate
import com.example.data.model.VfxType
import com.example.engine.DeviceCapabilities
import com.example.ui.components.SajidurBrandMark
import com.example.ui.components.StudioBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioTheme

@Composable
fun FunnySoundsLibraryScreen(
    previewingSfxId: String?,
    onPreviewSfx: (SoundEffectItem) -> Unit,
    onStopPreview: () -> Unit,
    onAddSfxToEditor: (SoundEffectItem) -> Unit
) {
    val palette = StudioTheme.palette
    val categories = remember { listOf("All", "Funny Comedy", "Reactions", "Meme", "Transitions") }
    var selectedCategory by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }

    val filtered = remember(selectedCategory, query) {
        BUILTIN_SFX.filter { sfx ->
            (selectedCategory == "All" || sfx.category == selectedCategory) &&
                (query.isBlank() || sfx.name.contains(query, ignoreCase = true) || sfx.category.contains(query, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Funny Sounds", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                    StudioBadge("${BUILTIN_SFX.size} FREE WAV", palette.pink)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Original royalty-free comedy, reaction, meme & transition audio. Preview live or tap Add to drop straight onto your video timeline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search cartoon laugh, boing, wow, drum roll…") },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.pink,
                    unfocusedBorderColor = palette.outline,
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.pink.copy(alpha = 0.16f),
                            selectedLabelColor = palette.pink,
                            containerColor = palette.surface,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { sfx ->
            val isPlaying = previewingSfxId == sfx.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                border = BorderStroke(1.dp, if (isPlaying) palette.pink else palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (isPlaying) Brush.linearGradient(palette.funnyGradient)
                                else Brush.linearGradient(listOf(palette.surfaceHigh, palette.surfaceHigh))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(sfx.emoji, fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sfx.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(sfx.category, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            Text("• ${sfx.durationMs}ms", fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, color = palette.textTertiary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { if (isPlaying) onStopPreview() else onPreviewSfx(sfx) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isPlaying) palette.pink.copy(alpha = 0.2f) else palette.primaryGlow,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    "Preview ${sfx.name}",
                                    tint = if (isPlaying) palette.pink else palette.primary
                                )
                            }
                        }
                        Surface(
                            onClick = { onAddSfxToEditor(sfx) },
                            shape = RoundedCornerShape(11.dp),
                            color = palette.emerald.copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, "Add ${sfx.name} to timeline", tint = palette.emerald)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun TemplatesBrowserContent(onApplyTemplate: (StudioTemplate) -> Unit) {
    val palette = StudioTheme.palette
    val categories = remember { listOf("All") + BUILTIN_TEMPLATES.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") BUILTIN_TEMPLATES
        else BUILTIN_TEMPLATES.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Studio Templates", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Pre-graded reels with Hollywood LUTs, transitions, and animated typography.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primaryGlow,
                            selectedLabelColor = palette.primary,
                            containerColor = palette.surface,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }
        }
        items(filtered.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { tpl ->
                    TemplatePreviewCard(template = tpl, onClick = { onApplyTemplate(tpl) }, modifier = Modifier.weight(1f))
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun EffectsCatalogContent(
    onLaunchVfx: (VfxType) -> Unit,
    onLaunchColorPreset: (ColorPreset) -> Unit
) {
    val palette = StudioTheme.palette
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Effects & Color LUTs", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Tap any of the 14 pro LUTs or VFX to launch right into the studio.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.ColorLens, null, tint = palette.secondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pro Color Grading LUTs (14)", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ColorPreset.entries.filter { it != ColorPreset.ORIGINAL }) { preset ->
                    Surface(
                        onClick = { onLaunchColorPreset(preset) },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface,
                        shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                        border = BorderStroke(1.dp, palette.outline),
                        modifier = Modifier.width(146.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(Color(preset.gradientStartHex), Color(preset.gradientEndHex))))
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(preset.label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(preset.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Visual Effects Library", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            }
        }

        items(VfxType.entries.filter { it != VfxType.NONE }) { vfx ->
            Surface(
                onClick = { onLaunchVfx(vfx) },
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(vfx.label, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Spacer(Modifier.width(8.dp))
                            StudioBadge(vfx.category.uppercase(), palette.primary)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(vfx.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(palette.primaryGlow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "Try ${vfx.label}", tint = palette.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsContent(
    preferences: StudioPreferences,
    capabilities: DeviceCapabilities,
    cacheSizeMb: Float,
    onUpdateDefaultRes: (String) -> Unit,
    onUpdateDefaultFps: (Int) -> Unit,
    onUpdateDefaultBitrate: (Int) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onToggleProxyPreview: (Boolean) -> Unit,
    onToggleSkinToneGuard: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onClearCache: () -> Unit
) {
    val palette = StudioTheme.palette
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Studio Settings", style = MaterialTheme.typography.displaySmall, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Switch themes, customize export defaults, and inspect hardware codec support.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }

        // Appearance Card — White Theme Default + Optional Dark Mode
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(palette.primaryGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.DarkMode, null, tint = palette.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Dark Mode (Optional)", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(
                                if (preferences.darkModeEnabled) "Obsidian dark studio active" else "Clean White studio active (Default)",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Switch(
                        checked = preferences.darkModeEnabled,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.primary),
                        modifier = Modifier.testTag("settings_dark_mode_switch")
                    )
                }
            }
        }

        // Export Defaults
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HighQuality, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Default Export Profile", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    Text("Resolution", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("720p HD", "1080p Full HD", "2K QHD", "4K Ultra HD")) { res ->
                            FilterChip(
                                selected = preferences.defaultResolution == res,
                                onClick = { onUpdateDefaultRes(res) },
                                label = { Text(res, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primaryGlow,
                                    selectedLabelColor = palette.primary
                                )
                            )
                        }
                    }
                    Text("Frame Rate (FPS)", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(24, 30, 60).forEach { fps ->
                            FilterChip(
                                selected = preferences.defaultFps == fps,
                                enabled = fps != 60 || capabilities.supports60Fps,
                                onClick = { onUpdateDefaultFps(fps) },
                                label = { Text("$fps FPS", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp) }
                            )
                        }
                    }
                    Text("Bitrate Preset", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(6 to "Standard", 12 to "High", 24 to "Cinema").forEach { (mbps, lbl) ->
                            FilterChip(
                                selected = preferences.defaultBitrateMbps == mbps,
                                onClick = { onUpdateDefaultBitrate(mbps) },
                                label = { Text("$lbl (${mbps}M)", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Studio Engine Toggles
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingToggleRow("Auto-Save Projects", "Persist timeline changes instantly to Room database", preferences.autoSaveEnabled, onToggleAutoSave)
                    SettingToggleRow("Optimized Preview Scaling", "Downscale segmentation previews for mid-range phones", preferences.proxyPreviewEnabled, onToggleProxyPreview)
                    SettingToggleRow("Natural Skin-Tone Guard", "Enabled by default on new clips to protect complexions", preferences.skinToneGuardDefault, onToggleSkinToneGuard)
                }
            }
        }

        // Hardware Codec Readout
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Memory, null, tint = palette.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Hardware Capability Check", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    CapabilityLine("H.264 (AVC) MP4 Encoder", capabilities.supportsAvcEncoder)
                    CapabilityLine("H.265 (HEVC) Encoder", capabilities.supportsHevcEncoder)
                    CapabilityLine("2K QHD Export", capabilities.supports2kExport)
                    CapabilityLine("4K Ultra HD Export", capabilities.supports4kExport)
                    CapabilityLine("60 FPS Hardware Encoding", capabilities.supports60Fps)
                    Text("Max reported encoder size: ${capabilities.maxEncoderSizeLabel}", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.textSecondary)
                }
            }
        }

        // Cache Cleanup
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Render & Export Cache", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("%.1f MB temporary files".format(cacheSizeMb), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = palette.textSecondary)
                    }
                    Button(
                        onClick = onClearCache,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.rose.copy(alpha = 0.14f), contentColor = palette.rose),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CleaningServices, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SajidurBrandMark(compact = true)
                Text(
                    "Version 2.0 • White Studio • 14 LUTs • 28 Funny WAV SFX",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    color = palette.textTertiary
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = StudioTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.primary)
        )
    }
}

@Composable
private fun CapabilityLine(label: String, supported: Boolean) {
    val palette = StudioTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CheckCircle, null, tint = if (supported) palette.emerald else palette.textTertiary.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                if (supported) "SUPPORTED" else "LIMITED",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = if (supported) palette.emerald else palette.secondary
            )
        }
    }
}
