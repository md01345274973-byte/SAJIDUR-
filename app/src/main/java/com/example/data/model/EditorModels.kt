package com.example.data.model

import java.util.UUID

enum class AspectRatioOption(val label: String, val ratio: Float, val widthWeight: Int, val heightWeight: Int) {
    RATIO_9_16("9:16", 9f / 16f, 9, 16),
    RATIO_16_9("16:9", 16f / 9f, 16, 9),
    RATIO_1_1("1:1", 1f, 1, 1),
    RATIO_4_5("4:5", 4f / 5f, 4, 5),
    RATIO_21_9("21:9", 21f / 9f, 21, 9)
}

enum class ClipType { VIDEO, IMAGE }

enum class TransitionType(val label: String) {
    NONE("None"),
    FADE("Fade"),
    ZOOM_IN("Zoom In"),
    ZOOM_OUT("Zoom Out"),
    SLIDE_LEFT("Whip Slide"),
    FLASH("Camera Flash"),
    DISSOLVE("Soft Dissolve")
}

enum class VfxType(val label: String, val category: String, val description: String) {
    NONE("None", "Core", "Original clean frame"),
    CINEMATIC("Cinematic", "Film", "Anamorphic letterbox & moody rim"),
    GLOW("Dream Glow", "Light", "Soft specular bloom & halation"),
    MOTION_BLUR("Motion Blur", "Lens", "Directional velocity streak overlay"),
    LIGHT_LEAK("Light Leak", "Light", "Warm amber & crimson film edge flare"),
    GLITCH("Glitch", "Retro", "Digital slice & sync displacement"),
    VINTAGE_FILM("Vintage 8mm", "Film", "Warm sepia vignette & projector flicker"),
    RGB_SPLIT("RGB Split", "Retro", "Chromatic red-cyan edge fringing"),
    VHS("VHS Tape", "Retro", "Scanlines, tracking bar & analog noise"),
    NEON("Neon Edge", "Glow", "Electric cyan & magenta rim radiance"),
    LENS_FLARE("Lens Flare", "Light", "Sweeping anamorphic horizontal streak"),
    FILM_GRAIN("Film Grain", "Film", "Organic 35mm cinema silver halide grain")
}

enum class ColorPreset(
    val label: String,
    val subtitle: String,
    val category: String,
    val gradientStartHex: Long,
    val gradientEndHex: Long,
    val grade: ColorGrade
) {
    ORIGINAL(
        "Original", "Neutral clean", "Core", 0xFFCBD5E1, 0xFF94A3B8,
        ColorGrade(presetName = "Original")
    ),
    NATURAL_CORRECTION(
        "Natural Fix", "Balanced skin-safe", "Core", 0xFF10B981, 0xFFFBBF24,
        ColorGrade(
            brightness = 0.12f, exposure = 0.20f, contrast = 0.10f, saturation = 0.06f,
            vibrance = 0.16f, shadows = 0.34f, highlights = -0.10f, sharpness = 0.16f,
            clarity = 0.12f, naturalSkinTone = true, presetName = "Natural Fix"
        )
    ),
    CINEMATIC(
        "Cinematic", "Rich film balance", "Cinema", 0xFF0E7490, 0xFFF97316,
        ColorGrade(
            brightness = -0.02f, exposure = 0.04f, contrast = 0.24f, saturation = 0.08f,
            vibrance = 0.14f, temperature = 0.10f, tint = -0.06f, highlights = -0.08f,
            shadows = -0.10f, clarity = 0.24f, naturalSkinTone = true, presetName = "Cinematic"
        )
    ),
    HOLLYWOOD_MOVIE(
        "Hollywood", "Teal & amber punch", "Cinema", 0xFF0369A1, 0xFFEA580C,
        ColorGrade(
            contrast = 0.30f, saturation = 0.14f, vibrance = 0.18f, temperature = 0.22f,
            tint = -0.10f, highlights = 0.16f, shadows = -0.20f, clarity = 0.28f,
            sharpness = 0.20f, naturalSkinTone = true, presetName = "Hollywood"
        )
    ),
    WARM_CINEMATIC(
        "Warm Cinema", "Amber film glow", "Cinema", 0xFFD97706, 0xFFDC2626,
        ColorGrade(
            brightness = 0.05f, exposure = 0.10f, contrast = 0.18f, saturation = 0.16f,
            vibrance = 0.20f, temperature = 0.38f, tint = 0.06f, highlights = 0.08f,
            shadows = 0.06f, clarity = 0.18f, naturalSkinTone = true, presetName = "Warm Cinema"
        )
    ),
    COOL_CINEMATIC(
        "Cool Cinema", "Crisp steel blues", "Cinema", 0xFF1D4ED8, 0xFF06B6D4,
        ColorGrade(
            brightness = -0.02f, contrast = 0.22f, saturation = -0.06f, vibrance = 0.12f,
            temperature = -0.40f, tint = -0.10f, highlights = -0.04f, shadows = -0.12f,
            clarity = 0.22f, naturalSkinTone = true, presetName = "Cool Cinema"
        )
    ),
    GOLDEN_HOUR(
        "Golden Hour", "Sunset warmth", "Mood", 0xFFF59E0B, 0xFFEA580C,
        ColorGrade(
            brightness = 0.08f, exposure = 0.14f, contrast = 0.12f, saturation = 0.20f,
            vibrance = 0.26f, temperature = 0.48f, tint = 0.10f, highlights = 0.14f,
            shadows = 0.18f, naturalSkinTone = true, presetName = "Golden Hour"
        )
    ),
    VINTAGE_FILM(
        "Vintage Film", "Analog 35mm fade", "Film", 0xFF78350F, 0xFFD6D3D1,
        ColorGrade(
            brightness = 0.07f, contrast = -0.12f, saturation = -0.24f, temperature = 0.24f,
            tint = 0.08f, highlights = -0.22f, shadows = 0.30f, naturalSkinTone = true,
            presetName = "Vintage Film"
        )
    ),
    MOODY_DARK(
        "Moody Dark", "Deep cinema shadows", "Mood", 0xFF0F172A, 0xFF334155,
        ColorGrade(
            brightness = -0.14f, exposure = -0.12f, contrast = 0.32f, saturation = -0.18f,
            temperature = -0.20f, highlights = -0.16f, shadows = -0.30f, clarity = 0.30f,
            naturalSkinTone = true, presetName = "Moody Dark"
        )
    ),
    BRIGHT_VIBRANT(
        "Bright Vivid", "Crisp social pop", "Social", 0xFF06B6D4, 0xFFEC4899,
        ColorGrade(
            brightness = 0.10f, exposure = 0.14f, contrast = 0.16f, saturation = 0.34f,
            vibrance = 0.40f, highlights = 0.06f, shadows = 0.18f, sharpness = 0.26f,
            clarity = 0.20f, naturalSkinTone = true, presetName = "Bright Vivid"
        )
    ),
    DREAMY_SOFT(
        "Dreamy Soft", "Airy pastel haze", "Mood", 0xFFA78BFA, 0xFFF9A8D4,
        ColorGrade(
            brightness = 0.14f, exposure = 0.12f, contrast = -0.16f, saturation = -0.06f,
            vibrance = 0.14f, temperature = 0.12f, tint = 0.18f, highlights = 0.10f,
            shadows = 0.32f, naturalSkinTone = true, presetName = "Dreamy Soft"
        )
    ),
    PORTRAIT_ENHANCE(
        "Portrait Pro", "Radiant skin glow", "Portrait", 0xFFFB7185, 0xFFFBBF24,
        ColorGrade(
            brightness = 0.10f, exposure = 0.16f, contrast = 0.08f, saturation = 0.04f,
            vibrance = 0.22f, temperature = 0.10f, tint = 0.04f, highlights = -0.12f,
            shadows = 0.28f, sharpness = 0.14f, clarity = 0.08f, naturalSkinTone = true,
            presetName = "Portrait Pro"
        )
    ),
    PRO_HDR(
        "Pro HDR", "Dynamic range boost", "Cinema", 0xFF2563EB, 0xFF10B981,
        ColorGrade(
            exposure = 0.08f, contrast = 0.28f, saturation = 0.20f, vibrance = 0.28f,
            highlights = -0.26f, shadows = 0.44f, clarity = 0.38f, sharpness = 0.34f,
            naturalSkinTone = true, presetName = "Pro HDR"
        )
    ),
    NOIR_BW(
        "Noir B&W", "Classic monochrome", "Film", 0xFF1E293B, 0xFFE2E8F0,
        ColorGrade(
            contrast = 0.36f, saturation = -1.0f, clarity = 0.36f, sharpness = 0.24f,
            shadows = -0.12f, naturalSkinTone = false, presetName = "Noir B&W"
        )
    )
}

enum class BackgroundMode(val label: String) {
    NONE("Original"),
    AI_REMOVE("AI Cutout"),
    BLUR("Portrait Blur"),
    SOLID_COLOR("Studio Color"),
    IMAGE_PRESET("Backdrop"),
    CUSTOM_IMAGE("Custom Media"),
    CHROMA_GREEN("Green Screen"),
    CHROMA_BLUE("Blue Screen")
}

enum class TextFontStyle(val label: String) {
    OUTFIT("Modern"),
    BEBAS("Cinema"),
    PLAYFAIR("Editorial"),
    JAKARTA("Clean"),
    MONO("Timecode")
}

enum class TextAnimation(val label: String) {
    NONE("Static"),
    FADE("Fade In"),
    SLIDE_UP("Slide Up"),
    POP("Scale Pop"),
    TYPEWRITER("Typewriter"),
    GLOW_PULSE("Neon Pulse")
}

enum class ExportResolution(val label: String, val heightPx: Int, val badge: String) {
    HD_720("720p HD", 720, "FAST"),
    FHD_1080("1080p Full HD", 1080, "BEST"),
    QHD_2K("2K QHD", 1440, "PRO"),
    UHD_4K("4K Ultra HD", 2160, "MAX")
}

enum class EditorToolTab(val label: String) {
    EDIT("Edit"),
    COLOR("Color"),
    EFFECTS("Effects"),
    AI_BG("AI BG"),
    TEXT("Text"),
    AUDIO("Audio"),
    ENHANCE("Enhance")
}

data class ColorGrade(
    val brightness: Float = 0f,      // -1..1
    val exposure: Float = 0f,        // -1..1
    val contrast: Float = 0f,        // -1..1
    val saturation: Float = 0f,      // -1..1
    val vibrance: Float = 0f,        // -1..1
    val temperature: Float = 0f,     // -1..1 (cool..warm)
    val tint: Float = 0f,            // -1..1 (green..magenta)
    val highlights: Float = 0f,      // -1..1
    val shadows: Float = 0f,         // -1..1
    val sharpness: Float = 0f,       // 0..1
    val clarity: Float = 0f,         // 0..1
    val naturalSkinTone: Boolean = true,
    val presetName: String = "Original",
    val presetIntensity: Float = 1.0f // 0..1 intensity multiplier
) {
    fun isDefault(): Boolean =
        presetIntensity <= 0.01f || (
            brightness == 0f && exposure == 0f && contrast == 0f && saturation == 0f &&
                vibrance == 0f && temperature == 0f && tint == 0f && highlights == 0f &&
                shadows == 0f && sharpness == 0f && clarity == 0f
            )

    /** Returns effective color grade scaled by presetIntensity */
    fun scaled(): ColorGrade {
        val k = presetIntensity.coerceIn(0f, 1f)
        return copy(
            brightness = brightness * k,
            exposure = exposure * k,
            contrast = contrast * k,
            saturation = saturation * k,
            vibrance = vibrance * k,
            temperature = temperature * k,
            tint = tint * k,
            highlights = highlights * k,
            shadows = shadows * k,
            sharpness = sharpness * k,
            clarity = clarity * k
        )
    }
}

data class EffectConfig(
    val vfxType: VfxType = VfxType.NONE,
    val intensity: Float = 0.65f,
    val transitionIn: TransitionType = TransitionType.NONE,
    val transitionOut: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 500L
)

data class BackgroundConfig(
    val mode: BackgroundMode = BackgroundMode.NONE,
    val blurRadius: Float = 18f,
    val solidColorHex: Long = 0xFF0A1628,
    val presetBackdropKey: String = "cinematic", // "cinematic", "neon", "golden"
    val customBgUri: String? = null,
    val chromaTolerance: Float = 0.34f,
    val chromaFeather: Float = 0.14f,
    val bgScale: Float = 1.0f,
    val bgOffsetX: Float = 0f,
    val bgOffsetY: Float = 0f
)

data class EnhanceConfig(
    val enabled: Boolean = false,
    val lowLightLift: Float = 0f,      // 0..1
    val noiseReduction: Float = 0f,    // 0..1
    val sharpen: Float = 0f,           // 0..1
    val stabilizeEnabled: Boolean = false,
    val upscaleTarget: String = "Off"  // "Off", "1080p", "2K", "4K"
)

data class MediaClip(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val displayName: String,
    val type: ClipType = ClipType.VIDEO,
    val sourceDurationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val speed: Float = 1.0f,           // 0.25..4.0
    val reversed: Boolean = false,
    val volume: Float = 1.0f,          // 0..2
    val muted: Boolean = false,
    val rotationDeg: Int = 0,          // 0, 90, 180, 270
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val scale: Float = 1.0f,           // 0.5..2.5
    val offsetX: Float = 0f,           // normalized -0.5..0.5
    val offsetY: Float = 0f,
    val cropFactor: Float = 0f,        // 0..0.35
    val colorGrade: ColorGrade = ColorGrade(),
    val effect: EffectConfig = EffectConfig(),
    val background: BackgroundConfig = BackgroundConfig(),
    val enhance: EnhanceConfig = EnhanceConfig(),
    val width: Int = 1080,
    val height: Int = 1920
) {
    val trimmedSourceDurationMs: Long
        get() = (trimEndMs - trimStartMs).coerceAtLeast(250L)

    val effectiveDurationMs: Long
        get() = (trimmedSourceDurationMs / speed.coerceIn(0.25f, 4f)).toLong().coerceAtLeast(250L)
}

data class AudioClip(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val name: String,
    val sourceDurationMs: Long = 5000L,
    val startOnTimelineMs: Long = 0L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val volume: Float = 0.85f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val isVoiceover: Boolean = false,
    val isSfx: Boolean = false
) {
    val effectiveDurationMs: Long
        get() = (trimEndMs - trimStartMs).coerceAtLeast(200L)
}

data class TextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "SAJIDUR PRO",
    val fontStyle: TextFontStyle = TextFontStyle.OUTFIT,
    val colorHex: Long = 0xFFFFFFFF,
    val outlineColorHex: Long = 0xFF000000,
    val hasOutline: Boolean = true,
    val hasShadow: Boolean = true,
    val backgroundPillHex: Long? = null,
    val fontSizeSp: Float = 26f,
    val posX: Float = 0.5f,
    val posY: Float = 0.5f,
    val startMs: Long = 0L,
    val endMs: Long = 5000L,
    val animation: TextAnimation = TextAnimation.POP,
    val isSubtitle: Boolean = false
)

data class StickerOverlay(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val isImageUri: Boolean = false,
    val isWatermark: Boolean = false,
    val sizeDp: Float = 56f,
    val opacity: Float = 1f,
    val posX: Float = 0.5f,
    val posY: Float = 0.3f,
    val startMs: Long = 0L,
    val endMs: Long = 5000L
)

data class ExportSettings(
    val resolution: ExportResolution = ExportResolution.FHD_1080,
    val fps: Int = 30,
    val bitrateMbps: Int = 12,
    val includeAudio: Boolean = true,
    val burnSubtitles: Boolean = true
)

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Edit",
    val updatedAt: Long = System.currentTimeMillis(),
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val clips: List<MediaClip> = emptyList(),
    val audioClips: List<AudioClip> = emptyList(),
    val textOverlays: List<TextOverlay> = emptyList(),
    val stickers: List<StickerOverlay> = emptyList(),
    val beatMarkersMs: List<Long> = emptyList(),
    val templateTag: String? = null
) {
    val totalDurationMs: Long
        get() = clips.sumOf { it.effectiveDurationMs }
            .coerceAtLeast(
                audioClips.maxOfOrNull { it.startOnTimelineMs + it.effectiveDurationMs } ?: 0L
            )
            .coerceAtLeast(if (clips.isEmpty()) 0L else 250L)

    fun clipAt(timelineMs: Long): Pair<MediaClip, Long>? {
        var cursor = 0L
        for (clip in clips) {
            val end = cursor + clip.effectiveDurationMs
            if (timelineMs in cursor until end || (clip == clips.last() && timelineMs >= end)) {
                val localOffset = (timelineMs - cursor).coerceIn(0L, clip.effectiveDurationMs)
                return clip to localOffset
            }
            cursor = end
        }
        return null
    }
}

data class StudioTemplate(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val ratio: AspectRatioOption,
    val preset: ColorPreset,
    val vfx: VfxType,
    val transition: TransitionType,
    val backdropKey: String,
    val sampleHeadline: String,
    val sampleFont: TextFontStyle
)

data class SoundEffectItem(
    val id: String,
    val name: String,
    val category: String,
    val durationMs: Long,
    val emoji: String = "🔊"
)

val BUILTIN_TEMPLATES = listOf(
    StudioTemplate(
        id = "tpl_blockbuster",
        title = "Blockbuster Trailer",
        category = "Cinema",
        durationLabel = "15s • 16:9",
        ratio = AspectRatioOption.RATIO_16_9,
        preset = ColorPreset.HOLLYWOOD_MOVIE,
        vfx = VfxType.LENS_FLARE,
        transition = TransitionType.FADE,
        backdropKey = "cinematic",
        sampleHeadline = "DIRECTOR CUT",
        sampleFont = TextFontStyle.BEBAS
    ),
    StudioTemplate(
        id = "tpl_neon_reel",
        title = "Bright Reel Pulse",
        category = "Social",
        durationLabel = "12s • 9:16",
        ratio = AspectRatioOption.RATIO_9_16,
        preset = ColorPreset.BRIGHT_VIBRANT,
        vfx = VfxType.RGB_SPLIT,
        transition = TransitionType.ZOOM_IN,
        backdropKey = "neon",
        sampleHeadline = "VIBRANT VLOG",
        sampleFont = TextFontStyle.OUTFIT
    ),
    StudioTemplate(
        id = "tpl_golden_story",
        title = "Golden Hour Story",
        category = "Travel",
        durationLabel = "20s • 9:16",
        ratio = AspectRatioOption.RATIO_9_16,
        preset = ColorPreset.GOLDEN_HOUR,
        vfx = VfxType.LIGHT_LEAK,
        transition = TransitionType.DISSOLVE,
        backdropKey = "golden",
        sampleHeadline = "HORIZON",
        sampleFont = TextFontStyle.PLAYFAIR
    ),
    StudioTemplate(
        id = "tpl_natural_vlog",
        title = "Portrait Glow Vlog",
        category = "Portrait",
        durationLabel = "30s • 4:5",
        ratio = AspectRatioOption.RATIO_4_5,
        preset = ColorPreset.PORTRAIT_ENHANCE,
        vfx = VfxType.GLOW,
        transition = TransitionType.FADE,
        backdropKey = "golden",
        sampleHeadline = "DAILY VLOG",
        sampleFont = TextFontStyle.JAKARTA
    ),
    StudioTemplate(
        id = "tpl_vhs_retro",
        title = "Vintage 1998 Film",
        category = "Vintage",
        durationLabel = "18s • 1:1",
        ratio = AspectRatioOption.RATIO_1_1,
        preset = ColorPreset.VINTAGE_FILM,
        vfx = VfxType.VHS,
        transition = TransitionType.FLASH,
        backdropKey = "neon",
        sampleHeadline = "REC • 1998",
        sampleFont = TextFontStyle.MONO
    ),
    StudioTemplate(
        id = "tpl_noir_doc",
        title = "Noir Documentary",
        category = "Cinema",
        durationLabel = "25s • 21:9",
        ratio = AspectRatioOption.RATIO_21_9,
        preset = ColorPreset.NOIR_BW,
        vfx = VfxType.FILM_GRAIN,
        transition = TransitionType.FADE,
        backdropKey = "cinematic",
        sampleHeadline = "CHAPTER I",
        sampleFont = TextFontStyle.PLAYFAIR
    )
)

/**
 * 26 Original Synthesized Royalty-Free Sound Effects (Offline 16-bit PCM WAV).
 */
val BUILTIN_SFX = listOf(
    // Funny Comedy Sounds (10)
    SoundEffectItem("cartoon_laugh", "Cartoon Laugh", "Funny Comedy", 1300L, "😂"),
    SoundEffectItem("boing", "Funny Boing", "Funny Comedy", 780L, "🦘"),
    SoundEffectItem("fail_trombone", "Comedic Fail", "Funny Comedy", 1450L, "🎺"),
    SoundEffectItem("funny_surprise", "Funny Surprise", "Funny Comedy", 560L, "😲"),
    SoundEffectItem("cartoon_run", "Cartoon Running", "Funny Comedy", 1100L, "💨"),
    SoundEffectItem("funny_cry", "Funny Crying", "Funny Comedy", 1400L, "😭"),
    SoundEffectItem("funny_giggle", "Funny Laughing", "Funny Comedy", 1050L, "🤣"),
    SoundEffectItem("silly_whistle", "Silly Whistle", "Funny Comedy", 900L, "😗"),
    SoundEffectItem("cartoon_jump", "Cartoon Jump", "Funny Comedy", 520L, "⬆️"),
    SoundEffectItem("funny_pop", "Funny Pop", "Funny Comedy", 240L, "🫧"),

    // Reaction Sounds (8)
    SoundEffectItem("wow_react", "Wow Reaction", "Reactions", 900L, "🤩"),
    SoundEffectItem("oh_no", "Oh No Reaction", "Reactions", 1050L, "😱"),
    SoundEffectItem("surprise_gasp", "Surprise Reaction", "Reactions", 580L, "🤭"),
    SoundEffectItem("dramatic_shock", "Dramatic Shock", "Reactions", 1150L, "⚡"),
    SoundEffectItem("funny_applause", "Funny Applause", "Reactions", 1500L, "👏"),
    SoundEffectItem("crowd_laugh", "Crowd Laughter", "Reactions", 1700L, "😆"),
    SoundEffectItem("drum_roll", "Comedy Drum Roll", "Reactions", 1600L, "🥁"),
    SoundEffectItem("funny_victory", "Funny Victory", "Reactions", 1350L, "🏆"),

    // Meme & Transition Sounds (6)
    SoundEffectItem("meme_boom", "Meme Bass Boom", "Meme", 1100L, "💥"),
    SoundEffectItem("meme_scratch", "Record Scratch", "Meme", 620L, "💿"),
    SoundEffectItem("funny_slide", "Funny Transition", "Meme", 680L, "🎢"),
    SoundEffectItem("quirky_bounce", "Comedic Bounce", "Meme", 760L, "🎵"),
    SoundEffectItem("playful_ding", "Playful Chime", "Meme", 540L, "🔔"),
    SoundEffectItem("awkward_cricket", "Awkward Crickets", "Meme", 1500L, "🦗"),

    // Pro Cinema Transitions (4)
    SoundEffectItem("whoosh", "Cinema Whoosh", "Transitions", 750L, "🌬️"),
    SoundEffectItem("riser", "Tension Riser", "Transitions", 1800L, "📈"),
    SoundEffectItem("shutter", "Camera Shutter", "Transitions", 260L, "📸"),
    SoundEffectItem("bass_drop", "Sub Bass Drop", "Transitions", 1200L, "🔊")
)
