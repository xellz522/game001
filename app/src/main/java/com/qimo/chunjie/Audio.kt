package com.qimo.chunjie

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack

/** 全部音效在启动时合成，音高统一在 D 宫五声内 */
class SfxBank {
    val step by lazy {
        Synth.buf(0.09f).also {
            Synth.noise(it, 0, 0.06f, 0.10f, 8f, 0.62f)
            Synth.tone(it, 0, 0.07f, 210f, 130f, 0.10f, 2, 0.002f, 0.05f)
        }
    }

    val dig by lazy {
        Synth.buf(0.2f).also {
            Synth.noise(it, 0, 0.16f, 0.34f, 5f, 0.45f)
            Synth.tone(it, 0, 0.13f, 480f, 160f, 0.16f, 2, 0.004f, 0.06f)
        }
    }

    val chain by lazy {
        Array(16) { i ->
            Synth.buf(0.12f).also {
                val f = Synth.mtof(66 + (i % 12))
                Synth.tone(it, 0, 0.1f, f, -1f, 0.30f, 4, 0.003f, 0.05f, 2.2f)
            }
        }
    }

    val boom by lazy {
        Synth.buf(0.55f).also {
            Synth.noise(it, 0, 0.5f, 0.62f, 2.6f, 0.78f)
            Synth.tone(it, 0, 0.45f, 130f, 36f, 0.55f, 0, 0.002f, 0.3f, 1.2f)
            Synth.tone(it, 0, 0.16f, 900f, 300f, 0.12f, 1, 0.001f, 0.08f)
        }
    }

    val bump by lazy {
        Synth.buf(0.1f).also {
            Synth.tone(it, 0, 0.09f, 120f, 62f, 0.34f, 2, 0.002f, 0.05f)
            Synth.noise(it, 0, 0.05f, 0.10f, 12f, 0.7f)
        }
    }

    val pickup by lazy {
        Synth.buf(0.22f).also {
            Synth.tone(it, 0, 0.08f, Synth.mtof(74), -1f, 0.26f, 4, 0.003f, 0.03f, 2f)
            Synth.tone(it, 4200, 0.1f, Synth.mtof(81), -1f, 0.24f, 4, 0.003f, 0.05f, 2f)
        }
    }

    val throwSfx by lazy {
        Synth.buf(0.22f).also {
            Synth.noise(it, 0, 0.18f, 0.22f, 4f, 0.28f)
            Synth.tone(it, 0, 0.16f, 320f, 980f, 0.13f, 2, 0.004f, 0.1f)
        }
    }

    val hitBang by lazy {
        Synth.buf(0.4f).also {
            Synth.noise(it, 0, 0.32f, 0.55f, 3.5f, 0.6f)
            Synth.tone(it, 0, 0.22f, 200f, 55f, 0.4f, 1, 0.001f, 0.12f, 1.5f)
            Synth.tone(it, 0, 0.1f, 1400f, 600f, 0.1f, 1, 0.001f, 0.05f)
        }
    }

    val hitPaper by lazy {
        Synth.buf(0.4f).also {
            Synth.noise(it, 0, 0.36f, 0.30f, 3f, 0.12f)
            Synth.noise(it, 2000, 0.2f, 0.18f, 4f, 0.2f)
            Synth.tone(it, 0, 0.1f, 700f, 1300f, 0.1f, 2, 0.002f, 0.06f)
        }
    }

    val hitChime by lazy {
        Synth.buf(0.9f).also {
            Synth.mixInto(it, Synth.bell(69, 0.9f, 0.5f))
            Synth.mixInto(it, Synth.bell(76, 0.7f, 0.28f), 3500)
        }
    }

    val roar by lazy {
        Synth.buf(0.7f).also {
            Synth.tone(it, 0, 0.6f, 105f, 68f, 0.34f, 3, 0.02f, 0.2f, 0.4f, 0.09f, 7f)
            Synth.noise(it, 0, 0.5f, 0.16f, 3f, 0.7f)
        }
    }

    val hurt by lazy {
        Synth.buf(0.25f).also {
            Synth.tone(it, 0, 0.2f, 460f, 170f, 0.28f, 1, 0.002f, 0.08f)
        }
    }

    val fule by lazy {
        Synth.buf(0.9f).also {
            val notes = intArrayOf(62, 66, 69, 74)
            for (i in notes.indices) {
                Synth.mixInto(it, Synth.bell(notes[i], 0.5f, 0.4f), i * 6500)
            }
        }
    }

    val firework by lazy {
        Synth.buf(0.7f).also {
            Synth.noise(it, 0, 0.3f, 0.16f, 4f, 0.34f)
            Synth.noise(it, 6000, 0.5f, 0.45f, 2.5f, 0.7f)
            Synth.tone(it, 6000, 0.4f, 180f, 50f, 0.28f, 0, 0.002f, 0.25f, 1.4f)
        }
    }

    val click by lazy {
        Synth.buf(0.07f).also {
            Synth.tone(it, 0, 0.05f, Synth.mtof(81), -1f, 0.16f, 4, 0.002f, 0.03f, 3f)
        }
    }

    val wrong by lazy {
        Synth.buf(0.26f).also {
            Synth.tone(it, 0, 0.22f, 200f, 140f, 0.24f, 1, 0.002f, 0.1f)
            Synth.noise(it, 0, 0.12f, 0.1f, 8f, 0.7f)
        }
    }

    /** D 宫五声上行：D E F# A B D5 E5 F#5 */
    val notes by lazy {
        val ms = intArrayOf(62, 64, 66, 69, 71, 74, 76, 78)
        Array(ms.size) { i -> Synth.bell(ms[i], 1.0f, 0.42f) }
    }

    val win by lazy {
        Synth.buf(1.6f).also {
            val ns = intArrayOf(62, 66, 69, 74, 78)
            for (i in ns.indices) Synth.mixInto(it, Synth.bell(ns[i], 1.1f, 0.42f), i * 8000)
        }
    }

    val lose by lazy {
        Synth.buf(1.2f).also {
            val ns = intArrayOf(66, 64, 62)
            for (i in ns.indices) Synth.mixInto(it, Synth.bell(ns[i], 0.8f, 0.36f), i * 12000)
        }
    }

    val gate by lazy {
        Synth.buf(0.5f).also {
            Synth.noise(it, 0, 0.4f, 0.3f, 3f, 0.7f)
            Synth.tone(it, 0, 0.35f, 90f, 45f, 0.4f, 0, 0.004f, 0.2f)
        }
    }

    val pickupText by lazy { pickup }
}

/**
 * 单线程混音：音乐三轨 + 环境风声 + 音效 voice，共用一个采样时钟，天然同步。
 */
class Audio(val ctx: Context) {

    val bank = SfxBank()

    private val sr = 44100
    private val bufFrames = 1024

    private var track: AudioTrack? = null
    private var mixer: Thread? = null

    @Volatile private var running = false
    @Volatile private var suspended = false
    private val pauseLock = Object()

    @Volatile var musicVol = 0.7f
    @Volatile var sfxVol = 0.85f

    private class Voice(val data: ShortArray, var pos: Int, val gain: Float, val loop: Boolean)

    private val voices = ArrayList<Voice>(24)
    private val lock = Object()

    // 音乐
    private var stems: Array<ShortArray>? = null
    private var musicPos = 0
    @Volatile private var musicPlaying = false
    private val stemGain = FloatArray(3)
    private val stemTarget = FloatArray(3)

    private val cache = HashMap<String, Array<ShortArray>>()
    private val CACHE_MAX = 6
    @Volatile private var songName = ""

    @Volatile var musicReady = false
        private set

    // 环境风声
    private var ambient: ShortArray = ShortArray(0)
    private var ambientPos = 0
    private var ambientGain = 0f
    private var ambientTarget = 0f

    fun init() {
        if (running) return
        buildAmbient()
        running = true
        val minBuf = AudioTrack.getMinBufferSize(
            sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sr)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track = t
        t.play()
        android.util.Log.i("Qimo", "audio init state=${t.state} playState=${t.playState} sr=$sr")
        mixer = Thread({ mixLoop() }, "audio-mix").also { it.start() }
    }

    private fun buildAmbient() {
        val n = sr * 3
        val b = ShortArray(n)
        val rnd = kotlin.random.Random(7)
        var s1 = 0f
        var s2 = 0f
        for (i in 0 until n) {
            val w = rnd.nextFloat() * 2f - 1f
            s1 += (w - s1) * 0.03f
            s2 += (s1 - s2) * 0.02f
            val mod = 0.6f + 0.4f * kotlin.math.sin(i * 0.00003f)
            b[i] = (s2 * 9000f * mod).toInt().coerceIn(-32768, 32767).toShort()
        }
        ambient = b
    }

    /** 预生成但不播放，避免第一次切场景时卡顿 */
    fun prewarm(name: String) {
        if (cache.containsKey(name)) return
        Thread({
            val m = Chiptune.build(name)
            synchronized(cache) {
                if (!cache.containsKey(name)) {
                    if (cache.size >= CACHE_MAX) cache.remove(cache.keys.first())
                    cache[name] = m
                }
            }
        }, "song-build").start()
    }

    /** 切歌：同一首不重复生成，换曲后从头播放 */
    fun playSong(name: String) {
        // 默认三个声部全开，场景可以再调
        stemTarget[0] = 1f; stemTarget[1] = 1f; stemTarget[2] = 1f
        if (name == songName && stems != null) {
            musicPlaying = true
            return
        }
        songName = name
        val hit = synchronized(cache) { cache[name] }
        if (hit != null) {
            stems = hit
            musicPos = 0
            musicPlaying = true
            musicReady = true
            return
        }
        musicReady = false
        Thread({
            val m = Chiptune.build(name)
            synchronized(cache) {
                if (cache.size >= CACHE_MAX) cache.remove(cache.keys.first())
                cache[name] = m
            }
            if (songName == name) {
                stems = m
                musicPos = 0
                musicPlaying = true
                musicReady = true
                android.util.Log.i("Qimo", "song ready $name frames=${m[0].size}")
            }
        }, "song-build").start()
    }

    fun startMusic() {
        musicPlaying = true
        ambientTarget = 0.5f
    }

    fun stopMusic() {
        musicPlaying = false
        stemTarget[0] = 0f; stemTarget[1] = 0f; stemTarget[2] = 0f
        ambientTarget = 0.25f
    }

    fun setLayers(a: Boolean, b: Boolean, c: Boolean) {
        stemTarget[0] = if (a) 1f else 0f
        stemTarget[1] = if (b) 1f else 0f
        stemTarget[2] = if (c) 1f else 0f
    }

    fun resetMusic() {
        musicPos = 0
        stemGain[0] = 0f; stemGain[1] = 0f; stemGain[2] = 0f
        stemTarget[0] = 0f; stemTarget[1] = 0f; stemTarget[2] = 0f
    }

    fun play(sound: ShortArray, gain: Float = 1f) {
        synchronized(lock) {
            if (voices.size >= 22) voices.removeAt(0)
            voices.add(Voice(sound, 0, gain, false))
        }
    }

    fun stopAllSfx() {
        synchronized(lock) { voices.clear() }
    }

    private fun mixLoop() {
        val acc = IntArray(bufFrames)
        val out = ShortArray(bufFrames)
        var dbg = 0
        while (running) {
            synchronized(pauseLock) {
                while (suspended && running) {
                    try { pauseLock.wait(200) } catch (e: InterruptedException) { }
                }
            }
            if (!running) break
            java.util.Arrays.fill(acc, 0)
            mixMusic(acc)
            mixAmbient(acc)
            synchronized(lock) {
                var i = 0
                while (i < voices.size) {
                    val v = voices[i]
                    val d = v.data
                    val g = v.gain * sfxVol
                    for (k in 0 until bufFrames) {
                        acc[k] += (d[v.pos] * g).toInt()
                        v.pos++
                        if (v.pos >= d.size) {
                            if (v.loop) v.pos = 0 else break
                        }
                    }
                    if (!v.loop && v.pos >= d.size) voices.removeAt(i) else i++
                }
            }
            for (k in 0 until bufFrames) {
                out[k] = acc[k].coerceIn(-32768, 32767).toShort()
            }
            try {
                track?.write(out, 0, bufFrames)
            } catch (e: Exception) {
                break
            }
            dbg++
            if (dbg % 200 == 0) {
                val t = track
                android.util.Log.i(
                    "Qimo",
                    "audio head=${t?.playbackHeadPosition} playing=$musicPlaying song=$songName" +
                        " ready=$musicReady gains=${stemGain[0]},${stemGain[1]},${stemGain[2]} vol=$musicVol"
                )
            }
        }
    }

    private fun mixMusic(acc: IntArray) {
        val s = stems ?: return
        if (!musicPlaying) return
        for (si in 0 until 3) {
            val g = stemGain[si]
            if (g < 0.003f) continue
            val b = s[si]
            val n = b.size
            var p = musicPos
            val gg = g * musicVol
            for (k in 0 until bufFrames) {
                acc[k] += (b[p] * gg).toInt()
                p++
                if (p >= n) p = 0
            }
        }
        musicPos += bufFrames
        if (musicPos >= s[0].size) musicPos -= s[0].size
        for (si in 0 until 3) {
            stemGain[si] += (stemTarget[si] - stemGain[si]) * 0.06f
        }
    }

    private fun mixAmbient(acc: IntArray) {
        if (ambient.isEmpty()) return
        ambientGain += (ambientTarget - ambientGain) * 0.02f
        if (ambientGain < 0.003f) return
        val n = ambient.size
        var p = ambientPos
        val g = ambientGain * musicVol * 0.5f
        for (k in 0 until bufFrames) {
            acc[k] += (ambient[p] * g).toInt()
            p++
            if (p >= n) p = 0
        }
        ambientPos = p
    }

    fun suspend() {
        synchronized(pauseLock) {
            suspended = true
            try { track?.pause() } catch (e: Exception) { }
        }
    }

    fun resume() {
        synchronized(pauseLock) {
            suspended = false
            try { track?.play() } catch (e: Exception) { }
            pauseLock.notifyAll()
        }
    }

    fun release() {
        running = false
        synchronized(pauseLock) { suspended = false; pauseLock.notifyAll() }
        try { track?.stop() } catch (e: Exception) { }
        try { mixer?.join(400) } catch (e: Exception) { }
        try { track?.release() } catch (e: Exception) { }
        track = null
        mixer = null
    }
}
