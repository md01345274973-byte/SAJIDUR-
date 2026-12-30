package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ui.screens.EditorWorkspaceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SajidurProTheme
import com.example.ui.theme.StudioTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.EditorViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: EditorViewModel = viewModel()
            val prefs by vm.preferences.collectAsStateWithLifecycle()
            SajidurProTheme(darkTheme = prefs.darkModeEnabled) {
                SajidurProApp(vm)
            }
        }
    }
}

@Composable
private fun BrandLaunchSplash(onFinished: () -> Unit) {
    val palette = StudioTheme.palette
    val scale = remember { Animatable(0.78f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing)) }
        alpha.animateTo(1f, animationSpec = tween(420))
        delay(680L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                .alpha(alpha.value)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = if (palette.isDark) 0.dp else 12.dp,
                color = Color.White,
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(BrandBlue.copy(alpha = 0.4f), BrandAmber.copy(alpha = 0.4f)))
                ),
                modifier = Modifier.size(116.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_sajidur_logo_new,
                    contentDescription = "Sajidur Pro Launch Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SAJIDUR",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    letterSpacing = 1.6.sp,
                    color = palette.textPrimary
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(BrandBlue, BrandCyan, BrandAmber)))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "PRO",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "VIDEO EDITOR STUDIO",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                letterSpacing = 3.2.sp,
                color = palette.primary
            )
        }
    }
}

@Composable
private fun SajidurProApp(vm: EditorViewModel) {
    val palette = StudioTheme.palette
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        BrandLaunchSplash(onFinished = { showSplash = false })
        return
    }

    val destination by vm.destination.collectAsStateWithLifecycle()
    val homeTab by vm.homeTab.collectAsStateWithLifecycle()
    val recentProjects by vm.recentProjects.collectAsStateWithLifecycle()
    val preferences by vm.preferences.collectAsStateWithLifecycle()
    val project by vm.project.collectAsStateWithLifecycle()
    val selectedTool by vm.selectedTool.collectAsStateWithLifecycle()
    val selectedClipId by vm.selectedClipId.collectAsStateWithLifecycle()
    val selectedAudioId by vm.selectedAudioId.collectAsStateWithLifecycle()
    val selectedTextId by vm.selectedTextId.collectAsStateWithLifecycle()
    val playheadMs by vm.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by vm.isPlaying.collectAsStateWithLifecycle()
    val canUndo by vm.canUndo.collectAsStateWithLifecycle()
    val canRedo by vm.canRedo.collectAsStateWithLifecycle()
    val compareBeforeAfter by vm.compareBeforeAfter.collectAsStateWithLifecycle()
    val isImporting by vm.isImporting.collectAsStateWithLifecycle()
    val clipThumbnails by vm.clipThumbnails.collectAsStateWithLifecycle()
    val audioWaveforms by vm.audioWaveforms.collectAsStateWithLifecycle()
    val aiPreviewBitmap by vm.aiPreviewBitmap.collectAsStateWithLifecycle()
    val isProcessingAi by vm.isProcessingAi.collectAsStateWithLifecycle()
    val aiStatusNote by vm.aiStatusNote.collectAsStateWithLifecycle()
    val previewingSfxId by vm.previewingSfxId.collectAsStateWithLifecycle()
    val isRecordingVoiceover by vm.isRecordingVoiceover.collectAsStateWithLifecycle()
    val recordingDurationMs by vm.recordingDurationMs.collectAsStateWithLifecycle()
    val exportSettings by vm.exportSettings.collectAsStateWithLifecycle()
    val exportState by vm.exportState.collectAsStateWithLifecycle()
    val showExportSheet by vm.showExportSheet.collectAsStateWithLifecycle()
    val cacheSizeMb by vm.cacheSizeMb.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    Scaffold(
        containerColor = palette.canvas,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = palette.textPrimary,
                    contentColor = palette.surface,
                    actionColor = palette.primary
                )
            }
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = destination,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "app_route"
            ) { route ->
                when (route) {
                    AppDestination.HOME -> HomeScreen(
                        activeTab = homeTab,
                        recentProjects = recentProjects,
                        preferences = preferences,
                        capabilities = vm.deviceCapabilities,
                        cacheSizeMb = cacheSizeMb,
                        isImporting = isImporting,
                        previewingSfxId = previewingSfxId,
                        onSelectTab = vm::selectHomeTab,
                        onCreateNewProject = { vm.createNewProject() },
                        onImportVideos = { uris -> vm.importMediaUris(uris, isVideo = true, openEditorImmediately = true) },
                        onImportPhotos = { uris -> vm.importMediaUris(uris, isVideo = false, openEditorImmediately = true) },
                        onOpenProject = vm::openProject,
                        onDuplicateProject = vm::duplicateProject,
                        onDeleteProject = vm::deleteProject,
                        onApplyTemplate = vm::createProjectFromTemplate,
                        onLaunchVfx = vm::launchWithVfx,
                        onLaunchColorPreset = vm::launchWithColorPreset,
                        onPreviewSfx = { sfx -> vm.previewAndAddSfx(sfx, addToTimeline = false) },
                        onStopSfxPreview = vm::stopSfxPreview,
                        onUseSfxInEditor = vm::launchEditorAndAddSfx,
                        onUpdateDefaultRes = { r -> coroutineScope.launch { vm.settingsStore.updateDefaultResolution(r) } },
                        onUpdateDefaultFps = { f -> coroutineScope.launch { vm.settingsStore.updateDefaultFps(f) } },
                        onUpdateDefaultBitrate = { b -> coroutineScope.launch { vm.settingsStore.updateDefaultBitrate(b) } },
                        onToggleAutoSave = { e -> coroutineScope.launch { vm.settingsStore.setAutoSave(e) } },
                        onToggleProxyPreview = { e -> coroutineScope.launch { vm.settingsStore.setProxyPreview(e) } },
                        onToggleSkinToneGuard = { e -> coroutineScope.launch { vm.settingsStore.setSkinToneGuard(e) } },
                        onToggleDarkMode = vm::setDarkMode,
                        onClearCache = vm::clearExportCache
                    )

                    AppDestination.EDITOR -> EditorWorkspaceScreen(
                        project = project,
                        selectedTool = selectedTool,
                        selectedClipId = selectedClipId,
                        selectedAudioId = selectedAudioId,
                        selectedTextId = selectedTextId,
                        playheadMs = playheadMs,
                        isPlaying = isPlaying,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        compareBeforeAfter = compareBeforeAfter,
                        clipThumbnails = clipThumbnails,
                        audioWaveforms = audioWaveforms,
                        aiPreviewBitmap = aiPreviewBitmap,
                        isProcessingAi = isProcessingAi,
                        aiStatusNote = aiStatusNote,
                        previewingSfxId = previewingSfxId,
                        isRecordingVoiceover = isRecordingVoiceover,
                        recordingDurationMs = recordingDurationMs,
                        exportSettings = exportSettings,
                        exportState = exportState,
                        showExportSheet = showExportSheet,
                        capabilities = vm.deviceCapabilities,
                        onBackHome = vm::navigateHome,
                        onRenameProject = vm::renameCurrentProject,
                        onUndo = vm::undo,
                        onRedo = vm::redo,
                        onSelectTool = vm::selectTool,
                        onSelectClip = vm::selectClip,
                        onSelectAudio = vm::selectAudio,
                        onMoveAudioClip = vm::moveAudioClip,
                        onSelectText = vm::selectText,
                        onTogglePlayPause = vm::togglePlayPause,
                        onSeek = vm::seekTo,
                        onStepFrame = vm::stepFrame,
                        onImportMedia = { uris, isVideo -> vm.importMediaUris(uris, isVideo = isVideo, openEditorImmediately = false) },
                        onImportAudio = vm::importAudioUri,
                        onImportCustomBg = vm::importCustomBackgroundUri,
                        onImportWatermark = vm::importWatermarkLogoUri,
                        onSplit = vm::splitClipAtPlayhead,
                        onDuplicate = vm::duplicateSelectedClip,
                        onMergeNext = vm::mergeSelectedWithNext,
                        onMoveClip = vm::moveSelectedClip,
                        onDeleteClip = vm::deleteSelectedClip,
                        onUpdateClip = { fn -> vm.updateSelectedClip(recordUndo = true, transform = fn) },
                        onChangeRatio = vm::setAspectRatio,
                        onToggleCompare = vm::toggleBeforeAfter,
                        onAutoNaturalColor = vm::applyAutoNaturalColor,
                        onResetColor = vm::resetColorGrade,
                        onUpdateColorGrade = { fn -> vm.updateSelectedClip { it.copy(colorGrade = fn(it.colorGrade)) } },
                        onUpdateEffect = { fn -> vm.updateSelectedClip { it.copy(effect = fn(it.effect)) } },
                        onUpdateBackground = { fn -> vm.updateSelectedClip { it.copy(background = fn(it.background)) } },
                        onRunAiSegmentation = vm::runAiBackgroundPreview,
                        onClearAi = vm::clearAiPreview,
                        onAddText = { isSub -> vm.addTextOverlay(if (isSub) "Your caption here" else "SAJIDUR PRO", isSubtitle = isSub) },
                        onUpdateText = vm::updateSelectedText,
                        onDeleteText = vm::deleteSelectedText,
                        onMoveText = { id, x, y ->
                            vm.selectText(id)
                            vm.updateSelectedText { it.copy(posX = x, posY = y) }
                        },
                        onAddEmoji = vm::addEmojiSticker,
                        onRemoveLastSticker = vm::removeLastSticker,
                        onStartVoiceover = vm::startVoiceoverRecording,
                        onStopVoiceover = vm::stopVoiceoverRecording,
                        onExtractAudio = vm::extractAudioFromSelectedVideo,
                        onToggleBeatMarker = vm::toggleBeatMarkerAtPlayhead,
                        onSplitAudio = vm::splitAudioAtPlayhead,
                        onPreviewOrAddSfx = vm::previewAndAddSfx,
                        onStopSfxPreview = vm::stopSfxPreview,
                        onReplaceAudioWithSfx = vm::replaceSelectedAudioWithSfx,
                        onUpdateAudio = vm::updateSelectedAudio,
                        onDeleteAudio = vm::deleteSelectedAudio,
                        onUpdateEnhance = vm::updateEnhance,
                        onOpenExport = vm::openExportSheet,
                        onCloseExport = vm::closeExportSheet,
                        onUpdateExportSettings = vm::updateExportSettings,
                        onStartExport = vm::startExport,
                        onCancelExport = vm::cancelExport,
                        onShareExport = vm::shareExport
                    )
                }
            }
        }
    }
}
