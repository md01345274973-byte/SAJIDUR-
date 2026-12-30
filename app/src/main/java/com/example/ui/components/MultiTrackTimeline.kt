package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VideoProject
import com.example.engine.MediaUtils
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioTheme
import kotlin.math.roundToInt

/**
 * Adaptive Multi-Track Timeline (Clean White default & Dark Mode supported):
 * - Interactive horizontal DRAG on any audio/SFX clip to sync it with video scenes!
 */
@Composable
fun MultiTrackTimeline(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedClipId: String?,
    selectedAudioId: String?,
    selectedTextId: String?,
    clipThumbnails: Map<String, List<Bitmap>>,
    audioWaveforms: Map<String, List<Float>>,
    onSeek: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectAudio: (String) -> Unit,
    onMoveAudioClip: (String, Long) -> Unit,
    onSelectText: (String) -> Unit,
    onAddClipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    var dpPerSec by remember { mutableFloatStateOf(48f) }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val totalMs = project.totalDurationMs.coerceAtLeast(5000L)
    val contentWidthDp = ((totalMs / 1000f) * dpPerSec).dp

    LaunchedEffect(playheadMs, isPlaying) {
        if (isPlaying) {
            val targetPx = with(density) { ((playheadMs / 1000f) * dpPerSec).dp.toPx() }.roundToInt()
            scrollState.scrollTo(targetPx)
        }
    }

    LaunchedEffect(scrollState.value) {
        if (!isPlaying && scrollState.isScrollInProgress) {
            val dpVal = with(density) { scrollState.value.toDp().value }
            val ms = ((dpVal / dpPerSec) * 1000f).toLong().coerceIn(0L, project.totalDurationMs)
            onSeek(ms)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(width = 0.5.dp, color = palette.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TIMELINE • ${project.clips.size} CLIPS • ${project.audioClips.size} AUDIO",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    color = palette.textSecondary
                )
                if (project.beatMarkersMs.isNotEmpty()) {
                    StudioBadge("${project.beatMarkersMs.size} BEATS", palette.secondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { dpPerSec = (dpPerSec - 12f).coerceAtLeast(22f) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.ZoomOut, "Zoom out timeline", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { dpPerSec = (dpPerSec + 12f).coerceAtMost(110f) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.ZoomIn, "Zoom in timeline", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .background(palette.canvas)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
            ) {
                Spacer(Modifier.width(180.dp))

                Column(
                    modifier = Modifier
                        .width(contentWidthDp + 100.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // 1. Time Ruler
                    Box(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                        val seconds = (totalMs / 1000L).toInt() + 1
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val secPx = dpPerSec.dp.toPx()
                            for (s in 0..seconds) {
                                val x = s * secPx
                                drawLine(palette.outline, Offset(x, size.height - 10.dp.toPx()), Offset(x, size.height), 1.5f)
                                drawLine(palette.outlineSubtle, Offset(x + secPx / 2f, size.height - 5.dp.toPx()), Offset(x + secPx / 2f, size.height), 1f)
                            }
                            project.beatMarkersMs.forEach { beatMs ->
                                val bx = (beatMs / 1000f) * secPx
                                drawCircle(palette.secondary, radius = 4.dp.toPx(), center = Offset(bx, 10.dp.toPx()))
                            }
                        }
                        Row(modifier = Modifier.fillMaxSize()) {
                            for (s in 0..seconds) {
                                Text(
                                    text = "${s}s",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 8.sp,
                                    color = palette.textTertiary,
                                    modifier = Modifier.width(dpPerSec.dp)
                                )
                            }
                        }
                    }

                    // 2. Video Clip Filmstrip Track
                    Row(
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        project.clips.forEach { clip ->
                            val clipWidthDp = ((clip.effectiveDurationMs / 1000f) * dpPerSec).dp.coerceAtLeast(46.dp)
                            val isSelected = clip.id == selectedClipId
                            val frames = clipThumbnails[clip.id].orEmpty()

                            Box(
                                modifier = Modifier
                                    .width(clipWidthDp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.surfaceHigh)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) palette.primary else palette.outline,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onSelectClip(clip.id) }
                            ) {
                                if (frames.isNotEmpty()) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        frames.forEach { bmp ->
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.weight(1f).fillMaxHeight()
                                            )
                                        }
                                    }
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Movie, null, tint = palette.textTertiary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    val spd = if (kotlin.math.abs(clip.speed - 1f) > 0.05f) " ${"%.1f".format(clip.speed)}x" else ""
                                    Text(
                                        text = "${MediaUtils.formatShortDuration(clip.effectiveDurationMs)}$spd",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 8.sp,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                                if (isSelected) {
                                    Box(modifier = Modifier.align(Alignment.CenterStart).width(5.dp).fillMaxHeight().background(palette.primary))
                                    Box(modifier = Modifier.align(Alignment.CenterEnd).width(5.dp).fillMaxHeight().background(palette.primary))
                                }
                            }
                        }

                        Surface(
                            onClick = onAddClipClick,
                            shape = RoundedCornerShape(8.dp),
                            color = palette.primaryGlow,
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, "Add clip", tint = palette.primary, modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    // 3. Text Track
                    Box(modifier = Modifier.fillMaxWidth().height(26.dp)) {
                        if (project.textOverlays.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .width(contentWidthDp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.violet.copy(alpha = 0.10f))
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text("TEXT / CAPTIONS TRACK", fontFamily = JetBrainsMonoFamily, fontSize = 8.sp, color = palette.violet)
                            }
                        } else {
                            project.textOverlays.forEach { t ->
                                val startDp = ((t.startMs / 1000f) * dpPerSec).dp
                                val widthDp = (((t.endMs - t.startMs) / 1000f) * dpPerSec).dp.coerceAtLeast(42.dp)
                                val selected = t.id == selectedTextId
                                Row(
                                    modifier = Modifier
                                        .offset(x = startDp)
                                        .width(widthDp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.violet.copy(alpha = if (selected) 0.90f else 0.70f))
                                        .border(if (selected) 1.5.dp else 1.dp, palette.textPrimary.copy(alpha = if (selected) 0.7f else 0f), RoundedCornerShape(6.dp))
                                        .clickable { onSelectText(t.id) }
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.TextFields, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(t.text, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    // 4. Draggable Audio / Funny SFX Waveform Track
                    Box(modifier = Modifier.fillMaxWidth().height(36.dp)) {
                        if (project.audioClips.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .width(contentWidthDp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.emerald.copy(alpha = 0.10f))
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text("AUDIO / FUNNY SFX TRACK (DRAG TO SYNC)", fontFamily = JetBrainsMonoFamily, fontSize = 8.sp, color = palette.emerald)
                            }
                        } else {
                            project.audioClips.forEach { audio ->
                                val startDp = ((audio.startOnTimelineMs / 1000f) * dpPerSec).dp
                                val widthDp = ((audio.effectiveDurationMs / 1000f) * dpPerSec).dp.coerceAtLeast(56.dp)
                                val selected = audio.id == selectedAudioId
                                val accent = when {
                                    audio.isVoiceover -> palette.secondary
                                    audio.isSfx -> palette.pink
                                    else -> palette.emerald
                                }
                                val bars = audioWaveforms[audio.id].orEmpty()
                                val pxPerMs = with(density) { dpPerSec.dp.toPx() } / 1000f

                                Box(
                                    modifier = Modifier
                                        .offset(x = startDp)
                                        .width(widthDp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(accent.copy(alpha = if (selected) 0.28f else 0.16f))
                                        .border(if (selected) 2.dp else 1.dp, accent, RoundedCornerShape(7.dp))
                                        .clickable { onSelectAudio(audio.id) }
                                        .pointerInput(audio.id, dpPerSec) {
                                            detectHorizontalDragGestures { change, dragAmount ->
                                                change.consume()
                                                onSelectAudio(audio.id)
                                                val deltaMs = (dragAmount / pxPerMs).toLong()
                                                onMoveAudioClip(audio.id, (audio.startOnTimelineMs + deltaMs).coerceAtLeast(0L))
                                            }
                                        }
                                ) {
                                    if (bars.isNotEmpty()) {
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 4.dp, vertical = 5.dp)
                                        ) {
                                            val step = size.width / bars.size.coerceAtLeast(1)
                                            bars.forEachIndexed { idx, amp ->
                                                val bh = (size.height * amp).coerceAtLeast(2f)
                                                drawRoundRect(
                                                    color = accent.copy(alpha = 0.72f),
                                                    topLeft = Offset(idx * step, (size.height - bh) / 2f),
                                                    size = Size((step * 0.56f).coerceAtLeast(2f), bh),
                                                    cornerRadius = CornerRadius(2f, 2f)
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(horizontal = 5.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.GraphicEq, null, tint = palette.textPrimary, modifier = Modifier.size(10.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(audio.name, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.width(220.dp))
            }

            // Fixed Playhead Line
            Box(modifier = Modifier.offset(x = 180.dp).fillMaxHeight().width(2.dp).background(palette.primary))
            Box(modifier = Modifier.offset(x = 175.dp, y = 0.dp).size(12.dp).clip(CircleShape).background(palette.primary))
        }
    }
}
