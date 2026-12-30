package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import com.example.data.model.ClipType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.abs

data class MediaInfo(
    val uri: String,
    val displayName: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val type: ClipType
)

data class DeviceCapabilities(
    val supports4kExport: Boolean,
    val supports2kExport: Boolean,
    val supports60Fps: Boolean,
    val supportsAvcEncoder: Boolean,
    val supportsHevcEncoder: Boolean,
    val maxEncoderSizeLabel: String
)

object MediaUtils {

    private fun ensureMediaDir(context: Context): File {
        return File(context.filesDir, "media").apply { mkdirs() }
    }

    /**
     * Copies a picked media URI into app-private storage so edits survive restarts
     * even when Photo Picker temporary read grants expire.
     */
    suspend fun importUriLocally(context: Context, sourceUri: Uri, preferredExt: String? = null): File =
        withContext(Dispatchers.IO) {
            val mime = context.contentResolver.getType(sourceUri)
            val ext = preferredExt
                ?: MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
                ?: "bin"
            val outFile = File(ensureMediaDir(context), "asset_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } ?: error("Unable to open selected media stream")
            outFile
        }

    fun getDisplayName(context: Context, uri: Uri, fallback: String): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
    }

    suspend fun inspectAndImportMedia(
        context: Context,
        sourceUri: Uri,
        isVideo: Boolean
    ): MediaInfo = withContext(Dispatchers.IO) {
        val originalName = getDisplayName(
            context,
            sourceUri,
            if (isVideo) "Video_${System.currentTimeMillis() % 10000}.mp4" else "Photo_${System.currentTimeMillis() % 10000}.jpg"
        )
        val localFile = importUriLocally(
            context = context,
            sourceUri = sourceUri,
            preferredExt = if (isVideo) "mp4" else "jpg"
        )
        val localUriStr = Uri.fromFile(localFile).toString()

        if (isVideo) {
            val retriever = MediaMetadataRetriever()
            var duration = 5000L
            var width = 1080
            var height = 1920
            try {
                retriever.setDataSource(localFile.absolutePath)
                duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(500L) ?: 5000L
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 1080
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 1920
                val rot = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                if (rot == 90 || rot == 270) {
                    width = h
                    height = w
                } else {
                    width = w
                    height = h
                }
            } catch (_: Exception) {
                // Keep defaults
            } finally {
                runCatching { retriever.release() }
            }
            MediaInfo(localUriStr, originalName, duration, width, height, ClipType.VIDEO)
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(localFile.absolutePath, bounds)
            val width = bounds.outWidth.takeIf { it > 0 } ?: 1080
            val height = bounds.outHeight.takeIf { it > 0 } ?: 1080
            MediaInfo(localUriStr, originalName, 4000L, width, height, ClipType.IMAGE)
        }
    }

    suspend fun inspectAndImportAudio(context: Context, sourceUri: Uri): Triple<String, String, Long> =
        withContext(Dispatchers.IO) {
            val name = getDisplayName(context, sourceUri, "Audio_${System.currentTimeMillis() % 10000}.m4a")
            val localFile = importUriLocally(context, sourceUri, "m4a")
            val retriever = MediaMetadataRetriever()
            var duration = 10000L
            try {
                retriever.setDataSource(localFile.absolutePath)
                duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(500L) ?: 10000L
            } catch (_: Exception) {
            } finally {
                runCatching { retriever.release() }
            }
            Triple(Uri.fromFile(localFile).toString(), name, duration)
        }

    /**
     * Extracts real frame Bitmap at a specific millisecond timestamp from a video or image URI.
     */
    suspend fun extractFrame(
        context: Context,
        uriString: String,
        timeMs: Long,
        isVideo: Boolean,
        maxDim: Int = 640
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (uriString.startsWith("res://")) {
            val resId = uriString.removePrefix("res://").toIntOrNull() ?: return@withContext null
            return@withContext decodeScaledResource(context, resId, maxDim)
        }
        val uri = uriString.toUri()
        if (!isVideo) {
            return@withContext runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = if (uri.scheme == "file" && uri.path != null) {
                        ImageDecoder.createSource(File(uri.path!!))
                    } else {
                        ImageDecoder.createSource(context.contentResolver, uri)
                    }
                    ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val ratio = maxDim.toFloat() / maxOf(info.size.width, info.size.height).coerceAtLeast(1)
                        if (ratio < 1f) {
                            decoder.setTargetSize(
                                (info.size.width * ratio).toInt().coerceAtLeast(1),
                                (info.size.height * ratio).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                } else {
                    BitmapFactory.decodeFile(uri.path)
                }
            }.getOrNull()
        }

        val retriever = MediaMetadataRetriever()
        try {
            if (uri.scheme == "file" && uri.path != null) {
                retriever.setDataSource(uri.path)
            } else {
                retriever.setDataSource(context, uri)
            }
            val raw = retriever.getFrameAtTime(timeMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
                ?: return@withContext null
            scaleDown(raw, maxDim)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun extractThumbnailStrip(
        context: Context,
        uriString: String,
        isVideo: Boolean,
        trimStartMs: Long,
        trimEndMs: Long,
        count: Int = 6
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        if (!isVideo) {
            val bmp = extractFrame(context, uriString, 0L, false, maxDim = 180) ?: return@withContext emptyList()
            return@withContext List(count) { bmp }
        }
        val results = mutableListOf<Bitmap>()
        val retriever = MediaMetadataRetriever()
        try {
            val uri = uriString.toUri()
            if (uri.scheme == "file" && uri.path != null) {
                retriever.setDataSource(uri.path)
            } else {
                retriever.setDataSource(context, uri)
            }
            val span = (trimEndMs - trimStartMs).coerceAtLeast(500L)
            for (i in 0 until count) {
                val ts = trimStartMs + (span * i) / count.coerceAtLeast(1)
                val frame = retriever.getFrameAtTime(ts * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (frame != null) {
                    results.add(scaleDown(frame, 160))
                }
            }
        } catch (_: Exception) {
        } finally {
            runCatching { retriever.release() }
        }
        results
    }

    /**
     * Generates normalized waveform bar heights (0.1f..1.0f) from real audio samples via MediaExtractor.
     */
    suspend fun extractWaveform(uriString: String, barCount: Int = 48): List<Float> =
        withContext(Dispatchers.IO) {
            val path = uriString.toUri().path ?: return@withContext defaultWaveform(barCount)
            if (!File(path).exists()) return@withContext defaultWaveform(barCount)
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(path)
                var audioTrack = -1
                for (i in 0 until extractor.trackCount) {
                    val mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME) ?: ""
                    if (mime.startsWith("audio/")) {
                        audioTrack = i
                        break
                    }
                }
                if (audioTrack < 0) return@withContext defaultWaveform(barCount)
                extractor.selectTrack(audioTrack)
                val buf = java.nio.ByteBuffer.allocate(32 * 1024)
                val peaks = FloatArray(barCount)
                var sampleIdx = 0
                val totalReads = 400
                var readCount = 0
                while (readCount < totalReads) {
                    val size = extractor.readSampleData(buf, 0)
                    if (size < 0) break
                    var sum = 0f
                    val step = (size / 64).coerceAtLeast(2)
                    var p = 0
                    while (p + 1 < size) {
                        val s = ((buf.get(p + 1).toInt() shl 8) or (buf.get(p).toInt() and 0xFF)).toShort()
                        sum += abs(s.toInt()) / 32768f
                        p += step
                    }
                    val bucket = (sampleIdx % barCount)
                    val valNorm = (sum / (size / step).coerceAtLeast(1) * 4.5f).coerceIn(0.12f, 1.0f)
                    if (valNorm > peaks[bucket]) peaks[bucket] = valNorm
                    extractor.advance()
                    sampleIdx++
                    readCount++
                }
                val maxVal = peaks.maxOrNull()?.takeIf { it > 0.05f } ?: 1f
                peaks.map { (it / maxVal).coerceIn(0.14f, 1.0f) }
            } catch (_: Exception) {
                defaultWaveform(barCount)
            } finally {
                runCatching { extractor.release() }
            }
        }

    private fun defaultWaveform(barCount: Int): List<Float> =
        List(barCount) { i ->
            val v = kotlin.math.sin(i * 0.45) * 0.3 + kotlin.math.cos(i * 1.1) * 0.25 + 0.55
            v.toFloat().coerceIn(0.15f, 0.95f)
        }

    private fun decodeScaledResource(context: Context, resId: Int, maxDim: Int): Bitmap? {
        return runCatching {
            val raw = BitmapFactory.decodeResource(context.resources, resId) ?: return null
            scaleDown(raw, maxDim)
        }.getOrNull()
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    /**
     * Queries real MediaCodec hardware/software encoder capabilities so the Export screen
     * never lies about 4K or 60fps support.
     */
    fun detectDeviceCapabilities(): DeviceCapabilities {
        val codecs = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
        var avc = false
        var hevc = false
        var maxW = 1920
        var maxH = 1080
        var fps60 = false
        for (info in codecs) {
            if (!info.isEncoder) continue
            for (type in info.supportedTypes) {
                if (type.equals("video/avc", ignoreCase = true)) {
                    avc = true
                    runCatching {
                        val caps = info.getCapabilitiesForType(type).videoCapabilities
                        if (caps != null) {
                            maxW = maxOf(maxW, caps.supportedWidths.upper)
                            maxH = maxOf(maxH, caps.supportedHeights.upper)
                            if (caps.areSizeAndRateSupported(1920, 1080, 60.0)) fps60 = true
                        }
                    }
                } else if (type.equals("video/hevc", ignoreCase = true)) {
                    hevc = true
                }
            }
        }
        val supports4k = maxW >= 3840 || maxH >= 2160
        val supports2k = maxW >= 2560 || maxH >= 1440
        return DeviceCapabilities(
            supports4kExport = supports4k,
            supports2kExport = supports2k,
            supports60Fps = fps60,
            supportsAvcEncoder = avc,
            supportsHevcEncoder = hevc,
            maxEncoderSizeLabel = "${maxW}×${maxH}"
        )
    }

    fun formatTimecode(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        val centiseconds = (clamped % 1000L) / 10L
        return "%02d:%02d.%02d".format(minutes, seconds, centiseconds)
    }

    fun formatShortDuration(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%d:%02d".format(minutes, seconds)
    }

    fun getDirectorySizeMb(dir: File): Float {
        if (!dir.exists()) return 0f
        var bytes = 0L
        dir.walkTopDown().filter { it.isFile }.forEach { bytes += it.length() }
        return bytes / (1024f * 1024f)
    }
}
