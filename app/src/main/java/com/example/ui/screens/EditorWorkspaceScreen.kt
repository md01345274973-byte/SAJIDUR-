package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AspectRatioOption
import com.example.data.model.AudioClip
import com.example.data.model.BackgroundConfig
import com.example.data.model.ColorGrade
import com.example.data.model.EditorToolTab
import com.example.data.model.EffectConfig
import com.example.data.model.EnhanceConfig
import com.example.data.model.ExportSettings
import com.example.data.model.MediaClip
import com.example.data.model.SoundEffectItem
import com.example.data.model.TextOverlay
import com.example.data.model.VideoProject
import com.example.engine.DeviceCapabilities
import com.example.engine.ExportState
import com.example.engine.MediaUtils
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.VideoPreviewStage
import com.example.ui.panels.AiBackgroundPanel
import com.example.ui.panels.AiEnhancePanel
import com.example.ui.panels.AudioEditorPanel
import com.example.ui.panels.ColorGradingPanel
import com.example.ui.panels.EditToolPanel
import com.example.ui.panels.EffectsPanel
import com.example.ui.panels.ExportSheet
import com.example.ui.panels.TextGraphicsPanel
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StudioTheme
import java.io.File

@Composable
fun EditorWorkspaceScreen(
    project: VideoProject,
    selectedTool: EditorToolTab,
    selectedClipId: String?,
    selectedAudioId: String?,
    selectedTextId: String?,
    playheadMs: Long,
    isPlaying: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    compareBeforeAfter: Boolean,
    clipThumbnails: Map<String, List<Bitmap>>,
    audioWaveforms: Map<String, List<Float>>,
    aiPreviewBitmap: Bitmap?,
    isProcessingAi: Boolean,
    aiStatusNote: String?,
    previewingSfxId: String?,
    isRecordingVoiceover: Boolean,
    recordingDurationMs: Long,
    exportSettings: ExportSettings,
    exportState: ExportState,
    showExportSheet: Boolean,
    capabilities: DeviceCapabilities,
    onBackHome: () -> Unit,
    onRenameProject: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSelectTool: (EditorToolTab) -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectAudio: (String) -> Unit,
    onMoveAudioClip: (String, Long) -> Unit,
    onSelectText: (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onStepFrame: (Boolean) -> Unit,
    onImportMedia: (List<Uri>, Boolean) -> Unit,
    onImportAudio: (Uri) -> Unit,
    onImportCustomBg: (Uri) -> Unit,
    onImportWatermark: (Uri) -> Unit,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onMergeNext: () -> Unit,
    onMoveClip: (Int) -> Unit,
    onDeleteClip: () -> Unit,
    onUpdateClip: ((MediaClip) -> MediaClip) -> Unit,
    onChangeRatio: (AspectRatioOption) -> Unit,
    onToggleCompare: () -> Unit,
    onAutoNaturalColor: () -> Unit,
    onResetColor: () -> Unit,
    onUpdateColorGrade: ((ColorGrade) -> ColorGrade) -> Unit,
    onUpdateEffect: ((EffectConfig) -> EffectConfig) -> Unit,
    onUpdateBackground: ((BackgroundConfig) -> BackgroundConfig) -> Unit,
    onRunAiSegmentation: () -> Unit,
    onClearAi: () -> Unit,
    onAddText: (Boolean) -> Unit,
    onUpdateText: ((TextOverlay) -> TextOverlay) -> Unit,
    onDeleteText: () -> Unit,
    onMoveText: (String, Float, Float) -> Unit,
    onAddEmoji: (String) -> Unit,
    onRemoveLastSticker: () -> Unit,
    onStartVoiceover: () -> Unit,
    onStopVoiceover: () -> Unit,
    onExtractAudio: () -> Unit,
    onToggleBeatMarker: () -> Unit,
    onSplitAudio: () -> Unit,
    onPreviewOrAddSfx: (SoundEffectItem, Boolean) -> Unit,
    onStopSfxPreview: () -> Unit,
    onReplaceAudioWithSfx: (SoundEffectItem) -> Unit,
    onUpdateAudio: ((AudioClip) -> AudioClip) -> Unit,
    onDeleteAudio: () -> Unit,
    onUpdateEnhance: ((EnhanceConfig) -> EnhanceConfig) -> Unit,
    onOpenExport: () -> Unit,
    onCloseExport: () -> Unit,
    onUpdateExportSettings: ((ExportSettings) -> ExportSettings) -> Unit,
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onShareExport: (File) -> Unit
) {
    BackHandler { onBackHome() }
    val palette = StudioTheme.palette

    val selectedClip = project.clips.firstOrNull { it.id == selectedClipId } ?: project.clips.firstOrNull()
    val selectedAudio = project.audioClips.firstOrNull { it.id == selectedAudioId } ?: project.audioClips.firstOrNull()
    val selectedText = project.textOverlays.firstOrNull { it.id == selectedTextId } ?: project.textOverlays.firstOrNull()

    var showRenameDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val videos = uris.filter { context.contentResolver.getType(it)?.startsWith("video/") == true }
            val photos = uris.filterNot { context.contentResolver.getType(it)?.startsWith("video/") == true }
            if (videos.isNotEmpty()) onImportMedia(videos, true)
            if (photos.isNotEmpty()) onImportMedia(photos, false)
        }
    }

    val mixedMediaPicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportCustomBg(uri)
    }

    val logoPicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportWatermark(uri)
    }

    val audioPicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onImportAudio(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
    ) {
        // 1. Navigation Header featuring the New SAJIDUR PRO Logo
        Surface(color = palette.surface, shadowElevation = if (palette.isDark) 0.dp else 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackHome, modifier = Modifier.testTag("editor_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back to Home", tint = palette.textPrimary)
                }
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    border = BorderStroke(0.5.dp, palette.outline),
                    color = Color.White,
                    modifier = Modifier.size(26.dp)
                ) {
                    AsyncImage(model = R.drawable.img_sajidur_logo_new, contentDescription = "Sajidur Pro")
                }
                Spacer(Modifier.width(6.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showRenameDialog = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.Edit, "Rename project", tint = palette.textTertiary, modifier = Modifier.size(12.dp))
                    }
                    Text(
                        text = "${project.aspectRatio.label} • ${MediaUtils.formatShortDuration(project.totalDurationMs)}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.sp,
                        color = palette.primary
                    )
                }
                IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.testTag("undo_button")) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, "Undo", tint = if (canUndo) palette.textPrimary else palette.textTertiary.copy(alpha = 0.35f))
                }
                IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.testTag("redo_button")) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, "Redo", tint = if (canRedo) palette.textPrimary else palette.textTertiary.copy(alpha = 0.35f))
                }
                Button(
                    onClick = onOpenExport,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .padding(end = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(BrandBlue, BrandCyan, BrandAmber)))
                        .testTag("editor_export_button")
                ) {
                    Text("Export", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color.White)
                }
            }
        }

        // 2. Live Preview Stage
        VideoPreviewStage(
            project = project,
            playheadMs = playheadMs,
            isPlaying = isPlaying,
            aiPreviewBitmap = aiPreviewBitmap,
            isProcessingAi = isProcessingAi,
            compareBeforeAfter = compareBeforeAfter,
            selectedTextId = selectedTextId,
            onSelectText = onSelectText,
            onMoveText = onMoveText,
            onImportPrompt = {
                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            },
            modifier = Modifier.fillMaxWidth().weight(0.41f)
        )

        // 3. Transport Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(palette.surface)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${MediaUtils.formatTimecode(playheadMs)} / ${MediaUtils.formatTimecode(project.totalDurationMs)}",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = palette.textSecondary
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { onStepFrame(false) }) {
                    Icon(Icons.Rounded.SkipPrevious, "Previous frame", tint = palette.textPrimary)
                }
                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = palette.primary,
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(40.dp).testTag("play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            if (isPlaying) "Pause" else "Play",
                            tint = palette.onPrimaryAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                IconButton(onClick = { onStepFrame(true) }) {
                    Icon(Icons.Rounded.SkipNext, "Next frame", tint = palette.textPrimary)
                }
            }

            Text(
                text = if (selectedClip?.reversed == true) "REV" else "${"%.1f".format(selectedClip?.speed ?: 1f)}x",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (selectedClip?.reversed == true) palette.secondary else palette.primary
            )
        }

        // 4. Multi-Track Timeline with Drag-to-Sync Audio
        MultiTrackTimeline(
            project = project,
            playheadMs = playheadMs,
            isPlaying = isPlaying,
            selectedClipId = selectedClip?.id,
            selectedAudioId = selectedAudio?.id,
            selectedTextId = selectedText?.id,
            clipThumbnails = clipThumbnails,
            audioWaveforms = audioWaveforms,
            onSeek = onSeek,
            onSelectClip = onSelectClip,
            onSelectAudio = onSelectAudio,
            onMoveAudioClip = onMoveAudioClip,
            onSelectText = onSelectText,
            onAddClipClick = {
                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            }
        )

        // 5. Contextual Pro Inspector Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.33f)
                .background(palette.canvas)
        ) {
            when (selectedTool) {
                EditorToolTab.EDIT -> EditToolPanel(
                    clip = selectedClip,
                    aspectRatio = project.aspectRatio,
                    onSplit = onSplit,
                    onDuplicate = onDuplicate,
                    onMergeNext = onMergeNext,
                    onMoveLeft = { onMoveClip(-1) },
                    onMoveRight = { onMoveClip(1) },
                    onDelete = onDeleteClip,
                    onUpdateClip = onUpdateClip,
                    onChangeRatio = onChangeRatio
                )
                EditorToolTab.COLOR -> ColorGradingPanel(
                    clip = selectedClip,
                    compareBeforeAfter = compareBeforeAfter,
                    onToggleCompare = onToggleCompare,
                    onAutoNatural = onAutoNaturalColor,
                    onReset = onResetColor,
                    onUpdateGrade = onUpdateColorGrade
                )
                EditorToolTab.EFFECTS -> EffectsPanel(
                    clip = selectedClip,
                    onUpdateEffect = onUpdateEffect
                )
                EditorToolTab.AI_BG -> AiBackgroundPanel(
                    clip = selectedClip,
                    isProcessing = isProcessingAi,
                    statusNote = aiStatusNote,
                    onUpdateBackground = onUpdateBackground,
                    onRunSegmentation = onRunAiSegmentation,
                    onClearAi = onClearAi,
                    onImportCustomBackground = {
                        mixedMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                EditorToolTab.TEXT -> TextGraphicsPanel(
                    selectedText = selectedText,
                    onAddText = { onAddText(false) },
                    onAddSubtitle = { onAddText(true) },
                    onImportWatermark = {
                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onAddEmoji = onAddEmoji,
                    onRemoveLastSticker = onRemoveLastSticker,
                    onUpdateText = onUpdateText,
                    onDeleteText = onDeleteText
                )
                EditorToolTab.AUDIO -> AudioEditorPanel(
                    selectedAudio = selectedAudio,
                    totalTimelineMs = project.totalDurationMs,
                    previewingSfxId = previewingSfxId,
                    isRecordingVoiceover = isRecordingVoiceover,
                    recordingDurationMs = recordingDurationMs,
                    onImportMusic = { audioPicker.launch("audio/*") },
                    onStartVoiceover = onStartVoiceover,
                    onStopVoiceover = onStopVoiceover,
                    onExtractAudioFromVideo = onExtractAudio,
                    onToggleBeatMarker = onToggleBeatMarker,
                    onSplitAudio = onSplitAudio,
                    onPreviewOrAddSfx = onPreviewOrAddSfx,
                    onStopPreview = onStopSfxPreview,
                    onReplaceAudioWithSfx = onReplaceAudioWithSfx,
                    onUpdateAudio = onUpdateAudio,
                    onDeleteAudio = onDeleteAudio
                )
                EditorToolTab.ENHANCE -> AiEnhancePanel(
                    clip = selectedClip,
                    compareBeforeAfter = compareBeforeAfter,
                    onToggleCompare = onToggleCompare,
                    onUpdateEnhance = onUpdateEnhance
                )
            }
        }

        // 6. Bottom Pro Editing Toolbar
        Surface(
            color = palette.surface,
            border = BorderStroke(0.5.dp, palette.outline),
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(EditorToolTab.entries) { tab ->
                    val selected = selectedTool == tab
                    val (icon, accent) = when (tab) {
                        EditorToolTab.EDIT -> Icons.Rounded.ContentCut to palette.primary
                        EditorToolTab.COLOR -> Icons.Rounded.ColorLens to palette.secondary
                        EditorToolTab.EFFECTS -> Icons.Rounded.AutoAwesome to palette.primary
                        EditorToolTab.AI_BG -> Icons.Rounded.LayersClear to palette.emerald
                        EditorToolTab.TEXT -> Icons.Rounded.TextFields to palette.violet
                        EditorToolTab.AUDIO -> Icons.Rounded.MusicNote to palette.pink
                        EditorToolTab.ENHANCE -> Icons.Rounded.AutoFixHigh to palette.secondary
                    }
                    Surface(
                        onClick = { onSelectTool(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
                        modifier = Modifier.height(50.dp).width(64.dp).testTag("tool_tab_${tab.name.lowercase()}")
                    ) {
                        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, tab.label, tint = if (selected) accent else palette.textSecondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(tab.label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) accent else palette.textSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        var tempTitle by remember { mutableStateOf(project.title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = palette.surface,
            title = { Text("Rename Project", color = palette.textPrimary) },
            text = {
                OutlinedTextField(value = tempTitle, onValueChange = { tempTitle = it }, singleLine = true, label = { Text("Project Title") })
            },
            confirmButton = {
                TextButton(onClick = { onRenameProject(tempTitle); showRenameDialog = false }) { Text("Save", color = palette.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel", color = palette.textSecondary) }
            }
        )
    }

    if (showExportSheet) {
        ExportSheet(
            settings = exportSettings,
            capabilities = capabilities,
            totalDurationMs = project.totalDurationMs,
            exportState = exportState,
            onUpdateSettings = onUpdateExportSettings,
            onStartExport = onStartExport,
            onCancelExport = onCancelExport,
            onShareFile = onShareExport,
            onDismiss = onCloseExport
        )
    }
}
