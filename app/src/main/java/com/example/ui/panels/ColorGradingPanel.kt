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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ColorGrade
import com.example.data.model.ColorPreset
import com.example.data.model.MediaClip
import com.example.ui.components.StudioSlider
import com.example.ui.components.ToolActionChip
import com.example.ui.theme.StudioTheme

@Composable
fun ColorGradingPanel(
    clip: MediaClip?,
    compareBeforeAfter: Boolean,
    onToggleCompare: () -> Unit,
    onAutoNatural: () -> Unit,
    onReset: () -> Unit,
    onUpdateGrade: ((ColorGrade) -> ColorGrade) -> Unit
) {
    val palette = StudioTheme.palette
    if (clip == null) {
        Text(
            "Select a clip to apply cinematic color grading.",
            color = palette.textSecondary,
            modifier = Modifier.padding(16.dp)
        )
        return
    }
    val g = clip.colorGrade
    val categories = remember { listOf("All") + ColorPreset.entries.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    val presets = remember(selectedCategory) {
        if (selectedCategory == "All") ColorPreset.entries
        else ColorPreset.entries.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick action row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToolActionChip(
                    icon = Icons.Rounded.AutoFixHigh,
                    label = "Auto Natural",
                    selected = g.presetName == "Auto Natural",
                    accent = palette.emerald,
                    onClick = onAutoNatural
                )
            }
            item {
                ToolActionChip(
                    icon = Icons.Rounded.Compare,
                    label = if (compareBeforeAfter) "Comparing" else "Before/After",
                    selected = compareBeforeAfter,
                    accent = palette.primary,
                    onClick = onToggleCompare
                )
            }
            item {
                ToolActionChip(
                    icon = Icons.Rounded.RestartAlt,
                    label = "Reset",
                    accent = palette.secondary,
                    onClick = onReset
                )
            }
        }

        // Preset Intensity Slider (real-time blend!)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                StudioSlider(
                    label = "Preset Intensity • ${g.presetName}",
                    value = g.presetIntensity,
                    valueRange = 0f..1f,
                    valueLabel = "${(g.presetIntensity * 100).toInt()}%",
                    accentColor = palette.primary,
                    onValueChange = { v -> onUpdateGrade { it.copy(presetIntensity = v) } }
                )
            }
        }

        // Category filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = cat == selectedCategory,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primaryGlow,
                        selectedLabelColor = palette.primary,
                        containerColor = palette.surfaceHigh,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        // 14 Built-in Professional LUT Presets
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets) { preset ->
                val selected = g.presetName == preset.label || (g.isDefault() && preset == ColorPreset.ORIGINAL)
                val colors = listOf(Color(preset.gradientStartHex), Color(preset.gradientEndHex))
                Surface(
                    onClick = {
                        onUpdateGrade {
                            preset.grade.copy(
                                naturalSkinTone = g.naturalSkinTone && preset != ColorPreset.NOIR_BW,
                                presetIntensity = if (preset == ColorPreset.ORIGINAL) 1f else 0.85f
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) palette.primaryGlow else palette.surface,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.primary else palette.outline),
                    modifier = Modifier.width(102.dp)
                ) {
                    Column(modifier = Modifier.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(colors))
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = preset.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) palette.primary else palette.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = preset.subtitle,
                            fontSize = 8.sp,
                            color = palette.textTertiary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Natural Skin-Tone Preservation Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, if (g.naturalSkinTone) palette.emerald.copy(alpha = 0.6f) else palette.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.FaceRetouchingNatural, null, tint = palette.emerald, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Natural Skin-Tone Preservation", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("Protects natural complexion during grading.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
                Switch(
                    checked = g.naturalSkinTone,
                    onCheckedChange = { enabled -> onUpdateGrade { it.copy(naturalSkinTone = enabled) } },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = palette.emerald
                    )
                )
            }
        }

        // Precision Manual Sliders
        StudioSlider("Brightness", g.brightness, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(brightness = v, presetName = "Custom") } })
        StudioSlider("Exposure", g.exposure, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(exposure = v, presetName = "Custom") } }, accentColor = palette.secondary)
        StudioSlider("Contrast", g.contrast, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(contrast = v, presetName = "Custom") } })
        StudioSlider("Saturation", g.saturation, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(saturation = v, presetName = "Custom") } })
        StudioSlider("Vibrance", g.vibrance, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(vibrance = v, presetName = "Custom") } }, accentColor = palette.emerald)
        StudioSlider("Temperature (Cool ↔ Warm)", g.temperature, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(temperature = v, presetName = "Custom") } }, accentColor = palette.secondary)
        StudioSlider("Tint (Green ↔ Magenta)", g.tint, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(tint = v, presetName = "Custom") } }, accentColor = palette.violet)
        StudioSlider("Highlights", g.highlights, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(highlights = v, presetName = "Custom") } })
        StudioSlider("Shadows", g.shadows, -1f..1f, onValueChange = { v -> onUpdateGrade { it.copy(shadows = v, presetName = "Custom") } })
        StudioSlider("Sharpness", g.sharpness, 0f..1f, onValueChange = { v -> onUpdateGrade { it.copy(sharpness = v, presetName = "Custom") } })
        StudioSlider("Clarity", g.clarity, 0f..1f, onValueChange = { v -> onUpdateGrade { it.copy(clarity = v, presetName = "Custom") } })
        Spacer(Modifier.height(6.dp))
    }
}
