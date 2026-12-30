package com.example.engine

import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import com.example.data.model.ColorGrade
import com.example.data.model.EnhanceConfig
import kotlin.math.pow

/**
 * Pure Kotlin 4x5 color grading math driving BOTH real-time Compose preview AND
 * Media3 Transformer OpenGL export via RgbMatrix (zero framework stub issues, fast, allocation-light).
 */
object ColorGradeEngine {

    /**
     * Multiplies two Android-style 4x5 row-major color matrices: result = post * pre.
     */
    private fun postConcat(pre: FloatArray, post: FloatArray): FloatArray {
        val out = FloatArray(20)
        for (r in 0 until 4) {
            val ro = r * 5
            for (c in 0 until 4) {
                out[ro + c] =
                    post[ro + 0] * pre[0 + c] +
                    post[ro + 1] * pre[5 + c] +
                    post[ro + 2] * pre[10 + c] +
                    post[ro + 3] * pre[15 + c]
            }
            out[ro + 4] =
                post[ro + 0] * pre[4] +
                post[ro + 1] * pre[9] +
                post[ro + 2] * pre[14] +
                post[ro + 3] * pre[19] +
                post[ro + 4]
        }
        return out
    }

    private fun identityMatrix(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    private fun saturationMatrix(sat: Float): FloatArray {
        val invSat = 1f - sat
        val r = 0.213f * invSat
        val g = 0.715f * invSat
        val b = 0.072f * invSat
        return floatArrayOf(
            r + sat, g, b, 0f, 0f,
            r, g + sat, b, 0f, 0f,
            r, g, b + sat, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    /**
     * Builds an Android 4x5 ColorMatrix array combining color grading controls,
     * natural skin-tone protection, and AI low-light enhancement lift.
     */
    fun buildColorMatrixArray(
        grade: ColorGrade,
        enhance: EnhanceConfig = EnhanceConfig()
    ): FloatArray {
        val eff = grade.scaled()
        var m = identityMatrix()

        // 1. Exposure + Brightness + AI Low-Light Lift (gentle lift when skin-tone guard is on)
        val lowLightBoost = if (enhance.enabled) enhance.lowLightLift * 0.24f else 0f
        val skinFactor = if (eff.naturalSkinTone) 0.72f else 1.0f
        val effectiveExposure = (eff.exposure * 0.45f) + lowLightBoost
        val gain = 2f.pow(effectiveExposure)
        val brightnessOffset = (eff.brightness * 65f) +
            (eff.shadows * 38f) +
            (lowLightBoost * 58f) +
            (eff.highlights * 18f)

        m = postConcat(
            m,
            floatArrayOf(
                gain, 0f, 0f, 0f, brightnessOffset,
                0f, gain, 0f, 0f, brightnessOffset,
                0f, 0f, gain, 0f, brightnessOffset,
                0f, 0f, 0f, 1f, 0f
            )
        )

        // 2. Contrast + Clarity + AI Sharpening perceived micro-contrast
        val clarityBoost = eff.clarity * 0.20f + (if (enhance.enabled) enhance.sharpen * 0.14f else 0f)
        val contrastScale = (1f + eff.contrast * 0.72f + clarityBoost).coerceIn(0.3f, 2.2f)
        val shadowLift = (1f - contrastScale) * 128f + (eff.shadows * 14f) - (eff.highlights * 10f)
        m = postConcat(
            m,
            floatArrayOf(
                contrastScale, 0f, 0f, 0f, shadowLift,
                0f, contrastScale, 0f, 0f, shadowLift,
                0f, 0f, contrastScale, 0f, shadowLift,
                0f, 0f, 0f, 1f, 0f
            )
        )

        // 3. Temperature & Tint (clamped softly under Natural Skin-Tone Preservation so faces never look orange/green)
        val tempStrength = eff.temperature * 30f * skinFactor
        val tintStrength = eff.tint * 24f * skinFactor
        m = postConcat(
            m,
            floatArrayOf(
                1f + eff.temperature * 0.06f * skinFactor, 0f, 0f, 0f, tempStrength + tintStrength * 0.4f,
                0f, 1f - eff.tint * 0.03f * skinFactor, 0f, 0f, -tintStrength * 0.6f,
                0f, 0f, 1f - eff.temperature * 0.06f * skinFactor, 0f, -tempStrength + tintStrength * 0.35f,
                0f, 0f, 0f, 1f, 0f
            )
        )

        // 4. Saturation + Vibrance (skin-tone guard moderates saturation boost to keep complexions natural)
        val effectiveSat = (1f + eff.saturation + (eff.vibrance * 0.48f * skinFactor)).coerceIn(0f, 2.4f)
        m = postConcat(m, saturationMatrix(effectiveSat))

        // 5. Mild denoise warmth softening if AI Noise Reduction is active
        if (enhance.enabled && enhance.noiseReduction > 0.05f) {
            val lift = enhance.noiseReduction * 5f
            m = postConcat(
                m,
                floatArrayOf(
                    1f, 0f, 0f, 0f, lift,
                    0f, 1f, 0f, 0f, lift,
                    0f, 0f, 1f, 0f, lift,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }

        return m
    }

    fun toComposeColorMatrix(
        grade: ColorGrade,
        enhance: EnhanceConfig = EnhanceConfig()
    ): ComposeColorMatrix {
        return ComposeColorMatrix(buildColorMatrixArray(grade, enhance))
    }

    /**
     * Converts Android 4x5 row-major matrix to 4x4 column-major OpenGL matrix
     * required by Media3's RgbMatrix effect.
     */
    fun toOpenGl4x4Matrix(
        grade: ColorGrade,
        enhance: EnhanceConfig = EnhanceConfig()
    ): FloatArray {
        val m = buildColorMatrixArray(grade, enhance)
        return floatArrayOf(
            m[0], m[5], m[10], 0f,
            m[1], m[6], m[11], 0f,
            m[2], m[7], m[12], 0f,
            m[4] / 255f, m[9] / 255f, m[14] / 255f, 1f
        )
    }

    /**
     * Generates a balanced, natural skin-tone safe automatic enhancement grade.
     */
    fun autoNaturalEnhance(current: ColorGrade): ColorGrade {
        return current.copy(
            brightness = 0.09f,
            exposure = 0.24f,
            contrast = 0.12f,
            saturation = 0.06f,
            vibrance = 0.18f,
            temperature = 0.04f,
            tint = 0.0f,
            highlights = -0.14f,
            shadows = 0.36f,
            sharpness = 0.20f,
            clarity = 0.16f,
            naturalSkinTone = true,
            presetName = "Auto Natural"
        )
    }
}
