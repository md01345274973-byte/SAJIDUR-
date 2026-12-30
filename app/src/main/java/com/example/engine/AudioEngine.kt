package com.example.engine

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.core.net.toUri
import com.example.data.model.SoundEffectItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real Android audio engine:
 * - Voiceover recording via MediaRecorder (M4A/AAC)
 * - 28 original, royalty-free procedural WAV sound effects (Funny Comedy, Reactions, Meme, Transitions)
 * - Real audio track extraction from video via MediaExtractor + MediaMuxer
 * - Lightweight SFX preview playback via MediaPlayer with completion callback
 */
class AudioEngine(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var currentVoiceoverFile: File? = null
    private var previewPlayer: MediaPlayer? = null

    private fun audioDir(): File = File(context.filesDir, "media/audio").apply { mkdirs() }

    fun startVoiceoverRecording(): Result<File> = runCatching {
        stopVoiceoverRecording()
        val outFile = File(audioDir(), "voiceover_${UUID.randomUUID()}.m4a")
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        r.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(128_000)
            setAudioSamplingRate(44_100)
            setOutputFile(outFile.absolutePath)
            prepare()
            start()
        }
        recorder = r
        currentVoiceoverFile = outFile
        outFile
    }

    fun stopVoiceoverRecording(): File? {
        val r = recorder ?: return null
        recorder = null
        val file = currentVoiceoverFile
        currentVoiceoverFile = null
        return try {
            r.stop()
            r.release()
            file?.takeIf { it.exists() && it.length() > 100L }
        } catch (_: Exception) {
            runCatching { r.release() }
            file?.delete()
            null
        }
    }

    suspend fun extractAudioFromVideo(videoUriString: String): Result<Pair<File, Long>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = videoUriString.toUri()
                val extractor = MediaExtractor()
                try {
                    if (uri.scheme == "file" && uri.path != null) {
                        extractor.setDataSource(uri.path!!)
                    } else {
                        extractor.setDataSource(context, uri, null)
                    }
                    var audioTrackIdx = -1
                    var audioFormat: MediaFormat? = null
                    for (i in 0 until extractor.trackCount) {
                        val fmt = extractor.getTrackFormat(i)
                        val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                        if (mime.startsWith("audio/")) {
                            audioTrackIdx = i
                            audioFormat = fmt
                            break
                        }
                    }
                    if (audioTrackIdx < 0 || audioFormat == null) {
                        error("This video clip does not contain an audio track.")
                    }
                    extractor.selectTrack(audioTrackIdx)
                    val outFile = File(audioDir(), "extracted_${UUID.randomUUID()}.m4a")
                    val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                    val muxTrack = muxer.addTrack(audioFormat)
                    muxer.start()
                    val buffer = ByteBuffer.allocate(256 * 1024)
                    val info = MediaCodec.BufferInfo()
                    var maxPtsUs = 0L
                    while (true) {
                        val sampleSize = extractor.readSampleData(buffer, 0)
                        if (sampleSize < 0) break
                        info.offset = 0
                        info.size = sampleSize
                        info.presentationTimeUs = extractor.sampleTime.coerceAtLeast(0L)
                        info.flags = if ((extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                            MediaCodec.BUFFER_FLAG_KEY_FRAME
                        } else 0
                        muxer.writeSampleData(muxTrack, buffer, info)
                        if (info.presentationTimeUs > maxPtsUs) maxPtsUs = info.presentationTimeUs
                        extractor.advance()
                    }
                    muxer.stop()
                    muxer.release()
                    val durMs = (maxPtsUs / 1000L).coerceAtLeast(500L)
                    outFile to durMs
                } finally {
                    runCatching { extractor.release() }
                }
            }
        }

    /**
     * Synthesizes a distinct, original 16-bit PCM WAV file for every built-in SFX.
     */
    suspend fun getOrCreateSfxFile(sfx: SoundEffectItem): File = withContext(Dispatchers.IO) {
        val outFile = File(audioDir(), "sfx_v2_${sfx.id}.wav")
        if (outFile.exists() && outFile.length() > 44L) return@withContext outFile

        val sampleRate = 44100
        val totalSamples = ((sfx.durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1024)
        val pcm = ShortArray(totalSamples)
        val rng = Random(sfx.id.hashCode())
        var phase = 0.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val p = i.toDouble() / totalSamples
            val noise = rng.nextDouble() * 2.0 - 1.0

            val sample: Double = when (sfx.id) {
                // --- FUNNY COMEDY SOUNDS ---
                "cartoon_laugh" -> {
                    val syllable = (t * 6.8) % 1.0
                    val env = sin(syllable * PI).pow2() * (1.0 - p * 0.25)
                    val f = 560.0 + 180.0 * sin(syllable * PI) - p * 90.0
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.6 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.15) * env * 0.85
                }
                "boing" -> {
                    val env = exp(-t * 3.4) * (1.0 - exp(-t * 100.0))
                    val f = 190.0 + 280.0 * exp(-t * 3.8) + 95.0 * sin(2.0 * PI * 14.0 * t) * exp(-t * 1.4)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * env * 0.92
                }
                "fail_trombone" -> {
                    // Classic 4-note descending comedic "wah-wah-wah-waaaah"
                    val note = when {
                        p < 0.22 -> 293.66 // D4
                        p < 0.44 -> 277.18 // C#4
                        p < 0.66 -> 261.63 // C4
                        else -> 246.94 - (p - 0.66) * 58.0 // B3 slide down
                    }
                    val wob = if (p > 0.68) sin(2.0 * PI * 6.5 * t) * 7.0 else 0.0
                    val segP = when {
                        p < 0.22 -> p / 0.22
                        p < 0.44 -> (p - 0.22) / 0.22
                        p < 0.66 -> (p - 0.44) / 0.22
                        else -> (p - 0.66) / 0.34
                    }
                    val env = sin(segP * PI).coerceAtLeast(0.0).let { if (p > 0.66) (1.0 - segP * 0.65) else it }
                    phase += 2.0 * PI * (note + wob) / sampleRate
                    (sin(phase) * 0.5 + sin(phase * 2.0) * 0.3 + sin(phase * 3.0) * 0.16) * env * 0.85
                }
                "funny_surprise" -> {
                    val f = 320.0 + 980.0 * p * p
                    val env = sin(p * PI)
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.72 + sin(phase * 2.0) * 0.2) * env * 0.85
                }
                "cartoon_run" -> {
                    // Rapid comical bongo/patter footsteps accelerating up
                    val rate = 12.0 + 18.0 * p
                    val stepPhase = (t * rate) % 1.0
                    val hitEnv = exp(-stepPhase * 18.0)
                    val f = 300.0 + 520.0 * p + 120.0 * exp(-stepPhase * 24.0)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * hitEnv * 0.82
                }
                "funny_cry" -> {
                    val sob = (t * 4.5) % 1.0
                    val f = 640.0 - 190.0 * sob + 26.0 * sin(2.0 * PI * 24.0 * t)
                    val env = sin(sob * PI) * (1.0 - p * 0.3)
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.65 + sin(phase * 2.0) * 0.25) * env * 0.8
                }
                "funny_giggle" -> {
                    val ch = (t * 9.5) % 1.0
                    val f = 680.0 + 150.0 * sin(ch * PI) + 60.0 * sin(2.0 * PI * 3.0 * t)
                    val env = sin(ch * PI).pow2() * (1.0 - p * 0.2)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * env * 0.8
                }
                "silly_whistle" -> {
                    // Slide whistle up then playfully down
                    val f = if (p < 0.45) 700.0 + 1700.0 * (p / 0.45)
                    else 2400.0 - 1650.0 * ((p - 0.45) / 0.55)
                    val env = sin(p * PI).coerceIn(0.0, 1.0)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * env * 0.72
                }
                "cartoon_jump" -> {
                    val f = 220.0 + 820.0 * (p.let { 1.0 - (1.0 - it) * (1.0 - it) })
                    val env = (1.0 - p) * (1.0 - exp(-t * 90.0))
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.78 + sin(phase * 2.0) * 0.16) * env * 0.88
                }
                "funny_pop" -> {
                    val f = 240.0 + 780.0 * exp(-t * 36.0)
                    val env = exp(-t * 24.0)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * env * 0.92
                }

                // --- REACTION SOUNDS ---
                "wow_react" -> {
                    val f = when {
                        p < 0.35 -> 260.0 + 420.0 * (p / 0.35)
                        else -> 680.0 - 210.0 * ((p - 0.35) / 0.65)
                    }
                    val env = sin(p * PI).let { it * it }
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.55 + sin(phase * 2.0) * 0.3 + sin(phase * 3.0) * 0.12) * env * 0.88
                }
                "oh_no" -> {
                    val f = if (p < 0.38) 520.0 else 370.0 - (p - 0.38) * 140.0
                    val gap = if (p in 0.34..0.41) 0.15 else 1.0
                    val env = (1.0 - p * 0.3) * gap * (1.0 - exp(-t * 60.0))
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.6 + sin(phase * 2.0) * 0.25) * env * 0.82
                }
                "surprise_gasp" -> {
                    val env = sin(p * PI).pow2()
                    val tone = sin(2.0 * PI * (480.0 + 420.0 * p) * t)
                    (noise * 0.65 + tone * 0.35) * env * 0.8
                }
                "dramatic_shock" -> {
                    val env = exp(-t * 2.4) * (1.0 - exp(-t * 150.0))
                    val chord = sin(2.0 * PI * 110.0 * t) + sin(2.0 * PI * 155.56 * t) +
                        sin(2.0 * PI * 207.65 * t) + sin(2.0 * PI * 311.13 * t)
                    (chord * 0.24 + noise * 0.15 * exp(-t * 12.0)) * env * 0.92
                }
                "funny_applause" -> {
                    val clapPulse = ((sin(2.0 * PI * 11.0 * t) + 1.0) * 0.5) *
                        ((sin(2.0 * PI * 17.0 * t + 1.2) + 1.0) * 0.5)
                    val env = sin(p * PI).coerceAtLeast(0.1)
                    noise * (0.25 + clapPulse * 0.75) * env * 0.78
                }
                "crowd_laugh" -> {
                    val haWave = ((t * 5.6) % 1.0).let { sin(it * PI).pow2() }
                    val env = sin(p * PI)
                    val formant = sin(2.0 * PI * (420.0 + 140.0 * sin(2.0 * PI * 3.2 * t)) * t)
                    (noise * 0.42 + formant * 0.58) * (0.3 + haWave * 0.7) * env * 0.76
                }
                "drum_roll" -> {
                    val rollEnv = (0.2 + 0.8 * p)
                    val hitRate = 18.0 + 10.0 * p
                    val hit = exp(-(((t * hitRate) % 1.0) * 14.0))
                    val cymbal = if (p > 0.86) exp(-(p - 0.86) * 28.0) * noise * 0.85 else 0.0
                    val snare = noise * hit * rollEnv * 0.55 + sin(2.0 * PI * 185.0 * t) * hit * rollEnv * 0.35
                    (snare + cymbal).coerceIn(-1.0, 1.0)
                }
                "funny_victory" -> {
                    val f = when {
                        p < 0.20 -> 523.25 // C5
                        p < 0.40 -> 659.25 // E5
                        p < 0.60 -> 783.99 // G5
                        else -> 1046.50    // C6
                    }
                    val env = if (p < 0.60) 0.85 else (1.0 - (p - 0.60) / 0.40) * 0.95
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.55 + sin(phase * 2.0) * 0.3 + sin(phase * 3.0) * 0.12) * env * 0.82
                }

                // --- MEME & PLAYFUL ---
                "meme_boom" -> {
                    val f = 155.0 * exp(-t * 4.5) + 38.0
                    val env = exp(-t * 2.8) * (1.0 - exp(-t * 160.0))
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.88 + noise * 0.18 * exp(-t * 26.0)) * env * 0.95
                }
                "meme_scratch" -> {
                    val f = 220.0 + 1400.0 * sin(2.0 * PI * 6.5 * t) * (1.0 - p * 0.4)
                    val env = sin(p * PI)
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) * 0.55 + noise * 0.45) * env * 0.8
                }
                "funny_slide" -> {
                    val f = 1400.0 - 1150.0 * p + 120.0 * sin(2.0 * PI * 18.0 * t)
                    val env = sin(p * PI)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * env * 0.8
                }
                "quirky_bounce" -> {
                    val hit = (t * 4.0) % 1.0
                    val f = 320.0 + (t * 4.0).toInt() * 140.0 + 180.0 * sin(hit * PI)
                    val env = exp(-hit * 6.0)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * env * 0.85
                }
                "playful_ding" -> {
                    val env = exp(-t * 5.2)
                    (sin(2.0 * PI * 1318.5 * t) * 0.6 + sin(2.0 * PI * 2637.0 * t) * 0.25) * env * 0.85
                }
                "awkward_cricket" -> {
                    val chirp = ((t * 2.2) % 1.0)
                    val burst = if (chirp < 0.35) ((t * 32.0) % 1.0).let { sin(it * PI).pow2() } else 0.0
                    sin(2.0 * PI * 4100.0 * t) * burst * 0.42
                }

                // --- CINEMA TRANSITIONS ---
                "whoosh" -> {
                    val env = sin(p * PI).pow2()
                    val sweep = sin(2.0 * PI * (120.0 + 700.0 * p) * t)
                    (noise * 0.55 + sweep * 0.45) * env * 0.78
                }
                "riser" -> {
                    val freq = 90.0 + 820.0 * p * p
                    val env = p * (1.0 - if (p > 0.96) (p - 0.96) / 0.04 else 0.0)
                    phase += 2.0 * PI * freq / sampleRate
                    (sin(phase) * 0.65 + noise * 0.25) * env * 0.82
                }
                "shutter" -> {
                    val click1 = if (t < 0.05) exp(-t * 120.0) * noise else 0.0
                    val click2 = if (t in 0.11..0.19) exp(-(t - 0.11) * 90.0) * noise else 0.0
                    (click1 + click2 * 0.8) * 0.9
                }
                else -> { // bass_drop
                    val freq = 140.0 * exp(-t * 2.4) + 34.0
                    val env = exp(-t * 2.2) * (1.0 - exp(-t * 120.0))
                    phase += 2.0 * PI * freq / sampleRate
                    sin(phase) * env * 0.92
                }
            }
            pcm[i] = (sample.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
        }

        writeWav(outFile, sampleRate, pcm)
        outFile
    }

    private fun Double.pow2(): Double = this * this

    private fun writeWav(file: File, sampleRate: Int, samples: ShortArray) {
        val dataSize = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray())
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16)
        header.putShort(1)
        header.putShort(1)
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray())
        header.putInt(dataSize)

        FileOutputStream(file).use { out ->
            out.write(header.array())
            val dataBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (s in samples) dataBuf.putShort(s)
            out.write(dataBuf.array())
        }
    }

    fun previewAudioFile(file: File, onFinished: () -> Unit = {}) {
        stopPreview()
        runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    it.release()
                    if (previewPlayer === it) previewPlayer = null
                    onFinished()
                }
                prepare()
                start()
            }
            previewPlayer = mp
        }.onFailure { onFinished() }
    }

    fun stopPreview() {
        runCatching {
            previewPlayer?.stop()
            previewPlayer?.release()
        }
        previewPlayer = null
    }

    fun release() {
        stopPreview()
        stopVoiceoverRecording()
    }
}
