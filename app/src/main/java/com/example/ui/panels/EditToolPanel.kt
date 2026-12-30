package com.example.ui.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CallMerge
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Rotate90DegreesCw
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AspectRatioOption
import com.example.data.model.ClipType
import com.example.data.model.MediaClip
import com.example.engine.MediaUtils
import com.example.ui.components.StudioSlider
import com.example.ui.components.ToolActionChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioTheme

@Composable
fun EditToolPanel(
    clip: MediaClip?,
    aspectRatio: AspectRatioOption,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onMergeNext: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onDelete: () -> Unit,
    onUpdateClip: ((MediaClip) -> MediaClip) -> Unit,
    onChangeRatio: (AspectRatioOption) -> Unit
) {
    val palette = StudioTheme.palette
    if (clip == null) {
        Text(
            text = "Import or select a clip on the timeline to cut, trim, transform, or adjust speed.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.padding(16.dp)
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 12.dp)
        ) {
            item { ToolActionChip(Icons.Rounded.ContentCut, "Split", onClick = onSplit) }
            item { ToolActionChip(Icons.Rounded.CallMerge, "Merge", onClick = onMergeNext) }
            item { ToolActionChip(Icons.Rounded.ContentCopy, "Duplicate", onClick = onDuplicate) }
            item { ToolActionChip(Icons.AutoMirrored.Rounded.ArrowBack, "Left", onClick = onMoveLeft) }
            item { ToolActionChip(Icons.AutoMirrored.Rounded.ArrowForward, "Right", onClick = onMoveRight) }
            item {
                ToolActionChip(
                    Icons.Rounded.FastRewind,
                    if (clip.reversed) "Reversed" else "Reverse",
                    selected = clip.reversed,
                    accent = palette.secondary,
                    onClick = { onUpdateClip { it.copy(reversed = !it.reversed) } }
                )
            }
            item {
                ToolActionChip(
                    Icons.Rounded.Rotate90DegreesCw,
                    "Rotate ${clip.rotationDeg}°",
                    onClick = { onUpdateClip { it.copy(rotationDeg = (it.rotationDeg + 90) % 360) } }
                )
            }
            item {
                ToolActionChip(
                    Icons.Rounded.Flip,
                    "Flip H",
                    selected = clip.flipHorizontal,
                    onClick = { onUpdateClip { it.copy(flipHorizontal = !it.flipHorizontal) } }
                )
            }
            item {
                ToolActionChip(
                    Icons.Rounded.Flip,
                    "Flip V",
                    selected = clip.flipVertical,
                    onClick = { onUpdateClip { it.copy(flipVertical = !it.flipVertical) } }
                )
            }
            item {
                ToolActionChip(
                    if (clip.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    if (clip.muted) "Muted" else "Audio On",
                    selected = clip.muted,
                    accent = palette.rose,
                    onClick = { onUpdateClip { it.copy(muted = !it.muted) } }
                )
            }
            item {
                ToolActionChip(
                    Icons.Rounded.DeleteOutline,
                    "Delete",
                    accent = palette.rose,
                    onClick = onDelete
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Canvas", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AspectRatioOption.entries) { ratio ->
                    FilterChip(
                        selected = aspectRatio == ratio,
                        onClick = { onChangeRatio(ratio) },
                        label = { Text(ratio.label, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primaryGlow,
                            selectedLabelColor = palette.primary,
                            containerColor = palette.surfaceHigh,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }
        }

        if (clip.type == ClipType.VIDEO) {
            StudioSlider(
                label = "Trim In",
                value = clip.trimStartMs.toFloat(),
                valueRange = 0f..(clip.trimEndMs - 300L).coerceAtLeast(1L).toFloat(),
                valueLabel = MediaUtils.formatTimecode(clip.trimStartMs),
                onValueChange = { onUpdateClip { c -> c.copy(trimStartMs = it.toLong()) } }
            )
            StudioSlider(
                label = "Trim Out",
                value = clip.trimEndMs.toFloat(),
                valueRange = (clip.trimStartMs + 300L).toFloat()..clip.sourceDurationMs.coerceAtLeast(500L).toFloat(),
                valueLabel = MediaUtils.formatTimecode(clip.trimEndMs),
                onValueChange = { onUpdateClip { c -> c.copy(trimEndMs = it.toLong()) } }
            )
            StudioSlider(
                label = "Speed (Slow / Fast Motion)",
                value = clip.speed,
                valueRange = 0.25f..4.0f,
                valueLabel = "%.2fx".format(clip.speed),
                accentColor = palette.secondary,
                onValueChange = { onUpdateClip { c -> c.copy(speed = it) } }
            )
        } else {
            StudioSlider(
                label = "Photo Duration",
                value = clip.trimEndMs.toFloat(),
                valueRange = 1000f..15000f,
                valueLabel = MediaUtils.formatShortDuration(clip.trimEndMs),
                onValueChange = { onUpdateClip { c -> c.copy(trimStartMs = 0L, trimEndMs = it.toLong(), sourceDurationMs = 15000L) } }
            )
        }

        StudioSlider(
            label = "Zoom / Resize",
            value = clip.scale,
            valueRange = 0.5f..2.5f,
            valueLabel = "${(clip.scale * 100).toInt()}%",
            onValueChange = { onUpdateClip { c -> c.copy(scale = it) } }
        )
        StudioSlider(
            label = "Crop Frame",
            value = clip.cropFactor,
            valueRange = 0f..0.35f,
            onValueChange = { onUpdateClip { c -> c.copy(cropFactor = it) } }
        )
        Spacer(Modifier.height(6.dp))
    }
}
