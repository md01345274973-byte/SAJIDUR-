package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.example.R
import com.example.data.model.BackgroundConfig
import com.example.data.model.BackgroundMode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Real on-device AI Background Editor engine powered by:
 * 1. Google ML Kit Selfie Segmentation (neural subject mask, offline, zero API key)
 * 2. Real pixel-level Chroma Key (Green Screen / Blue Screen) with tolerance & feathering
 * 3. Fast box-blur portrait background & custom backdrop compositing with scale/offset
 */
class AiSegmentationEngine(private val context: Context) {

    private val segmenter by lazy {
        val options = SelfieSegmenterOptions.Builder()
            .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
            .build()
        Segmentation.getClient(options)
    }

    suspend fun processBackground(
        foreground: Bitmap,
        config: BackgroundConfig
    ): Result<Bitmap> = withContext(Dispatchers.Default) {
        runCatching {
            if (config.mode == BackgroundMode.NONE) return@runCatching foreground

            val w = foreground.width
            val h = foreground.height
            val safeFg = if (foreground.config == Bitmap.Config.ARGB_8888) {
                foreground
            } else {
                foreground.copy(Bitmap.Config.ARGB_8888, false)
            }

            // Build alpha confidence mask (0f..1f per pixel)
            val mask: FloatArray = when (config.mode) {
                BackgroundMode.CHROMA_GREEN -> buildChromaMask(safeFg, isGreen = true, config.chromaTolerance, config.chromaFeather)
                BackgroundMode.CHROMA_BLUE -> buildChromaMask(safeFg, isGreen = false, config.chromaTolerance, config.chromaFeather)
                else -> runMlKitSegmentationMask(safeFg)
            }

            // Build destination background bitmap
            val backgroundBitmap = when (config.mode) {
                BackgroundMode.BLUR -> fastBoxBlur(safeFg, (config.blurRadius.toInt() / 2).coerceIn(3, 18))
                BackgroundMode.SOLID_COLOR -> {
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                        eraseColor(config.solidColorHex.toInt())
                    }
                }
                BackgroundMode.IMAGE_PRESET -> {
                    val resId = when (config.presetBackdropKey) {
                        "neon" -> R.drawable.img_template_neon
                        "golden" -> R.drawable.img_template_golden
                        else -> R.drawable.img_template_cinematic
                    }
                    val bgRaw = MediaUtils.extractFrame(context, "res://$resId", 0L, false, maxDim = max(w, h))
                    bgRaw ?: createStudioGradient(w, h)
                }
                BackgroundMode.CUSTOM_IMAGE -> {
                    val customUri = config.customBgUri
                    val bgRaw = if (!customUri.isNullOrBlank()) {
                        MediaUtils.extractFrame(context, customUri, 0L, false, maxDim = max(w, h))
                    } else null
                    bgRaw ?: createStudioGradient(w, h)
                }
                BackgroundMode.AI_REMOVE -> {
                    // Subtle transparent studio dark checkerboard so cutout separation is crystal clear
                    createTransparencyChecker(w, h)
                }
                BackgroundMode.CHROMA_GREEN, BackgroundMode.CHROMA_BLUE -> {
                    val bgRaw = if (!config.customBgUri.isNullOrBlank()) {
                        MediaUtils.extractFrame(context, config.customBgUri, 0L, false, maxDim = max(w, h))
                    } else {
                        val resId = when (config.presetBackdropKey) {
                            "neon" -> R.drawable.img_template_neon
                            "golden" -> R.drawable.img_template_golden
                            else -> R.drawable.img_template_cinematic
                        }
                        MediaUtils.extractFrame(context, "res://$resId", 0L, false, maxDim = max(w, h))
                    }
                    bgRaw ?: createStudioGradient(w, h)
                }
                BackgroundMode.NONE -> safeFg
            }

            // Composite background with user scale & position offset
            val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(result)
            drawCenteredScaled(canvas, backgroundBitmap, w, h, config.bgScale, config.bgOffsetX, config.bgOffsetY)

            // Read pixels and alpha-blend subject cleanly over background
            val fgPixels = IntArray(w * h)
            val bgPixels = IntArray(w * h)
            safeFg.getPixels(fgPixels, 0, w, 0, 0, w, h)
            result.getPixels(bgPixels, 0, w, 0, 0, w, h)

            val outPixels = IntArray(w * h)
            for (i in 0 until w * h) {
                val a = mask[i].coerceIn(0f, 1f)
                if (a >= 0.99f) {
                    outPixels[i] = fgPixels[i]
                } else if (a <= 0.01f) {
                    outPixels[i] = bgPixels[i]
                } else {
                    val fgP = fgPixels[i]
                    val bgP = bgPixels[i]
                    val inv = 1f - a
                    val r = ((Color.red(fgP) * a) + (Color.red(bgP) * inv)).toInt().coerceIn(0, 255)
                    val g = ((Color.green(fgP) * a) + (Color.green(bgP) * inv)).toInt().coerceIn(0, 255)
                    val b = ((Color.blue(fgP) * a) + (Color.blue(bgP) * inv)).toInt().coerceIn(0, 255)
                    outPixels[i] = Color.argb(255, r, g, b)
                }
            }
            result.setPixels(outPixels, 0, w, 0, 0, w, h)
            result
        }
    }

    private suspend fun runMlKitSegmentationMask(bitmap: Bitmap): FloatArray {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val maskResult = suspendCancellableCoroutine { cont ->
            segmenter.process(inputImage)
                .addOnSuccessListener { segmentationMask ->
                    if (cont.isActive) cont.resume(segmentationMask)
                }
                .addOnFailureListener { exc ->
                    if (cont.isActive) cont.resumeWithException(exc)
                }
        }
        val buffer = maskResult.buffer
        buffer.rewind()
        val mw = maskResult.width
        val mh = maskResult.height
        val rawMask = FloatArray(mw * mh)
        for (i in 0 until mw * mh) {
            rawMask[i] = if (buffer.remaining() >= 4) buffer.float else 1f
        }
        val bw = bitmap.width
        val bh = bitmap.height
        if (mw == bw && mh == bh) return rawMask

        // Bilinear resample mask to exact bitmap size
        val out = FloatArray(bw * bh)
        for (y in 0 until bh) {
            val sy = (y.toFloat() / bh) * (mh - 1)
            val y0 = sy.toInt().coerceIn(0, mh - 1)
            val y1 = (y0 + 1).coerceIn(0, mh - 1)
            val dy = sy - y0
            for (x in 0 until bw) {
                val sx = (x.toFloat() / bw) * (mw - 1)
                val x0 = sx.toInt().coerceIn(0, mw - 1)
                val x1 = (x0 + 1).coerceIn(0, mw - 1)
                val dx = sx - x0
                val v00 = rawMask[y0 * mw + x0]
                val v10 = rawMask[y0 * mw + x1]
                val v01 = rawMask[y1 * mw + x0]
                val v11 = rawMask[y1 * mw + x1]
                val top = v00 + (v10 - v00) * dx
                val bot = v01 + (v11 - v01) * dx
                out[y * bw + x] = top + (bot - top) * dy
            }
        }
        return out
    }

    /**
     * Real RGB chroma-distance keying for Green Screen and Blue Screen footage.
     */
    private fun buildChromaMask(
        bitmap: Bitmap,
        isGreen: Boolean,
        tolerance: Float,
        feather: Float
    ): FloatArray {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val mask = FloatArray(w * h)
        val targetR = 0f
        val targetG = if (isGreen) 1f else 0.1f
        val targetB = if (isGreen) 0.1f else 1f
        val tol = tolerance.coerceIn(0.08f, 0.85f)
        val feath = feather.coerceIn(0.02f, 0.45f)

        for (i in pixels.indices) {
            val c = pixels[i]
            val r = Color.red(c) / 255f
            val g = Color.green(c) / 255f
            val b = Color.blue(c) / 255f

            val dominantMatch = if (isGreen) {
                g - max(r, b)
            } else {
                b - max(r, g)
            }
            val dist = sqrt(
                (r - targetR) * (r - targetR) +
                    (g - targetG) * (g - targetG) +
                    (b - targetB) * (b - targetB)
            ) / 1.732f

            val isKeyCandidate = dominantMatch > 0.08f
            val alpha = when {
                !isKeyCandidate -> 1f
                dist < tol - feath -> 0f
                dist > tol + feath -> 1f
                else -> ((dist - (tol - feath)) / (2f * feath)).coerceIn(0f, 1f)
            }
            mask[i] = alpha
        }
        return mask
    }

    private fun drawCenteredScaled(
        canvas: Canvas,
        bg: Bitmap,
        targetW: Int,
        targetH: Int,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ) {
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        val bgAspect = bg.width.toFloat() / bg.height.coerceAtLeast(1)
        val tgtAspect = targetW.toFloat() / targetH.coerceAtLeast(1)
        val drawW: Float
        val drawH: Float
        if (bgAspect > tgtAspect) {
            drawH = targetH * scale.coerceIn(0.8f, 2.5f)
            drawW = drawH * bgAspect
        } else {
            drawW = targetW * scale.coerceIn(0.8f, 2.5f)
            drawH = drawW / bgAspect
        }
        val left = (targetW - drawW) / 2f + offsetX * targetW * 0.4f
        val top = (targetH - drawH) / 2f + offsetY * targetH * 0.4f
        canvas.drawBitmap(bg, Rect(0, 0, bg.width, bg.height), RectF(left, top, left + drawW, top + drawH), paint)
    }

    private fun fastBoxBlur(src: Bitmap, radius: Int): Bitmap {
        val downscale = 4
        val sw = (src.width / downscale).coerceAtLeast(16)
        val sh = (src.height / downscale).coerceAtLeast(16)
        val small = Bitmap.createScaledBitmap(src, sw, sh, true)
        val r = (radius / 2).coerceIn(1, 8)
        val pix = IntArray(sw * sh)
        small.getPixels(pix, 0, sw, 0, 0, sw, sh)
        val temp = IntArray(sw * sh)

        // Horizontal pass
        for (y in 0 until sh) {
            for (x in 0 until sw) {
                var sr = 0; var sg = 0; var sb = 0; var count = 0
                val start = max(0, x - r)
                val end = min(sw - 1, x + r)
                for (kx in start..end) {
                    val p = pix[y * sw + kx]
                    sr += Color.red(p); sg += Color.green(p); sb += Color.blue(p); count++
                }
                temp[y * sw + x] = Color.argb(255, sr / count, sg / count, sb / count)
            }
        }
        // Vertical pass
        for (x in 0 until sw) {
            for (y in 0 until sh) {
                var sr = 0; var sg = 0; var sb = 0; var count = 0
                val start = max(0, y - r)
                val end = min(sh - 1, y + r)
                for (ky in start..end) {
                    val p = temp[ky * sw + x]
                    sr += Color.red(p); sg += Color.green(p); sb += Color.blue(p); count++
                }
                pix[y * sw + x] = Color.argb(255, sr / count, sg / count, sb / count)
            }
        }
        val blurredSmall = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
        blurredSmall.setPixels(pix, 0, sw, 0, 0, sw, sh)
        return Bitmap.createScaledBitmap(blurredSmall, src.width, src.height, true)
    }

    private fun createStudioGradient(w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF091525.toInt(), 0xFF102A43.toInt(), 0xFF0B0E17.toInt()),
                null,
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        return bmp
    }

    private fun createTransparencyChecker(w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cell = max(16, w / 22)
        val light = Paint().apply { color = 0xFF232B3B.toInt() }
        val dark = Paint().apply { color = 0xFF131822.toInt() }
        var y = 0
        var row = 0
        while (y < h) {
            var x = 0
            var col = 0
            while (x < w) {
                canvas.drawRect(
                    x.toFloat(), y.toFloat(),
                    (x + cell).toFloat(), (y + cell).toFloat(),
                    if ((row + col) % 2 == 0) light else dark
                )
                x += cell; col++
            }
            y += cell; row++
        }
        return bmp
    }

    fun close() {
        runCatching { segmenter.close() }
    }
}
