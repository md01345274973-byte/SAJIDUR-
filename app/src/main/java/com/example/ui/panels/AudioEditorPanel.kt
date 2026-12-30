package com.example.ui.panels

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AudioClip
import com.example.data.model.BUILTIN_SFX
import com.example.data.model.SoundEffectItem
import com.example.engine.MediaUtils
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioSlider
import com.example.ui.components.ToolActionChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioTheme

@Composable
fun AudioEditorPanel(
    selectedAudio: AudioClip?,
    totalTimelineMs: Long,
    previewingSfxId: String?,
    isRecordingVoiceover: Boolean,
    recordingDurationMs: Long,
    onImportMusic: () -> Unit,
    onStartVoiceover: () -> Unit,
    onStopVoiceover: () -> Unit,
    onExtractAudioFromVideo: () -> Unit,
    onToggleBeatMarker: () -> Unit,
    onSplitAudio: () -> Unit,
    onPreviewOrAddSfx: (SoundEffectItem, Boolean) -> Unit,
    onStopPreview: () -> Unit,
    onReplaceAudioWithSfx: (SoundEffectItem) -> Unit,
    onUpdateAudio: ((AudioClip) -> AudioClip) -> Unit,
    onDeleteAudio: () -> Unit
) {
    val palette = StudioTheme.palette
    val context = LocalContext.current
    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceover()
    }

    val categories = remember { listOf("All", "Funny Comedy", "Reactions", "Meme", "Transitions") }
    var selectedCategory by remember { mutableStateOf("Funny Comedy") }
    var query by remember { mutableStateOf("") }

    val filteredSfx = remember(selectedCategory, query) {
        BUILTIN_SFX.filter { sfx ->
            val catOk = selectedCategory == "All" || sfx.category == selectedCategory
            val qOk = query.isBlank() || sfx.name.contains(query, ignoreCase = true) || sfx.category.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Primary Audio Actions
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToolActionChip(
                    icon = Icons.Rounded.LibraryMusic,
                    label = "Import Music",
                    accent = palette.emerald,
                    onClick = onImportMusic
                )
            }
            item {
                ToolActionChip(
                    icon = if (isRecordingVoiceover) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    label = if (isRecordingVoiceover) "Stop ${MediaUtils.formatShortDuration(recordingDurationMs)}" else "Voiceover",
                    selected = isRecordingVoiceover,
                    accent = if (isRecordingVoiceover) palette.rose else palette.secondary,
                    onClick = {
                        if (isRecordingVoiceover) onStopVoiceover()
                        else {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) onStartVoiceover()
                            else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )
            }
            item {
                ToolActionChip(
                    icon = Icons.Rounded.AudioFile,
                    label = "Extract",
                    accent = palette.primary,
                    onClick = onExtractAudioFromVideo
                )
            }
            if (selectedAudio != null) {
                item {
                    ToolActionChip(
                        icon = Icons.Rounded.ContentCut,
                        label = "Cut Audio",
                        accent = palette.violet,
                        onClick = onSplitAudio
                    )
                }
            }
            item {
                ToolActionChip(
                    icon = Icons.Rounded.GraphicEq,
                    label = "Beat Mark",
                    accent = palette.secondary,
                    onClick = onToggleBeatMarker
                )
            }
            if (selectedAudio != null) {
                item {
                    ToolActionChip(
                        icon = Icons.Rounded.DeleteOutline,
                        label = "Remove",
                        accent = palette.rose,
                        onClick = onDeleteAudio
                    )
                }
            }
        }

        // Selected Audio Mixer Card
        if (selectedAudio != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.emerald.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedAudio.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.emerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        StudioBadge("TIMELINE SYNC", palette.emerald)
                    }
                    StudioSlider(
                        label = "Start Position on Video",
                        value = selectedAudio.startOnTimelineMs.toFloat(),
                        valueRange = 0f..totalTimelineMs.coerceAtLeast(3000L).toFloat(),
                        valueLabel = MediaUtils.formatTimecode(selectedAudio.startOnTimelineMs),
                        accentColor = palette.primary,
                        onValueChange = { v -> onUpdateAudio { it.copy(startOnTimelineMs = v.toLong()) } }
                    )
                    StudioSlider(
                        label = "Volume",
                        value = selectedAudio.volume,
                        valueRange = 0f..2f,
                        valueLabel = "${(selectedAudio.volume * 100).toInt()}%",
                        accentColor = palette.emerald,
                        onValueChange = { v -> onUpdateAudio { it.copy(volume = v) } }
                    )
                    StudioSlider(
                        label = "Fade In",
                        value = selectedAudio.fadeInMs.toFloat(),
                        valueRange = 0f..2500f,
                        valueLabel = "${selectedAudio.fadeInMs} ms",
                        onValueChange = { v -> onUpdateAudio { it.copy(fadeInMs = v.toLong()) } }
                    )
                    StudioSlider(
                        label = "Fade Out",
                        value = selectedAudio.fadeOutMs.toFloat(),
                        valueRange = 0f..2500f,
                        valueLabel = "${selectedAudio.fadeOutMs} ms",
                        onValueChange = { v -> onUpdateAudio { it.copy(fadeOutMs = v.toLong()) } }
                    )
                    StudioSlider(
                        label = "Trim End",
                        value = selectedAudio.trimEndMs.toFloat(),
                        valueRange = (selectedAudio.trimStartMs + 250L).toFloat()..selectedAudio.sourceDurationMs.coerceAtLeast(500L).toFloat(),
                        valueLabel = MediaUtils.formatShortDuration(selectedAudio.trimEndMs),
                        accentColor = palette.secondary,
                        onValueChange = { v -> onUpdateAudio { it.copy(trimEndMs = v.toLong()) } }
                    )
                }
            }
        }

        // Funny Sounds Header Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Funny Sound Effects", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                StudioBadge("${BUILTIN_SFX.size} FREE WAV", palette.pink)
            }
        }

        // Search box
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search boing, laugh, wow, meme…", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.pink,
                unfocusedBorderColor = palette.outline,
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = cat == selectedCategory,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.pink.copy(alpha = 0.16f),
                        selectedLabelColor = palette.pink,
                        containerColor = palette.surfaceHigh,
                        labelColor = palette.textSecondary
                    )
                )
            }
        }

        // Horizontal SFX Cards with Play/Stop, Add, and Replace
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filteredSfx, key = { it.id }) { sfx ->
                val isPlaying = previewingSfxId == sfx.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, if (isPlaying) palette.pink else palette.outline),
                    modifier = Modifier.width(178.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(palette.funnyGradient).let {
                                        if (isPlaying) it else Brush.linearGradient(listOf(palette.surfaceHigh, palette.surfaceHigh))
                                    }),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(sfx.emoji, fontSize = 17.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sfx.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${sfx.durationMs}ms",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 9.sp,
                                    color = palette.textTertiary
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Surface(
                                onClick = {
                                    if (isPlaying) onStopPreview() else onPreviewOrAddSfx(sfx, false)
                                },
                                shape = RoundedCornerShape(9.dp),
                                color = if (isPlaying) palette.pink.copy(alpha = 0.2f) else palette.primaryGlow,
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(
                                        if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        "Preview ${sfx.name}",
                                        tint = if (isPlaying) palette.pink else palette.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        if (isPlaying) "Stop" else "Play",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPlaying) palette.pink else palette.primary
                                    )
                                }
                            }
                            Surface(
                                onClick = { onPreviewOrAddSfx(sfx, true) },
                                shape = RoundedCornerShape(9.dp),
                                color = palette.emerald.copy(alpha = 0.16f),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(Icons.Rounded.Add, "Add ${sfx.name}", tint = palette.emerald, modifier = Modifier.size(16.dp))
                                    Text("Add", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.emerald)
                                }
                            }
                            if (selectedAudio != null) {
                                Surface(
                                    onClick = { onReplaceAudioWithSfx(sfx) },
                                    shape = RoundedCornerShape(9.dp),
                                    color = palette.secondaryGlow,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.SwapHoriz, "Replace selected sound", tint = palette.secondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
