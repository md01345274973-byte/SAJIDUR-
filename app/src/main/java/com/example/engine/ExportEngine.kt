package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbMatrix
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.effect.TextureOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.example.data.model.ClipType
import com.example.data.model.ExportSettings
import com.example.data.model.MediaClip
import com.example.data.model.VideoProject
import com.google.common.collect.ImmutableList
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface ExportState {
    data object Idle : ExportState
    data class Running(val progressPercent: Int, val stage: String) : ExportState
    data class Completed(
        val file: File,
        val galleryUri: Uri?,
        val fileSizeMb: Float,
        val durationMs: Long
    ) : ExportState
    data class Failed(val message: String) : ExportState
}

/**
 * Real MP4 exporter powered by Jetpack Media3 Transformer.
 * Supports multi-clip merge, trimming, crop/rotate/flip/scale, speed changes,
 * color grading via OpenGL RgbMatrix, text/watermark overlay, resolution & bitrate control,
 * and MediaStore gallery export.
 */
@UnstableApi
class ExportEngine(private val context: Context) {

    private var activeTransformer: Transformer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null

    fun startExport(
        project: VideoProject,
        settings: ExportSettings,
        onState: (ExportState) -> Unit
    ) {
        if (project.clips.isEmpty()) {
            onState(ExportState.Failed("Add at least one video or photo clip before exporting."))
            return
        }

        cancelExport()
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeTitle = project.title.replace(Regex("[^a-zA-Z0-9_]"), "_").take(24).ifBlank { "SajidurEdit" }
        val outputFile = File(exportDir, "${safeTitle}_$stamp.mp4")

        val targetHeight = settings.resolution.heightPx
        val aspect = project.aspectRatio.ratio
        val targetWidth = ((targetHeight * aspect).toInt() / 2) * 2
        val evenHeight = (targetHeight / 2) * 2

        val videoEditedItems = project.clips.map { clip ->
            buildEditedMediaItem(clip, project, settings, targetWidth, evenHeight)
        }

        val videoSequence = EditedMediaItemSequence.Builder(videoEditedItems).build()
        val sequences = mutableListOf(videoSequence)

        // Mix the first imported audio/voiceover/SFX clip as a real background audio sequence when requested
        if (settings.includeAudio && project.audioClips.isNotEmpty()) {
            val audioItems = project.audioClips.mapNotNull { audio ->
                val uri = audio.uri.toUri()
                val mediaItem = MediaItem.Builder()
                    .setUri(uri)
                    .setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(audio.trimStartMs.coerceAtLeast(0L))
                            .setEndPositionMs(audio.trimEndMs.coerceAtLeast(audio.trimStartMs + 250L))
                            .build()
                    )
                    .build()
                EditedMediaItem.Builder(mediaItem)
                    .setRemoveVideo(true)
                    .build()
            }
            if (audioItems.isNotEmpty()) {
                sequences.add(
                    EditedMediaItemSequence.Builder(audioItems)
                        .build()
                )
            }
        }

        val composition = Composition.Builder(sequences).build()

        val encoderFactory = androidx.media3.transformer.DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(settings.bitrateMbps * 1_000_000)
                    .build()
            )
            .build()

        val transformer = Transformer.Builder(context)
            .setVideoMimeType(MimeTypes.VIDEO_H264)
            .setAudioMimeType(MimeTypes.AUDIO_AAC)
            .setEncoderFactory(encoderFactory)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    stopPolling()
                    val galleryUri = saveToGallery(outputFile, "${safeTitle}_$stamp.mp4")
                    val sizeMb = outputFile.length() / (1024f * 1024f)
                    onState(
                        ExportState.Completed(
                            file = outputFile,
                            galleryUri = galleryUri,
                            fileSizeMb = sizeMb,
                            durationMs = exportResult.durationMs.takeIf { it > 0 } ?: project.totalDurationMs
                        )
                    )
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    stopPolling()
                    val hint = when {
                        exportException.errorCode == ExportException.ERROR_CODE_ENCODER_INIT_FAILED ->
                            "This device encoder doesn't support ${settings.resolution.label} at ${settings.fps} FPS. Try 1080p Full HD @ 30 FPS."
                        else -> exportException.localizedMessage ?: "Export failed during video rendering."
                    }
                    onState(ExportState.Failed(hint))
                }
            })
            .build()

        activeTransformer = transformer
        onState(ExportState.Running(2, "Initializing hardware encoder…"))

        try {
            transformer.start(composition, outputFile.absolutePath)
            startPolling(transformer, onState)
        } catch (e: Exception) {
            stopPolling()
            onState(ExportState.Failed(e.localizedMessage ?: "Failed to start MP4 export."))
        }
    }

    private fun buildEditedMediaItem(
        clip: MediaClip,
        project: VideoProject,
        settings: ExportSettings,
        targetW: Int,
        targetH: Int
    ): EditedMediaItem {
        val uri = clip.uri.toUri()
        val mediaItemBuilder = MediaItem.Builder().setUri(uri)
        if (clip.type == ClipType.VIDEO) {
            mediaItemBuilder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                    .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 250L))
                    .build()
            )
        }

        val videoEffects = mutableListOf<Effect>()

        // 1. Scale / Flip / Rotate transform
        val flipX = if (clip.flipHorizontal) -1f else 1f
        val flipY = if (clip.flipVertical) -1f else 1f
        val zoomScale = clip.scale.coerceIn(0.5f, 2.5f) * (1f + clip.cropFactor * 0.7f)
        if (clip.rotationDeg != 0 || clip.flipHorizontal || clip.flipVertical || zoomScale != 1f) {
            videoEffects.add(
                ScaleAndRotateTransformation.Builder()
                    .setScale(zoomScale * flipX, zoomScale * flipY)
                    .setRotationDegrees(clip.rotationDeg.toFloat())
                    .build()
            )
        }

        // 2. Output resolution framing
        videoEffects.add(Presentation.createForWidthAndHeight(targetW, targetH, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP))

        // 3. Exact Color Grade + AI Low-Light lift via OpenGL RgbMatrix
        if (!clip.colorGrade.isDefault() || clip.enhance.enabled) {
            val glMatrix = ColorGradeEngine.toOpenGl4x4Matrix(clip.colorGrade, clip.enhance)
            videoEffects.add(object : RgbMatrix {
                override fun getMatrix(presentationTimeUs: Long, useHdr: Boolean): FloatArray {
                    return glMatrix
                }
            })
        }

        // 4. Speed change
        if (clip.type == ClipType.VIDEO && kotlin.math.abs(clip.speed - 1f) > 0.02f) {
            videoEffects.add(SpeedChangeEffect(clip.speed.coerceIn(0.25f, 4.0f)))
        }

        // 5. Burn text overlays / watermarks via BitmapOverlay when enabled
        if (settings.burnSubtitles && project.textOverlays.isNotEmpty()) {
            val overlayBmp = renderTextOverlaysBitmap(project, targetW, targetH)
            if (overlayBmp != null) {
                val bmpOverlay = BitmapOverlay.createStaticBitmapOverlay(overlayBmp)
                val overlays: ImmutableList<TextureOverlay> = ImmutableList.of(bmpOverlay)
                videoEffects.add(OverlayEffect(overlays))
            }
        }

        val effects = Effects(ImmutableList.of<AudioProcessor>(), videoEffects)
        val builder = EditedMediaItem.Builder(mediaItemBuilder.build())
            .setEffects(effects)
            .setRemoveAudio(clip.muted || !settings.includeAudio || clip.type == ClipType.IMAGE)

        if (clip.type == ClipType.IMAGE) {
            builder.setDurationUs(clip.effectiveDurationMs * 1000L)
            builder.setFrameRate(settings.fps.coerceIn(24, 60))
        }

        return builder.build()
    }

    private fun renderTextOverlaysBitmap(project: VideoProject, w: Int, h: Int): Bitmap? {
        if (project.textOverlays.isEmpty()) return null
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val scaleFactor = h / 720f
        for (overlay in project.textOverlays) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = overlay.colorHex.toInt()
                textSize = overlay.fontSizeSp * 1.4f * scaleFactor
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                if (overlay.hasShadow) {
                    setShadowLayer(8f * scaleFactor, 0f, 3f * scaleFactor, Color.argb(190, 0, 0, 0))
                }
            }
            val cx = overlay.posX.coerceIn(0.1f, 0.9f) * w
            val cy = overlay.posY.coerceIn(0.1f, 0.9f) * h
            if (overlay.hasOutline) {
                val strokePaint = Paint(textPaint).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 4f * scaleFactor
                    color = overlay.outlineColorHex.toInt()
                }
                canvas.drawText(overlay.text, cx, cy, strokePaint)
            }
            canvas.drawText(overlay.text, cx, cy, textPaint)
        }
        return bmp
    }

    private fun startPolling(transformer: Transformer, onState: (ExportState) -> Unit) {
        stopPolling()
        val holder = ProgressHolder()
        val runnable = object : Runnable {
            override fun run() {
                val state = transformer.getProgress(holder)
                when (state) {
                    Transformer.PROGRESS_STATE_AVAILABLE -> {
                        val pct = holder.progress.coerceIn(1, 99)
                        val stage = when {
                            pct < 30 -> "Applying color grade & transforms…"
                            pct < 70 -> "Encoding frames to MP4…"
                            else -> "Muxing audio & finalizing file…"
                        }
                        onState(ExportState.Running(pct, stage))
                    }
                    Transformer.PROGRESS_STATE_WAITING_FOR_AVAILABILITY -> {
                        onState(ExportState.Running(5, "Preparing codec pipeline…"))
                    }
                    else -> Unit
                }
                if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                    mainHandler.postDelayed(this, 300L)
                }
            }
        }
        progressRunnable = runnable
        mainHandler.post(runnable)
    }

    private fun stopPolling() {
        progressRunnable?.let { mainHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    fun cancelExport() {
        stopPolling()
        runCatching { activeTransformer?.cancel() }
        activeTransformer = null
    }

    private fun saveToGallery(file: File, displayName: String): Uri? {
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/SajidurPro")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(file).use { input ->
                    input.copyTo(out)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        }.getOrNull()
    }

    fun shareExportedFile(file: File) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Share Exported Video").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }
}
