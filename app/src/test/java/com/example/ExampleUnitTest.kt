package com.example

import com.example.data.model.BUILTIN_SFX
import com.example.data.model.ClipType
import com.example.data.model.ColorGrade
import com.example.data.model.ColorPreset
import com.example.data.model.EnhanceConfig
import com.example.data.model.MediaClip
import com.example.data.model.VideoProject
import com.example.engine.ColorGradeEngine
import com.example.engine.MediaUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun clipEffectiveDuration_accountsForTrimAndSpeed() {
        val clip = MediaClip(
            uri = "file:///sample.mp4",
            displayName = "Clip",
            type = ClipType.VIDEO,
            sourceDurationMs = 10_000L,
            trimStartMs = 2_000L,
            trimEndMs = 8_000L,
            speed = 2.0f
        )
        assertEquals(6_000L, clip.trimmedSourceDurationMs)
        assertEquals(3_000L, clip.effectiveDurationMs)
    }

    @Test
    fun projectClipAt_mapsGlobalPlayheadAcrossMultiClipTimeline() {
        val clip1 = MediaClip(id = "c1", uri = "file:///1.mp4", displayName = "1", sourceDurationMs = 4000L, trimEndMs = 4000L)
        val clip2 = MediaClip(id = "c2", uri = "file:///2.mp4", displayName = "2", sourceDurationMs = 5000L, trimEndMs = 5000L)
        val project = VideoProject(clips = listOf(clip1, clip2))

        assertEquals(9000L, project.totalDurationMs)
        val first = project.clipAt(1500L)
        assertNotNull(first)
        assertEquals("c1", first!!.first.id)
        assertEquals(1500L, first.second)

        val second = project.clipAt(5200L)
        assertNotNull(second)
        assertEquals("c2", second!!.first.id)
        assertEquals(1200L, second.second)
    }

    @Test
    fun colorGradeEngine_autoNaturalEnhancePreservesSkinToneAndProducesGlMatrix() {
        val enhanced = ColorGradeEngine.autoNaturalEnhance(ColorGrade())
        assertTrue(enhanced.naturalSkinTone)
        assertTrue(enhanced.shadows > 0f)
        assertTrue(enhanced.exposure > 0f)

        val gl = ColorGradeEngine.toOpenGl4x4Matrix(enhanced, EnhanceConfig(enabled = true, lowLightLift = 0.4f))
        assertEquals(16, gl.size)
        assertTrue(gl.all { it.isFinite() })
    }

    @Test
    fun timecodeFormatting_isPrecise() {
        assertEquals("00:05.50", MediaUtils.formatTimecode(5_500L))
        assertEquals("01:02.09", MediaUtils.formatTimecode(62_090L))
        assertEquals("1:05", MediaUtils.formatShortDuration(65_000L))
    }

    @Test
    fun colorGradePresetIntensity_scalesMatrixAndDefaultState() {
        val full = ColorPreset.HOLLYWOOD_MOVIE.grade.copy(presetIntensity = 1.0f)
        val half = full.copy(presetIntensity = 0.5f)
        val zero = full.copy(presetIntensity = 0.0f)

        assertFalse(full.isDefault())
        assertTrue(zero.isDefault())
        assertEquals(full.contrast * 0.5f, half.scaled().contrast, 0.0001f)
        assertEquals(full.temperature * 0.5f, half.scaled().temperature, 0.0001f)
        assertEquals(0f, zero.scaled().contrast, 0.0001f)

        val neutralGl = ColorGradeEngine.toOpenGl4x4Matrix(zero, EnhanceConfig(enabled = false))
        assertEquals(1f, neutralGl[0], 0.001f)
        assertEquals(1f, neutralGl[5], 0.001f)
        assertEquals(1f, neutralGl[10], 0.001f)
    }

    @Test
    fun colorPresetCatalog_containsAll14RequestedPresets() {
        val presets = ColorPreset.entries
        assertEquals(14, presets.size)
        assertEquals(14, presets.map { it.label }.toSet().size)
        assertTrue(presets.contains(ColorPreset.CINEMATIC))
        assertTrue(presets.contains(ColorPreset.HOLLYWOOD_MOVIE))
        assertTrue(presets.contains(ColorPreset.NATURAL_CORRECTION))
        assertTrue(presets.contains(ColorPreset.WARM_CINEMATIC))
        assertTrue(presets.contains(ColorPreset.COOL_CINEMATIC))
        assertTrue(presets.contains(ColorPreset.GOLDEN_HOUR))
        assertTrue(presets.contains(ColorPreset.VINTAGE_FILM))
        assertTrue(presets.contains(ColorPreset.MOODY_DARK))
        assertTrue(presets.contains(ColorPreset.BRIGHT_VIBRANT))
        assertTrue(presets.contains(ColorPreset.DREAMY_SOFT))
        assertTrue(presets.contains(ColorPreset.PORTRAIT_ENHANCE))
        assertTrue(presets.contains(ColorPreset.PRO_HDR))
        assertTrue(presets.contains(ColorPreset.NOIR_BW))
        assertTrue(presets.contains(ColorPreset.ORIGINAL))
    }

    @Test
    fun builtinSfxCatalog_has28UniqueEntriesAcrossAllCategories() {
        assertEquals(28, BUILTIN_SFX.size)
        assertEquals(28, BUILTIN_SFX.map { it.id }.toSet().size)
        val categories = BUILTIN_SFX.groupBy { it.category }.mapValues { it.value.size }
        assertEquals(10, categories["Funny Comedy"])
        assertEquals(8, categories["Reactions"])
        assertEquals(6, categories["Meme"])
        assertEquals(4, categories["Transitions"])
        assertTrue(BUILTIN_SFX.all { it.durationMs > 0L && it.name.isNotBlank() })
    }
}
