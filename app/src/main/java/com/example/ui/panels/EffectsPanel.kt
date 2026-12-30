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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EffectConfig
import com.example.data.model.MediaClip
import com.example.data.model.TransitionType
import com.example.data.model.VfxType
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioSlider
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandRose
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioTheme

@Composable
fun EffectsPanel(
    clip: MediaClip?,
    onUpdateEffect: ((EffectConfig) -> EffectConfig) -> Unit
) {
    val palette = StudioTheme.palette
    if (clip == null) {
        Text("Select a clip to preview and apply visual effects & transitions.", color = palette.textSecondary, modifier = Modifier.padding(16.dp))
        return
    }
    val fx = clip.effect

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Visual Effects Library", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            StudioBadge("LIVE PREVIEW", palette.primary)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(VfxType.entries) { vfx ->
                val selected = fx.vfxType == vfx
                val grad = when (vfx) {
                    VfxType.CINEMATIC -> listOf(Color(0xFF0F172A), Color(0xFF334155))
                    VfxType.GLOW -> listOf(Color(0xFFFDE68A), Color(0xFFF59E0B))
                    VfxType.LIGHT_LEAK -> listOf(Color(0xFFFF6D00), Color(0xFFFF1744))
                    VfxType.GLITCH -> listOf(BrandCyan, BrandRose)
                    VfxType.VINTAGE_FILM -> listOf(Color(0xFF78350F), Color(0xFFD6D3D1))
                    VfxType.RGB_SPLIT -> listOf(Color(0xFFFF1744), BrandCyan)
                    VfxType.VHS -> listOf(BrandBlue, BrandViolet)
                    VfxType.NEON -> listOf(BrandCyan, BrandRose)
                    VfxType.LENS_FLARE -> listOf(BrandCyan, BrandAmber)
                    VfxType.FILM_GRAIN -> listOf(Color(0xFF475569), Color(0xFF94A3B8))
                    VfxType.MOTION_BLUR -> listOf(BrandBlue, BrandCyan)
                    VfxType.NONE -> listOf(palette.surfaceHigh, palette.outline)
                }
                Surface(
                    onClick = { onUpdateEffect { it.copy(vfxType = vfx) } },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) palette.primaryGlow else palette.surface,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.primary else palette.outline),
                    modifier = Modifier.width(102.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(grad))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = vfx.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) palette.primary else palette.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = vfx.category,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 8.sp,
                            color = palette.textTertiary
                        )
                    }
                }
            }
        }

        StudioSlider(
            label = "Effect Intensity",
            value = fx.intensity,
            valueRange = 0.1f..1.0f,
            onValueChange = { v -> onUpdateEffect { it.copy(intensity = v) } }
        )

        Text("Transition In", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TransitionType.entries) { tr ->
                FilterChip(
                    selected = fx.transitionIn == tr,
                    onClick = { onUpdateEffect { it.copy(transitionIn = tr) } },
                    label = { Text(tr.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.secondaryGlow,
                        selectedLabelColor = palette.secondary,
                        containerColor = palette.surfaceHigh,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        Text("Transition Out", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TransitionType.entries) { tr ->
                FilterChip(
                    selected = fx.transitionOut == tr,
                    onClick = { onUpdateEffect { it.copy(transitionOut = tr) } },
                    label = { Text(tr.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primaryGlow,
                        selectedLabelColor = palette.primary,
                        containerColor = palette.surfaceHigh,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        StudioSlider(
            label = "Transition Duration",
            value = fx.transitionDurationMs.toFloat(),
            valueRange = 200f..1500f,
            valueLabel = "${fx.transitionDurationMs} ms",
            accentColor = palette.secondary,
            onValueChange = { v -> onUpdateEffect { it.copy(transitionDurationMs = v.toLong()) } }
        )
        Spacer(Modifier.height(6.dp))
    }
}
