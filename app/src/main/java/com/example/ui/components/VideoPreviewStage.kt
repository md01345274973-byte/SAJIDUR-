package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.ColorMatrixColorFilter as AndroidColorMatrixColorFilter
import android.net.Uri
import android.view.TextureView
import android.view.ViewGroup
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.example.data.model.ClipType
import com.example.data.model.TextAnimation
import com.example.data.model.TextFontStyle
import com.example.data.model.TransitionType
import com.example.data.model.VfxType
import com.example.data.model.VideoProject
import com.example.engine.ColorGradeEngine
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandRose
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.StudioTheme
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun VideoPreviewStage(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    aiPreviewBitmap: Bitmap?,
    isProcessingAi: Boolean,
    compareBeforeAfter: Boolean,
    selectedTextId: String?,
    onSelectText: (String) -> Unit,
    onMoveText: (String, Float, Float) -> Unit,
    onImportPrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val activePair = remember(project, playheadMs) { project.clipAt(playheadMs) }
    val activeClip = activePair?.first
    val localOffsetMs = activePair?.second ?: 0L
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }
    DisposableEffect(Unit) { onDispose { exoPlayer.release() } }

    LaunchedEffect(activeClip?.id, activeClip?.uri, activeClip?.type) {
        if (activeClip != null && activeClip.type == ClipType.VIDEO) {
            exoPlayer.setMediaItem(MediaItem.fromUri(activeClip.uri.toUri()))
            exoPlayer.prepare()
            val targetSrc = activeClip.trimStartMs + (localOffsetMs * activeClip.speed).toLong()
            exoPlayer.seekTo(targetSrc.coerceIn(activeClip.trimStartMs, activeClip.trimEndMs))
        } else {
            exoPlayer.stop()
        }
    }

    LaunchedEffect(isPlaying, activeClip?.speed, activeClip?.volume, activeClip?.muted, activeClip?.reversed) {
        if (activeClip != null && activeClip.type == ClipType.VIDEO) {
            exoPlayer.playbackParameters = PlaybackParameters(activeClip.speed.coerceIn(0.25f, 4f))
            exoPlayer.volume = if (activeClip.muted) 0f else activeClip.volume.coerceIn(0f, 1.5f)
            exoPlayer.playWhenReady = isPlaying && !activeClip.reversed
        } else {
            exoPlayer.playWhenReady = false
        }
    }

    LaunchedEffect(playheadMs, isPlaying, activeClip?.reversed) {
        if (activeClip != null && activeClip.type == ClipType.VIDEO && (!isPlaying || activeClip.reversed)) {
            val targetSrc = activeClip.trimStartMs + (localOffsetMs * activeClip.speed).toLong()
            val clamped = targetSrc.coerceIn(activeClip.trimStartMs, activeClip.trimEndMs)
            if (kotlin.math.abs(exoPlayer.currentPosition - clamped) > 90L) {
                exoPlayer.seekTo(clamped)
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "vfx_clock")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "vfx_phase"
    )
    var splitFraction by remember { mutableFloatStateOf(0.5f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (activeClip == null) {
            Surface(
                onClick = onImportPrompt,
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.5.dp, palette.outline),
                shadowElevation = if (palette.isDark) 0.dp else 4.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(project.aspectRatio.ratio.coerceIn(0.5f, 2.0f), matchHeightConstraintsFirst = true)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(palette.brandGradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, "Add media clip", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Tap to Import Media", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Text("Video or photos • ${project.aspectRatio.label}", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.textSecondary)
                }
            }
            return@Box
        }

        val transDur = activeClip.effect.transitionDurationMs.coerceAtLeast(200L).toFloat()
        val inProg = (localOffsetMs / transDur).coerceIn(0f, 1f)
        val outProg = ((activeClip.effectiveDurationMs - localOffsetMs) / transDur).coerceIn(0f, 1f)
        var transAlpha = 1f
        var transScale = 1f
        var transOffsetX = 0f
        var flashAlpha = 0f
        when (activeClip.effect.transitionIn) {
            TransitionType.FADE, TransitionType.DISSOLVE -> transAlpha = inProg
            TransitionType.ZOOM_IN -> transScale = 1.25f - 0.25f * inProg
            TransitionType.ZOOM_OUT -> transScale = 0.80f + 0.20f * inProg
            TransitionType.SLIDE_LEFT -> transOffsetX = (1f - inProg) * 0.6f
            TransitionType.FLASH -> flashAlpha = (1f - inProg) * 0.85f
            TransitionType.NONE -> Unit
        }
        when (activeClip.effect.transitionOut) {
            TransitionType.FADE, TransitionType.DISSOLVE -> transAlpha = minOf(transAlpha, outProg)
            TransitionType.ZOOM_IN -> if (outProg < 1f) transScale *= (1f + (1f - outProg) * 0.25f)
            TransitionType.ZOOM_OUT -> if (outProg < 1f) transScale *= (0.85f + 0.15f * outProg)
            TransitionType.FLASH -> flashAlpha = maxOf(flashAlpha, (1f - outProg) * 0.85f)
            else -> Unit
        }

        val composeColorFilter = remember(activeClip.colorGrade, activeClip.enhance) {
            ColorFilter.colorMatrix(ColorGradeEngine.toComposeColorMatrix(activeClip.colorGrade, activeClip.enhance))
        }
        val androidColorFilter = remember(activeClip.colorGrade, activeClip.enhance) {
            AndroidColorMatrixColorFilter(ColorGradeEngine.buildColorMatrixArray(activeClip.colorGrade, activeClip.enhance))
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(project.aspectRatio.ratio.coerceIn(0.45f, 2.35f), matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(1.5.dp, palette.outline, RoundedCornerShape(16.dp))
                .clipToBounds()
        ) {
            val stageW = constraints.maxWidth.toFloat()
            val stageH = constraints.maxHeight.toFloat()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val zoom = activeClip.scale * (1f + activeClip.cropFactor * 0.8f) * transScale
                        scaleX = zoom * if (activeClip.flipHorizontal) -1f else 1f
                        scaleY = zoom * if (activeClip.flipVertical) -1f else 1f
                        rotationZ = activeClip.rotationDeg.toFloat()
                        translationX = (activeClip.offsetX + transOffsetX) * stageW
                        translationY = activeClip.offsetY * stageH
                        alpha = transAlpha
                    }
            ) {
                if (aiPreviewBitmap != null && !isPlaying) {
                    Image(
                        bitmap = aiPreviewBitmap.asImageBitmap(),
                        contentDescription = "AI background processed preview",
                        contentScale = ContentScale.Crop,
                        colorFilter = if (compareBeforeAfter) null else composeColorFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (activeClip.type == ClipType.VIDEO) {
                    AndroidView(
                        factory = { ctx ->
                            TextureView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                exoPlayer.setVideoTextureView(this)
                            }
                        },
                        update = { textureView ->
                            if (!compareBeforeAfter) {
                                val paint = android.graphics.Paint().apply { colorFilter = androidColorFilter }
                                textureView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, paint)
                            } else {
                                textureView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val imgModel: Any = if (activeClip.uri.startsWith("res://")) {
                        activeClip.uri.removePrefix("res://").toIntOrNull() ?: activeClip.uri
                    } else Uri.parse(activeClip.uri)
                    AsyncImage(
                        model = imgModel,
                        contentDescription = activeClip.displayName,
                        contentScale = ContentScale.Crop,
                        colorFilter = if (compareBeforeAfter) null else composeColorFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (compareBeforeAfter) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            clipRect(left = size.width * splitFraction, top = 0f, right = size.width, bottom = size.height) {
                                this@drawWithContent.drawContent()
                            }
                        }
                ) {
                    val imgModel: Any? = if (activeClip.type == ClipType.IMAGE) {
                        if (activeClip.uri.startsWith("res://")) activeClip.uri.removePrefix("res://").toIntOrNull()
                        else Uri.parse(activeClip.uri)
                    } else null
                    if (imgModel != null) {
                        AsyncImage(
                            model = imgModel,
                            contentDescription = "Enhanced preview half",
                            contentScale = ContentScale.Crop,
                            colorFilter = composeColorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(palette.primary.copy(alpha = 0.08f)))
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                splitFraction = (change.position.x / stageW).coerceIn(0.1f, 0.9f)
                            }
                        }
                ) {
                    Box(modifier = Modifier.offset { IntOffset((stageW * splitFraction).roundToInt() - 2, 0) }.fillMaxHeight().width(2.dp).background(palette.primary))
                    Surface(
                        shape = CircleShape,
                        color = palette.primary,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset { IntOffset((stageW * splitFraction).roundToInt() - 32, 0) }
                            .size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Compare, "Compare slider", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    StudioBadge("BEFORE", Color.Black.copy(alpha = 0.7f), Modifier.align(Alignment.TopStart).padding(8.dp))
                    StudioBadge("AFTER", palette.primary, Modifier.align(Alignment.TopEnd).padding(8.dp))
                }
            }

            if (activeClip.effect.vfxType != VfxType.NONE && !compareBeforeAfter) {
                VfxOverlayCanvas(activeClip.effect.vfxType, activeClip.effect.intensity, animPhase, Modifier.fillMaxSize())
            }

            if (flashAlpha > 0.01f) {
                Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = flashAlpha)))
            }

            project.stickers
                .filter { playheadMs in it.startMs..it.endMs || project.totalDurationMs == 0L }
                .forEach { sticker ->
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    ((sticker.posX - 0.5f) * stageW).roundToInt(),
                                    ((sticker.posY - 0.5f) * stageH).roundToInt()
                                )
                            }
                            .align(Alignment.Center)
                            .alpha(sticker.opacity)
                    ) {
                        if (sticker.isImageUri) {
                            AsyncImage(
                                model = Uri.parse(sticker.content),
                                contentDescription = "Watermark logo",
                                modifier = Modifier.size(sticker.sizeDp.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(text = sticker.content, fontSize = (sticker.sizeDp * 0.7f).sp)
                        }
                    }
                }

            project.textOverlays
                .filter { playheadMs in it.startMs..it.endMs || (it.startMs == 0L && playheadMs <= it.endMs) }
                .forEach { overlay ->
                    val isSelected = overlay.id == selectedTextId
                    val elapsed = (playheadMs - overlay.startMs).coerceAtLeast(0L)
                    val animAlpha = when (overlay.animation) {
                        TextAnimation.FADE -> (elapsed / 400f).coerceIn(0f, 1f)
                        TextAnimation.GLOW_PULSE -> 0.75f + 0.25f * sin(animPhase * Math.PI * 2).toFloat()
                        else -> 1f
                    }
                    val animScale = when (overlay.animation) {
                        TextAnimation.POP -> 0.6f + 0.4f * (elapsed / 280f).coerceIn(0f, 1f)
                        else -> 1f
                    }
                    val slideY = when (overlay.animation) {
                        TextAnimation.SLIDE_UP -> (1f - (elapsed / 350f).coerceIn(0f, 1f)) * 40f
                        else -> 0f
                    }
                    val displayedText = if (overlay.animation == TextAnimation.TYPEWRITER) {
                        val chars = (elapsed / 70L).toInt().coerceIn(1, overlay.text.length)
                        overlay.text.take(chars)
                    } else overlay.text

                    val family = when (overlay.fontStyle) {
                        TextFontStyle.OUTFIT -> OutfitFontFamily
                        TextFontStyle.BEBAS -> BebasNeueFamily
                        TextFontStyle.PLAYFAIR -> PlayfairDisplayFamily
                        TextFontStyle.JAKARTA -> PlusJakartaSansFamily
                        TextFontStyle.MONO -> JetBrainsMonoFamily
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset {
                                IntOffset(
                                    ((overlay.posX - 0.5f) * stageW).roundToInt(),
                                    ((overlay.posY - 0.5f) * stageH + slideY).roundToInt()
                                )
                            }
                            .graphicsLayer { alpha = animAlpha; scaleX = animScale; scaleY = animScale }
                            .then(if (isSelected) Modifier.border(1.5.dp, palette.primary, RoundedCornerShape(6.dp)) else Modifier)
                            .clickable { onSelectText(overlay.id) }
                            .pointerInput(overlay.id) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val nx = (overlay.posX + dragAmount.x / stageW).coerceIn(0.08f, 0.92f)
                                    val ny = (overlay.posY + dragAmount.y / stageH).coerceIn(0.08f, 0.92f)
                                    onMoveText(overlay.id, nx, ny)
                                }
                            }
                            .then(
                                if (overlay.backgroundPillHex != null) {
                                    Modifier.clip(RoundedCornerShape(8.dp)).background(Color(overlay.backgroundPillHex)).padding(horizontal = 10.dp, vertical = 4.dp)
                                } else Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                    ) {
                        Text(
                            text = displayedText,
                            style = TextStyle(
                                fontFamily = family,
                                fontWeight = FontWeight.Bold,
                                fontSize = overlay.fontSizeSp.sp,
                                color = Color(overlay.colorHex),
                                shadow = if (overlay.hasShadow) Shadow(color = Color(overlay.outlineColorHex).copy(alpha = 0.85f), offset = Offset(0f, 3f), blurRadius = 10f) else null
                            )
                        )
                    }
                }

            if (isProcessingAi) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surface.copy(alpha = 0.92f))
                        .border(1.dp, palette.primary, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("AI SEGMENTING…", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = palette.primary)
                }
            }
        }
    }
}

@Composable
private fun VfxOverlayCanvas(
    vfxType: VfxType,
    intensity: Float,
    phase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val a = intensity.coerceIn(0.1f, 1f)

        when (vfxType) {
            VfxType.CINEMATIC -> {
                val barH = h * (0.09f * a).coerceAtLeast(0.04f)
                drawRect(Color.Black, Offset.Zero, Size(w, barH))
                drawRect(Color.Black, Offset(0f, h - barH), Size(w, barH))
                drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f * a)), Offset(w / 2f, h / 2f), w * 0.72f))
            }
            VfxType.GLOW -> {
                drawRect(Brush.radialGradient(listOf(Color(0xFFFFF8E1).copy(alpha = 0.24f * a), Color.Transparent), Offset(w * 0.5f, h * 0.42f), w * 0.65f), blendMode = BlendMode.Screen)
            }
            VfxType.MOTION_BLUR -> {
                for (i in 0 until 18) {
                    val y = (h / 18) * i + (phase * 30f % 16f)
                    drawLine(Color.White.copy(alpha = 0.08f * a), Offset(0f, y), Offset(w, y + 6f), 3f)
                }
            }
            VfxType.LIGHT_LEAK -> {
                val shift = sin(phase * Math.PI * 2).toFloat() * 0.1f
                drawRect(
                    Brush.radialGradient(listOf(Color(0xFFFF6D00).copy(alpha = 0.42f * a), Color(0xFFFF1744).copy(alpha = 0.18f * a), Color.Transparent), Offset(w * (0.08f + shift), h * 0.28f), w * 0.75f),
                    blendMode = BlendMode.Screen
                )
            }
            VfxType.GLITCH -> {
                val rng = Random((phase * 10).toInt())
                for (i in 0 until 6) {
                    val y = rng.nextFloat() * h
                    val sliceH = (6f + rng.nextFloat() * 18f) * a
                    val color = if (i % 2 == 0) BrandCyan.copy(alpha = 0.28f * a) else BrandRose.copy(alpha = 0.26f * a)
                    drawRect(color, Offset((rng.nextFloat() - 0.5f) * 28f, y), Size(w, sliceH))
                }
            }
            VfxType.VINTAGE_FILM -> {
                drawRect(Color(0xFF704214).copy(alpha = 0.22f * a))
                drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f * a)), Offset(w / 2f, h / 2f), w * 0.68f))
                val rng = Random((phase * 24).toInt())
                drawLine(Color.White.copy(alpha = 0.18f * a), Offset(rng.nextFloat() * w, 0f), Offset(rng.nextFloat() * w, h), 1.5f)
            }
            VfxType.RGB_SPLIT -> {
                drawRect(Brush.horizontalGradient(listOf(Color(0xFFFF1744).copy(alpha = 0.24f * a), Color.Transparent, BrandCyan.copy(alpha = 0.24f * a))), blendMode = BlendMode.Screen)
            }
            VfxType.VHS -> {
                var y = 0f
                while (y < h) { drawLine(Color.Black.copy(alpha = 0.22f * a), Offset(0f, y), Offset(w, y), 2f); y += 8f }
                drawRect(Color.White.copy(alpha = 0.16f * a), Offset(0f, (phase * h) % h), Size(w, 16f))
            }
            VfxType.NEON -> {
                drawRect(Brush.linearGradient(listOf(BrandCyan.copy(alpha = 0.22f * a), Color.Transparent, BrandRose.copy(alpha = 0.26f * a))), blendMode = BlendMode.Screen)
            }
            VfxType.LENS_FLARE -> {
                val fx = w * (0.2f + 0.6f * (0.5f + 0.5f * sin(phase * Math.PI * 2).toFloat()))
                val fy = h * 0.34f
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, BrandCyan.copy(alpha = 0.35f * a), Color.White.copy(alpha = 0.65f * a), BrandAmber.copy(alpha = 0.30f * a), Color.Transparent)), Offset(0f, fy - 12f), Size(w, 24f), blendMode = BlendMode.Screen)
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f * a), Color.Transparent), Offset(fx, fy), w * 0.25f), w * 0.25f, Offset(fx, fy), blendMode = BlendMode.Screen)
            }
            VfxType.FILM_GRAIN -> {
                val rng = Random((phase * 15).toInt())
                for (i in 0 until 140) {
                    drawCircle(if (i % 2 == 0) Color.White.copy(alpha = 0.14f * a) else Color.Black.copy(alpha = 0.22f * a), 1.6f, Offset(rng.nextFloat() * w, rng.nextFloat() * h))
                }
            }
            VfxType.NONE -> Unit
        }
    }
}
