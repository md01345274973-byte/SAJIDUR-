package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.OptIn
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.example.R
import com.example.data.local.EditorDatabase
import com.example.data.local.ProjectRepository
import com.example.data.local.SettingsStore
import com.example.data.local.StudioPreferences
import com.example.data.model.AspectRatioOption
import com.example.data.model.AudioClip
import com.example.data.model.BUILTIN_SFX
import com.example.data.model.BackgroundConfig
import com.example.data.model.BackgroundMode
import com.example.data.model.ClipType
import com.example.data.model.ColorGrade
import com.example.data.model.ColorPreset
import com.example.data.model.EditorToolTab
import com.example.data.model.EffectConfig
import com.example.data.model.EnhanceConfig
import com.example.data.model.ExportResolution
import com.example.data.model.ExportSettings
import com.example.data.model.MediaClip
import com.example.data.model.SoundEffectItem
import com.example.data.model.StickerOverlay
import com.example.data.model.StudioTemplate
import com.example.data.model.TextAnimation
import com.example.data.model.TextFontStyle
import com.example.data.model.TextOverlay
import com.example.data.model.VfxType
import com.example.data.model.VideoProject
import com.example.engine.AiSegmentationEngine
import com.example.engine.AudioEngine
import com.example.engine.ColorGradeEngine
import com.example.engine.DeviceCapabilities
import com.example.engine.ExportEngine
import com.example.engine.ExportState
import com.example.engine.MediaUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class AppDestination { HOME, EDITOR }
enum class HomeTab(val label: String) {
    STUDIO("Studio"),
    SOUNDS("Sounds"),
    TEMPLATES("Templates"),
    EFFECTS("Effects"),
    SETTINGS("Settings")
}

@OptIn(UnstableApi::class)
class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val db = EditorDatabase.getInstance(appContext)
    private val repository = ProjectRepository(db.projectDao())
    val settingsStore = SettingsStore(appContext)
    private val audioEngine = AudioEngine(appContext)
    private val aiEngine = AiSegmentationEngine(appContext)
    private val exportEngine = ExportEngine(appContext)

    val deviceCapabilities: DeviceCapabilities = MediaUtils.detectDeviceCapabilities()

    val recentProjects: StateFlow<List<VideoProject>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<StudioPreferences> = settingsStore.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioPreferences())

    private val _destination = MutableStateFlow(AppDestination.HOME)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _homeTab = MutableStateFlow(HomeTab.STUDIO)
    val homeTab: StateFlow<HomeTab> = _homeTab.asStateFlow()

    private val _project = MutableStateFlow(VideoProject())
    val project: StateFlow<VideoProject> = _project.asStateFlow()

    private val _selectedTool = MutableStateFlow(EditorToolTab.EDIT)
    val selectedTool: StateFlow<EditorToolTab> = _selectedTool.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _selectedAudioId = MutableStateFlow<String?>(null)
    val selectedAudioId: StateFlow<String?> = _selectedAudioId.asStateFlow()

    private val _selectedTextId = MutableStateFlow<String?>(null)
    val selectedTextId: StateFlow<String?> = _selectedTextId.asStateFlow()

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _compareBeforeAfter = MutableStateFlow(false)
    val compareBeforeAfter: StateFlow<Boolean> = _compareBeforeAfter.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _clipThumbnails = MutableStateFlow<Map<String, List<Bitmap>>>(emptyMap())
    val clipThumbnails: StateFlow<Map<String, List<Bitmap>>> = _clipThumbnails.asStateFlow()

    private val _audioWaveforms = MutableStateFlow<Map<String, List<Float>>>(emptyMap())
    val audioWaveforms: StateFlow<Map<String, List<Float>>> = _audioWaveforms.asStateFlow()

    private val _aiPreviewBitmap = MutableStateFlow<Bitmap?>(null)
    val aiPreviewBitmap: StateFlow<Bitmap?> = _aiPreviewBitmap.asStateFlow()

    private val _isProcessingAi = MutableStateFlow(false)
    val isProcessingAi: StateFlow<Boolean> = _isProcessingAi.asStateFlow()

    private val _aiStatusNote = MutableStateFlow<String?>(null)
    val aiStatusNote: StateFlow<String?> = _aiStatusNote.asStateFlow()

    private val _isRecordingVoiceover = MutableStateFlow(false)
    val isRecordingVoiceover: StateFlow<Boolean> = _isRecordingVoiceover.asStateFlow()

    private val _recordingDurationMs = MutableStateFlow(0L)
    val recordingDurationMs: StateFlow<Long> = _recordingDurationMs.asStateFlow()

    private val _previewingSfxId = MutableStateFlow<String?>(null)
    val previewingSfxId: StateFlow<String?> = _previewingSfxId.asStateFlow()

    private val _exportSettings = MutableStateFlow(ExportSettings())
    val exportSettings: StateFlow<ExportSettings> = _exportSettings.asStateFlow()

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private val _showExportSheet = MutableStateFlow(false)
    val showExportSheet: StateFlow<Boolean> = _showExportSheet.asStateFlow()

    private val _cacheSizeMb = MutableStateFlow(0f)
    val cacheSizeMb: StateFlow<Float> = _cacheSizeMb.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var playbackJob: Job? = null
    private var recordingTimerJob: Job? = null
    private var aiJob: Job? = null

    init {
        refreshCacheSize()
        // Pre-apply user default export preferences when loaded
        viewModelScope.launch {
            preferences.collect { prefs ->
                val res = ExportResolution.entries.firstOrNull { it.label == prefs.defaultResolution }
                    ?: ExportResolution.FHD_1080
                _exportSettings.value = _exportSettings.value.copy(
                    resolution = res,
                    fps = if (prefs.defaultFps == 60 && !deviceCapabilities.supports60Fps) 30 else prefs.defaultFps,
                    bitrateMbps = prefs.defaultBitrateMbps
                )
            }
        }
    }

    fun selectHomeTab(tab: HomeTab) {
        _homeTab.value = tab
        if (tab == HomeTab.SETTINGS) refreshCacheSize()
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun navigateHome() {
        pause()
        saveCurrentProject()
        _destination.value = AppDestination.HOME
    }

    fun openProject(project: VideoProject) {
        pause()
        undoStack.clear()
        redoStack.clear()
        updateUndoRedoFlags()
        _project.value = project
        _selectedClipId.value = project.clips.firstOrNull()?.id
        _selectedAudioId.value = project.audioClips.firstOrNull()?.id
        _selectedTextId.value = project.textOverlays.firstOrNull()?.id
        _playheadMs.value = 0L
        _aiPreviewBitmap.value = null
        _compareBeforeAfter.value = false
        _selectedTool.value = EditorToolTab.EDIT
        _destination.value = AppDestination.EDITOR
        project.clips.forEach { loadThumbnailsForClip(it) }
        project.audioClips.forEach { loadWaveformForAudio(it) }
    }

    fun createNewProject(
        title: String = "Studio Edit ${(System.currentTimeMillis() % 900) + 100}",
        ratio: AspectRatioOption = AspectRatioOption.RATIO_9_16
    ) {
        val fresh = VideoProject(
            title = title,
            aspectRatio = ratio
        )
        openProject(fresh)
        saveCurrentProject()
    }

    fun createProjectFromTemplate(template: StudioTemplate) {
        val resId = when (template.backdropKey) {
            "neon" -> R.drawable.img_template_neon
            "golden" -> R.drawable.img_template_golden
            else -> R.drawable.img_template_cinematic
        }
        val starterClip = MediaClip(
            uri = "res://$resId",
            displayName = "${template.title} Scene 1",
            type = ClipType.IMAGE,
            sourceDurationMs = 5000L,
            trimStartMs = 0L,
            trimEndMs = 5000L,
            colorGrade = template.preset.grade,
            effect = EffectConfig(
                vfxType = template.vfx,
                intensity = 0.72f,
                transitionIn = template.transition
            )
        )
        val starterText = TextOverlay(
            text = template.sampleHeadline,
            fontStyle = template.sampleFont,
            fontSizeSp = 30f,
            posX = 0.5f,
            posY = 0.52f,
            startMs = 0L,
            endMs = 4500L,
            animation = TextAnimation.POP
        )
        val project = VideoProject(
            title = template.title,
            aspectRatio = template.ratio,
            clips = listOf(starterClip),
            textOverlays = listOf(starterText),
            templateTag = template.category
        )
        openProject(project)
        saveCurrentProject()
        showToast("Loaded template: ${template.title}. Import your clip anytime to replace!")
    }

    fun launchWithVfx(vfx: VfxType) {
        val current = _project.value
        if (current.clips.isEmpty()) {
            val starterClip = MediaClip(
                uri = "res://${R.drawable.img_template_cinematic}",
                displayName = "Demo Frame",
                type = ClipType.IMAGE,
                sourceDurationMs = 5000L,
                trimStartMs = 0L,
                trimEndMs = 5000L,
                effect = EffectConfig(vfxType = vfx, intensity = 0.75f)
            )
            openProject(VideoProject(title = "${vfx.label} Edit", clips = listOf(starterClip)))
        } else {
            val targetId = _selectedClipId.value ?: current.clips.first().id
            mutateProject { proj ->
                proj.copy(clips = proj.clips.map {
                    if (it.id == targetId) it.copy(effect = it.effect.copy(vfxType = vfx, intensity = 0.75f)) else it
                })
            }
            _destination.value = AppDestination.EDITOR
        }
        _selectedTool.value = EditorToolTab.EFFECTS
    }

    fun launchWithColorPreset(preset: ColorPreset) {
        val starterClip = MediaClip(
            uri = "res://${R.drawable.img_template_golden}",
            displayName = "${preset.label} Sample",
            type = ClipType.IMAGE,
            sourceDurationMs = 5000L,
            trimStartMs = 0L,
            trimEndMs = 5000L,
            colorGrade = preset.grade
        )
        openProject(VideoProject(title = "${preset.label} Grade", clips = listOf(starterClip)))
        _selectedTool.value = EditorToolTab.COLOR
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            repository.deleteProject(id)
            if (_project.value.id == id) {
                _project.value = VideoProject()
            }
            showToast("Project deleted")
        }
    }

    fun duplicateProject(source: VideoProject) {
        viewModelScope.launch {
            val copy = source.copy(
                id = UUID.randomUUID().toString(),
                title = "${source.title} Copy",
                updatedAt = System.currentTimeMillis()
            )
            repository.saveProject(copy)
            showToast("Duplicated \"${source.title}\"")
        }
    }

    fun renameCurrentProject(newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        mutateProject { it.copy(title = trimmed) }
    }

    fun setAspectRatio(ratio: AspectRatioOption) {
        mutateProject { it.copy(aspectRatio = ratio) }
    }

    fun selectTool(tool: EditorToolTab) {
        _selectedTool.value = tool
        if (tool != EditorToolTab.ENHANCE && tool != EditorToolTab.COLOR) {
            _compareBeforeAfter.value = false
        }
    }

    fun selectClip(id: String) {
        _selectedClipId.value = id
        _aiPreviewBitmap.value = null
        // Snap playhead to start of selected clip for instant editing context
        var cursor = 0L
        for (c in _project.value.clips) {
            if (c.id == id) {
                _playheadMs.value = cursor
                break
            }
            cursor += c.effectiveDurationMs
        }
    }

    fun selectAudio(id: String) {
        _selectedAudioId.value = id
    }

    fun selectText(id: String) {
        _selectedTextId.value = id
    }

    fun toggleBeforeAfter() {
        _compareBeforeAfter.value = !_compareBeforeAfter.value
    }

    fun selectedClip(): MediaClip? {
        val p = _project.value
        return p.clips.firstOrNull { it.id == _selectedClipId.value } ?: p.clips.firstOrNull()
    }

    // ---- Import Real Media ----

    fun importMediaUris(uris: List<Uri>, isVideo: Boolean, openEditorImmediately: Boolean = false) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isImporting.value = true
            val imported = mutableListOf<MediaClip>()
            try {
                for (uri in uris) {
                    val info = MediaUtils.inspectAndImportMedia(appContext, uri, isVideo)
                    imported.add(
                        MediaClip(
                            uri = info.uri,
                            displayName = info.displayName,
                            type = info.type,
                            sourceDurationMs = info.durationMs,
                            trimStartMs = 0L,
                            trimEndMs = info.durationMs,
                            width = info.width,
                            height = info.height,
                            colorGrade = ColorGrade(naturalSkinTone = preferences.value.skinToneGuardDefault)
                        )
                    )
                }
                if (openEditorImmediately && _destination.value == AppDestination.HOME) {
                    val first = imported.first()
                    val ratio = if (first.width > first.height) AspectRatioOption.RATIO_16_9 else AspectRatioOption.RATIO_9_16
                    openProject(
                        VideoProject(
                            title = first.displayName.substringBeforeLast(".").take(24).ifBlank { "New Edit" },
                            aspectRatio = ratio,
                            clips = imported
                        )
                    )
                } else {
                    mutateProject { proj ->
                        proj.copy(clips = proj.clips + imported)
                    }
                    _selectedClipId.value = imported.first().id
                    imported.forEach { loadThumbnailsForClip(it) }
                }
                saveCurrentProject()
                showToast("Imported ${imported.size} ${if (isVideo) "video" else "photo"} clip(s)")
            } catch (e: Exception) {
                showToast("Import error: ${e.localizedMessage ?: "Unsupported file"}")
            } finally {
                _isImporting.value = false
            }
        }
    }

    fun importAudioUri(uri: Uri) {
        viewModelScope.launch {
            _isImporting.value = true
            try {
                val (localUri, name, dur) = MediaUtils.inspectAndImportAudio(appContext, uri)
                val clip = AudioClip(
                    uri = localUri,
                    name = name,
                    sourceDurationMs = dur,
                    startOnTimelineMs = _playheadMs.value,
                    trimStartMs = 0L,
                    trimEndMs = dur
                )
                mutateProject { it.copy(audioClips = it.audioClips + clip) }
                _selectedAudioId.value = clip.id
                loadWaveformForAudio(clip)
                showToast("Added audio: $name")
            } catch (e: Exception) {
                showToast("Could not import audio: ${e.localizedMessage}")
            } finally {
                _isImporting.value = false
            }
        }
    }

    fun importCustomBackgroundUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val info = MediaUtils.inspectAndImportMedia(appContext, uri, isVideo = false)
                updateSelectedClip { clip ->
                    clip.copy(
                        background = clip.background.copy(
                            mode = BackgroundMode.CUSTOM_IMAGE,
                            customBgUri = info.uri
                        )
                    )
                }
                runAiBackgroundPreview()
                showToast("Custom background imported")
            } catch (e: Exception) {
                showToast("Background import failed: ${e.localizedMessage}")
            }
        }
    }

    fun importWatermarkLogoUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val info = MediaUtils.inspectAndImportMedia(appContext, uri, isVideo = false)
                val sticker = StickerOverlay(
                    content = info.uri,
                    isImageUri = true,
                    isWatermark = true,
                    sizeDp = 64f,
                    opacity = 0.85f,
                    posX = 0.84f,
                    posY = 0.14f,
                    startMs = 0L,
                    endMs = _project.value.totalDurationMs.coerceAtLeast(5000L)
                )
                mutateProject { it.copy(stickers = it.stickers + sticker) }
                showToast("Logo watermark added")
            } catch (e: Exception) {
                showToast("Logo import failed: ${e.localizedMessage}")
            }
        }
    }

    // ---- Playback & Frame Transport ----

    fun togglePlayPause() {
        if (_isPlaying.value) pause() else play()
    }

    fun play() {
        val total = _project.value.totalDurationMs
        if (total <= 0L) return
        if (_playheadMs.value >= total - 50L) _playheadMs.value = 0L
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive && _isPlaying.value) {
                delay(33L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceAtMost(100L)
                lastTick = now
                val currentClipPair = _project.value.clipAt(_playheadMs.value)
                val isReversed = currentClipPair?.first?.reversed == true
                val maxDur = _project.value.totalDurationMs.coerceAtLeast(250L)
                val next = if (isReversed) {
                    val v = _playheadMs.value - delta
                    if (v <= 0L) {
                        _isPlaying.value = false
                        0L
                    } else v
                } else {
                    val v = _playheadMs.value + delta
                    if (v >= maxDur) {
                        _isPlaying.value = false
                        maxDur
                    } else v
                }
                _playheadMs.value = next
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }

    fun seekTo(ms: Long) {
        val maxDur = _project.value.totalDurationMs.coerceAtLeast(0L)
        _playheadMs.value = ms.coerceIn(0L, maxDur)
    }

    fun stepFrame(forward: Boolean) {
        pause()
        val frameMs = 33L // ~30fps frame step
        seekTo(_playheadMs.value + if (forward) frameMs else -frameMs)
    }

    // ---- Timeline Clip Editing ----

    fun splitClipAtPlayhead() {
        val proj = _project.value
        val pair = proj.clipAt(_playheadMs.value) ?: return
        val (clip, localOffsetEffectiveMs) = pair
        if (clip.effectiveDurationMs < 600L) {
            showToast("Clip is too short to split")
            return
        }
        val sourceSplitOffset = (localOffsetEffectiveMs * clip.speed).toLong()
        val splitPoint = clip.trimStartMs + sourceSplitOffset
        if (splitPoint <= clip.trimStartMs + 250L || splitPoint >= clip.trimEndMs - 250L) {
            showToast("Move playhead inside the clip to split")
            return
        }
        val left = clip.copy(trimEndMs = splitPoint)
        val right = clip.copy(
            id = UUID.randomUUID().toString(),
            displayName = "${clip.displayName} (Pt 2)",
            trimStartMs = splitPoint
        )
        mutateProject { p ->
            val idx = p.clips.indexOfFirst { it.id == clip.id }
            if (idx < 0) p else {
                val updated = p.clips.toMutableList()
                updated.removeAt(idx)
                updated.add(idx, left)
                updated.add(idx + 1, right)
                p.copy(clips = updated)
            }
        }
        _selectedClipId.value = right.id
        loadThumbnailsForClip(left)
        loadThumbnailsForClip(right)
        showToast("Split clip at ${MediaUtils.formatTimecode(_playheadMs.value)}")
    }

    fun duplicateSelectedClip() {
        val clip = selectedClip() ?: return
        val copy = clip.copy(id = UUID.randomUUID().toString(), displayName = "${clip.displayName} Copy")
        mutateProject { p ->
            val idx = p.clips.indexOfFirst { it.id == clip.id }
            val list = p.clips.toMutableList()
            list.add((idx + 1).coerceAtMost(list.size), copy)
            p.copy(clips = list)
        }
        _selectedClipId.value = copy.id
        loadThumbnailsForClip(copy)
        showToast("Clip duplicated")
    }

    fun deleteSelectedClip() {
        val clip = selectedClip() ?: return
        mutateProject { p ->
            p.copy(clips = p.clips.filterNot { it.id == clip.id })
        }
        _selectedClipId.value = _project.value.clips.firstOrNull()?.id
        seekTo(_playheadMs.value.coerceAtMost(_project.value.totalDurationMs))
        showToast("Clip removed")
    }

    fun moveSelectedClip(direction: Int) {
        val clip = selectedClip() ?: return
        val clips = _project.value.clips.toMutableList()
        val idx = clips.indexOfFirst { it.id == clip.id }
        val target = idx + direction
        if (idx < 0 || target !in clips.indices) return
        val item = clips.removeAt(idx)
        clips.add(target, item)
        mutateProject { it.copy(clips = clips) }
    }

    fun mergeSelectedWithNext() {
        val clip = selectedClip() ?: return
        val clips = _project.value.clips
        val idx = clips.indexOfFirst { it.id == clip.id }
        if (idx < 0 || idx >= clips.lastIndex) {
            showToast("Select a clip with another clip after it to merge")
            return
        }
        val next = clips[idx + 1]
        if (clip.uri == next.uri) {
            val merged = clip.copy(
                trimStartMs = minOf(clip.trimStartMs, next.trimStartMs),
                trimEndMs = maxOf(clip.trimEndMs, next.trimEndMs)
            )
            mutateProject { p ->
                val list = p.clips.toMutableList()
                list[idx] = merged
                list.removeAt(idx + 1)
                p.copy(clips = list)
            }
            showToast("Merged adjacent segments into one clip")
        } else {
            showToast("Clips from different sources are seamlessly stitched on export")
        }
    }

    fun updateSelectedClip(recordUndo: Boolean = true, transform: (MediaClip) -> MediaClip) {
        val targetId = selectedClip()?.id ?: return
        mutateProject(recordUndo = recordUndo) { p ->
            p.copy(clips = p.clips.map { if (it.id == targetId) transform(it) else it })
        }
    }

    fun applyAutoNaturalColor() {
        updateSelectedClip { clip ->
            clip.copy(colorGrade = ColorGradeEngine.autoNaturalEnhance(clip.colorGrade))
        }
        showToast("Natural skin-safe auto lighting applied")
    }

    fun resetColorGrade() {
        updateSelectedClip { clip ->
            clip.copy(colorGrade = ColorGrade(naturalSkinTone = true))
        }
        showToast("Color grade reset")
    }

    // ---- AI Background Segmentation ----

    fun runAiBackgroundPreview() {
        val clip = selectedClip() ?: run {
            showToast("Import a video or photo clip first")
            return
        }
        if (clip.background.mode == BackgroundMode.NONE) {
            _aiPreviewBitmap.value = null
            _aiStatusNote.value = null
            return
        }
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _isProcessingAi.value = true
            _aiStatusNote.value = when (clip.background.mode) {
                BackgroundMode.CHROMA_GREEN, BackgroundMode.CHROMA_BLUE -> "Running Chroma Key matte…"
                else -> "Running ML Kit subject segmentation…"
            }
            val frameTime = clip.trimStartMs + ((_playheadMs.value * clip.speed).toLong() % clip.trimmedSourceDurationMs.coerceAtLeast(1L))
            val frame = MediaUtils.extractFrame(
                context = appContext,
                uriString = clip.uri,
                timeMs = frameTime,
                isVideo = clip.type == ClipType.VIDEO,
                maxDim = 640
            )
            if (frame == null) {
                _isProcessingAi.value = false
                _aiStatusNote.value = "Could not extract frame for segmentation."
                return@launch
            }
            val res = aiEngine.processBackground(frame, clip.background)
            res.onSuccess { outBmp ->
                _aiPreviewBitmap.value = outBmp
                _aiStatusNote.value = if (clip.background.mode == BackgroundMode.CHROMA_GREEN || clip.background.mode == BackgroundMode.CHROMA_BLUE) {
                    "Chroma Key active on current frame"
                } else {
                    "On-device ML Kit preview ready (full video matting requires cloud GPU)"
                }
            }.onFailure { err ->
                _aiStatusNote.value = "Segmentation error: ${err.localizedMessage}"
            }
            _isProcessingAi.value = false
        }
    }

    fun clearAiPreview() {
        updateSelectedClip { it.copy(background = BackgroundConfig(mode = BackgroundMode.NONE)) }
        _aiPreviewBitmap.value = null
        _aiStatusNote.value = null
    }

    // ---- Text, Subtitles & Stickers ----

    fun addTextOverlay(text: String = "SAJIDUR PRO", isSubtitle: Boolean = false) {
        val total = _project.value.totalDurationMs.coerceAtLeast(5000L)
        val start = _playheadMs.value.coerceIn(0L, (total - 500L).coerceAtLeast(0L))
        val end = (start + 3500L).coerceAtMost(total)
        val overlay = TextOverlay(
            text = text,
            fontStyle = if (isSubtitle) TextFontStyle.JAKARTA else TextFontStyle.OUTFIT,
            fontSizeSp = if (isSubtitle) 19f else 28f,
            posX = 0.5f,
            posY = if (isSubtitle) 0.80f else 0.45f,
            backgroundPillHex = if (isSubtitle) 0xB8090B10 else null,
            startMs = start,
            endMs = end,
            isSubtitle = isSubtitle,
            animation = if (isSubtitle) TextAnimation.FADE else TextAnimation.POP
        )
        mutateProject { it.copy(textOverlays = it.textOverlays + overlay) }
        _selectedTextId.value = overlay.id
        showToast(if (isSubtitle) "Subtitle caption added" else "Text overlay added")
    }

    fun updateSelectedText(transform: (TextOverlay) -> TextOverlay) {
        val id = _selectedTextId.value ?: _project.value.textOverlays.firstOrNull()?.id ?: return
        mutateProject { p ->
            p.copy(textOverlays = p.textOverlays.map { if (it.id == id) transform(it) else it })
        }
    }

    fun deleteSelectedText() {
        val id = _selectedTextId.value ?: return
        mutateProject { p -> p.copy(textOverlays = p.textOverlays.filterNot { it.id == id }) }
        _selectedTextId.value = _project.value.textOverlays.firstOrNull()?.id
    }

    fun addEmojiSticker(emoji: String) {
        val total = _project.value.totalDurationMs.coerceAtLeast(5000L)
        val start = _playheadMs.value.coerceIn(0L, (total - 500L).coerceAtLeast(0L))
        val sticker = StickerOverlay(
            content = emoji,
            posX = 0.5f,
            posY = 0.35f,
            startMs = start,
            endMs = (start + 3500L).coerceAtMost(total)
        )
        mutateProject { it.copy(stickers = it.stickers + sticker) }
        showToast("Sticker added")
    }

    fun removeLastSticker() {
        mutateProject { p ->
            if (p.stickers.isEmpty()) p else p.copy(stickers = p.stickers.dropLast(1))
        }
    }

    // ---- Audio, Voiceover, SFX, Extract & Beat Sync ----

    fun updateSelectedAudio(transform: (AudioClip) -> AudioClip) {
        val id = _selectedAudioId.value ?: _project.value.audioClips.firstOrNull()?.id ?: return
        mutateProject { p ->
            p.copy(audioClips = p.audioClips.map { if (it.id == id) transform(it) else it })
        }
    }

    fun deleteSelectedAudio() {
        val id = _selectedAudioId.value ?: return
        mutateProject { p -> p.copy(audioClips = p.audioClips.filterNot { it.id == id }) }
        _selectedAudioId.value = _project.value.audioClips.firstOrNull()?.id
    }

    fun startVoiceoverRecording() {
        val result = audioEngine.startVoiceoverRecording()
        result.onSuccess {
            _isRecordingVoiceover.value = true
            _recordingDurationMs.value = 0L
            recordingTimerJob?.cancel()
            recordingTimerJob = viewModelScope.launch {
                val started = System.currentTimeMillis()
                while (isActive && _isRecordingVoiceover.value) {
                    delay(100L)
                    _recordingDurationMs.value = System.currentTimeMillis() - started
                }
            }
        }.onFailure { err ->
            showToast("Mic error: ${err.localizedMessage ?: "Permission denied"}")
        }
    }

    fun stopVoiceoverRecording() {
        recordingTimerJob?.cancel()
        recordingTimerJob = null
        val file = audioEngine.stopVoiceoverRecording()
        val dur = _recordingDurationMs.value.coerceAtLeast(500L)
        _isRecordingVoiceover.value = false
        _recordingDurationMs.value = 0L
        if (file != null) {
            val clip = AudioClip(
                uri = Uri.fromFile(file).toString(),
                name = "Voiceover ${MediaUtils.formatShortDuration(dur)}",
                sourceDurationMs = dur,
                startOnTimelineMs = _playheadMs.value,
                trimStartMs = 0L,
                trimEndMs = dur,
                volume = 1.0f,
                isVoiceover = true
            )
            mutateProject { it.copy(audioClips = it.audioClips + clip) }
            _selectedAudioId.value = clip.id
            loadWaveformForAudio(clip)
            showToast("Voiceover added to timeline!")
        } else {
            showToast("Recording was too short or cancelled")
        }
    }

    fun extractAudioFromSelectedVideo() {
        val clip = selectedClip() ?: return
        if (clip.type != ClipType.VIDEO) {
            showToast("Select a video clip to extract audio")
            return
        }
        viewModelScope.launch {
            val res = audioEngine.extractAudioFromVideo(clip.uri)
            res.onSuccess { (file, durMs) ->
                val audioClip = AudioClip(
                    uri = Uri.fromFile(file).toString(),
                    name = "Audio: ${clip.displayName.substringBeforeLast('.')}",
                    sourceDurationMs = durMs,
                    startOnTimelineMs = 0L,
                    trimStartMs = 0L,
                    trimEndMs = durMs
                )
                mutateProject { p ->
                    p.copy(
                        audioClips = p.audioClips + audioClip,
                        clips = p.clips.map { if (it.id == clip.id) it.copy(muted = true) else it }
                    )
                }
                _selectedAudioId.value = audioClip.id
                loadWaveformForAudio(audioClip)
                showToast("Extracted audio track & muted source clip")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "No audio track found in clip")
            }
        }
    }

    fun previewAndAddSfx(sfx: SoundEffectItem, addToTimeline: Boolean) {
        viewModelScope.launch {
            try {
                val file = audioEngine.getOrCreateSfxFile(sfx)
                _previewingSfxId.value = sfx.id
                audioEngine.previewAudioFile(file) {
                    if (_previewingSfxId.value == sfx.id) _previewingSfxId.value = null
                }
                if (addToTimeline) {
                    val clip = AudioClip(
                        uri = Uri.fromFile(file).toString(),
                        name = "${sfx.emoji} ${sfx.name}",
                        sourceDurationMs = sfx.durationMs,
                        startOnTimelineMs = _playheadMs.value,
                        trimStartMs = 0L,
                        trimEndMs = sfx.durationMs,
                        volume = 0.95f,
                        isSfx = true
                    )
                    mutateProject { it.copy(audioClips = it.audioClips + clip) }
                    _selectedAudioId.value = clip.id
                    loadWaveformForAudio(clip)
                    showToast("Added ${sfx.emoji} ${sfx.name} at ${MediaUtils.formatShortDuration(_playheadMs.value)}")
                }
            } catch (e: Exception) {
                _previewingSfxId.value = null
                showToast("SFX error: ${e.localizedMessage}")
            }
        }
    }

    fun stopSfxPreview() {
        audioEngine.stopPreview()
        _previewingSfxId.value = null
    }

    fun launchEditorAndAddSfx(sfx: SoundEffectItem) {
        if (_project.value.clips.isEmpty()) {
            val starterClip = MediaClip(
                uri = "res://${R.drawable.img_template_golden}",
                displayName = "Comedy Clip",
                type = ClipType.IMAGE,
                sourceDurationMs = 6000L,
                trimStartMs = 0L,
                trimEndMs = 6000L
            )
            openProject(VideoProject(title = "Funny Edit", clips = listOf(starterClip)))
        } else {
            _destination.value = AppDestination.EDITOR
        }
        _selectedTool.value = EditorToolTab.AUDIO
        previewAndAddSfx(sfx, addToTimeline = true)
    }

    fun moveAudioClip(id: String, newStartMs: Long) {
        val clamped = newStartMs.coerceAtLeast(0L)
        mutateProject(recordUndo = false) { p ->
            p.copy(audioClips = p.audioClips.map { if (it.id == id) it.copy(startOnTimelineMs = clamped) else it })
        }
    }

    fun splitAudioAtPlayhead() {
        val audio = _project.value.audioClips.firstOrNull { it.id == _selectedAudioId.value } ?: run {
            showToast("Select an audio track first")
            return
        }
        val pos = _playheadMs.value
        val audioEnd = audio.startOnTimelineMs + audio.effectiveDurationMs
        if (pos <= audio.startOnTimelineMs + 180L || pos >= audioEnd - 180L) {
            showToast("Place playhead inside the selected sound to cut")
            return
        }
        val splitOffset = pos - audio.startOnTimelineMs
        val splitSource = audio.trimStartMs + splitOffset
        val left = audio.copy(trimEndMs = splitSource)
        val right = audio.copy(
            id = UUID.randomUUID().toString(),
            name = "${audio.name} (2)",
            startOnTimelineMs = pos,
            trimStartMs = splitSource
        )
        mutateProject { p ->
            val list = p.audioClips.toMutableList()
            val idx = list.indexOfFirst { it.id == audio.id }
            if (idx >= 0) {
                list.removeAt(idx)
                list.add(idx, left)
                list.add(idx + 1, right)
            }
            p.copy(audioClips = list)
        }
        _selectedAudioId.value = right.id
        loadWaveformForAudio(left)
        loadWaveformForAudio(right)
        showToast("Cut audio at ${MediaUtils.formatTimecode(pos)}")
    }

    fun replaceSelectedAudioWithSfx(sfx: SoundEffectItem) {
        val target = _project.value.audioClips.firstOrNull { it.id == _selectedAudioId.value }
        if (target == null) {
            previewAndAddSfx(sfx, addToTimeline = true)
            return
        }
        viewModelScope.launch {
            val file = audioEngine.getOrCreateSfxFile(sfx)
            val replaced = target.copy(
                uri = Uri.fromFile(file).toString(),
                name = "${sfx.emoji} ${sfx.name}",
                sourceDurationMs = sfx.durationMs,
                trimStartMs = 0L,
                trimEndMs = sfx.durationMs,
                isSfx = true,
                isVoiceover = false
            )
            mutateProject { p ->
                p.copy(audioClips = p.audioClips.map { if (it.id == target.id) replaced else it })
            }
            loadWaveformForAudio(replaced)
            showToast("Replaced sound with ${sfx.name}")
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setDarkMode(enabled)
        }
    }

    fun toggleBeatMarkerAtPlayhead() {
        val pos = _playheadMs.value
        mutateProject { p ->
            val existing = p.beatMarkersMs.firstOrNull { kotlin.math.abs(it - pos) < 180L }
            val updated = if (existing != null) {
                p.beatMarkersMs.filterNot { it == existing }
            } else {
                (p.beatMarkersMs + pos).sorted()
            }
            p.copy(beatMarkersMs = updated)
        }
        showToast("Beat sync marker updated")
    }

    // ---- AI Enhance Helpers ----

    fun updateEnhance(transform: (EnhanceConfig) -> EnhanceConfig) {
        updateSelectedClip { clip ->
            clip.copy(enhance = transform(clip.enhance))
        }
    }

    // ---- Export ----

    fun openExportSheet() {
        pause()
        _exportState.value = ExportState.Idle
        _showExportSheet.value = true
    }

    fun closeExportSheet() {
        if (_exportState.value is ExportState.Running) return
        _showExportSheet.value = false
    }

    fun updateExportSettings(transform: (ExportSettings) -> ExportSettings) {
        _exportSettings.value = transform(_exportSettings.value)
    }

    fun startExport() {
        val settings = _exportSettings.value
        exportEngine.startExport(_project.value, settings) { state ->
            _exportState.value = state
            if (state is ExportState.Completed) {
                refreshCacheSize()
            }
        }
    }

    fun cancelExport() {
        exportEngine.cancelExport()
        _exportState.value = ExportState.Idle
    }

    fun shareExport(file: File) {
        exportEngine.shareExportedFile(file)
    }

    // ---- Undo / Redo ----

    private fun mutateProject(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        val prev = _project.value
        val next = transform(prev)
        if (next == prev) return
        if (recordUndo) {
            undoStack.addLast(prev)
            if (undoStack.size > 40) undoStack.removeFirst()
            redoStack.clear()
            updateUndoRedoFlags()
        }
        _project.value = next
        if (preferences.value.autoSaveEnabled) {
            saveCurrentProject()
        }
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(_project.value)
        _project.value = prev
        updateUndoRedoFlags()
        saveCurrentProject()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(_project.value)
        _project.value = next
        updateUndoRedoFlags()
        saveCurrentProject()
    }

    private fun updateUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun saveCurrentProject() {
        val snap = _project.value
        if (snap.clips.isEmpty() && snap.title == "Untitled Edit") return
        viewModelScope.launch {
            repository.saveProject(snap)
        }
    }

    // ---- Cache & Thumbnails ----

    private fun loadThumbnailsForClip(clip: MediaClip) {
        viewModelScope.launch {
            val frames = MediaUtils.extractThumbnailStrip(
                context = appContext,
                uriString = clip.uri,
                isVideo = clip.type == ClipType.VIDEO,
                trimStartMs = clip.trimStartMs,
                trimEndMs = clip.trimEndMs,
                count = 6
            )
            if (frames.isNotEmpty()) {
                _clipThumbnails.value = _clipThumbnails.value + (clip.id to frames)
            }
        }
    }

    private fun loadWaveformForAudio(audio: AudioClip) {
        viewModelScope.launch {
            val bars = MediaUtils.extractWaveform(audio.uri, barCount = 44)
            _audioWaveforms.value = _audioWaveforms.value + (audio.id to bars)
        }
    }

    fun refreshCacheSize() {
        viewModelScope.launch(Dispatchers.IO) {
            val cacheMb = MediaUtils.getDirectorySizeMb(appContext.cacheDir)
            withContext(Dispatchers.Main) {
                _cacheSizeMb.value = cacheMb
            }
        }
    }

    fun clearExportCache() {
        viewModelScope.launch(Dispatchers.IO) {
            File(appContext.cacheDir, "exports").deleteRecursively()
            withContext(Dispatchers.Main) {
                refreshCacheSize()
                showToast("Export cache cleared")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pause()
        audioEngine.release()
        aiEngine.close()
        exportEngine.cancelExport()
    }
}
