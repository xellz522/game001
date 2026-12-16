package com.qimo.chunjie

/**
 * 程序化背景音乐。四首曲子共用 D 宫五声（D E F# A B），保证风格统一：
 *  menu  雪夜   72BPM  稀疏钟琴 + 长音铺底，安静
 *  l1    扫雪  108BPM  断奏拨弦 + 走动贝斯，轻快有弹性
 *  l2    对联   80BPM  连奏旋律 + 暖色铺底，舒缓
 *  l3    年兽  140BPM  切分旋律 + 八分音符贝斯，紧张又滑稽
 *
 * 每条轨道用 16 分音符记谱，一小节 16 格：
 *   "D5" 音  "." 休止  "-" 延音  "|" 小节线
 * 鼓：k 底鼓 s 军鼓 h 踩镲 K/S 底鼓+镲 / 军鼓+镲
 */
object Chiptune {
    const val SR = 44100
    private const val REST = -1
    private const val HOLD = -2

    private class Song(
        val bpm: Int,
        val lead: String,
        val bass: String,
        val drums: String,
        val leadWave: Int = 4,
        val leadAmp: Float = 0.34f,
        val pad: Boolean = false,
        val padAmp: Float = 0.07f
    )

    private val MENU = Song(
        72,
        lead = """
            D5 . . . . . A4 . . . . . B4 . . . |
            A4 . . . . . . . F#4 . . . . . . . |
            B4 . . . . . D5 . . . . . E5 . . . |
            D5 . . . . . . . . . . . . . . . |
            F#5 . . . . . E5 . . . . . D5 . . . |
            B4 . . . . . A4 . . . . . F#4 . . . |
            E4 . . . . . F#4 . . . . . A4 . . . |
            D4 . . . . . . . . . . . . . . . |
        """.trimIndent(),
        bass = """
            D2 . . . . . . . A2 . . . . . . . |
            B1 . . . . . . . A2 . . . . . . . |
            D2 . . . . . . . A2 . . . . . . . |
            G2 . . . . . . . A2 . . . . . . . |
            D2 . . . . . . . A2 . . . . . . . |
            B1 . . . . . . . A2 . . . . . . . |
            G2 . . . . . . . A2 . . . . . . . |
            D2 . . . . . . . . . . . . . . . |
        """.trimIndent(),
        drums = """
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
            . . . . . . . . . . . . . . . . |
        """.trimIndent(),
        leadWave = 0,
        leadAmp = 0.30f,
        pad = true,
        padAmp = 0.09f
    )

    private val L1 = Song(
        108,
        lead = """
            D5 . E5 . F#5 . A5 . F#5 . E5 . D5 . . . |
            A4 . B4 . D5 . E5 . D5 . B4 . A4 . . . |
            B4 . D5 . E5 . F#5 . E5 . D5 . B4 . . . |
            A4 . . . . . . . D4 . . . . . . . |
            F#5 . E5 . D5 . B4 . D5 . E5 . F#5 . . . |
            A5 . F#5 . E5 . D5 . E5 . D5 . B4 . . . |
            D5 . E5 . F#5 . A5 . B5 . A5 . F#5 . . . |
            D5 . . . . . . . . . . . . . . . |
        """.trimIndent(),
        bass = """
            D2 . D3 . D2 . D3 . A2 . A3 . A2 . A3 . |
            B1 . B2 . B1 . B2 . A2 . A3 . A2 . A3 . |
            G2 . G3 . G2 . G3 . A2 . A3 . A2 . A3 . |
            D2 . D3 . D2 . D3 . D2 . D3 . A2 . A3 . |
            D2 . D3 . D2 . D3 . A2 . A3 . A2 . A3 . |
            B1 . B2 . B1 . B2 . A2 . A3 . A2 . A3 . |
            G2 . G3 . G2 . G3 . A2 . A3 . A2 . A3 . |
            D2 . D3 . D2 . D3 . D2 . . . . . . . |
        """.trimIndent(),
        drums = """
            k . h . s . h . k . h . s . h . |
            k . h . s . h . k . h . s . h h |
            k . h . s . h . k . h . s . h . |
            k . h . s . h . k . s . s . h . |
            k . h . s . h . k . h . s . h . |
            k . h . s . h . k . h . s . h h |
            k . h . s . h . k . h . s . h . |
            k . . . s . . . k . . . s s h . |
        """.trimIndent()
    )

    private val L2 = Song(
        80,
        lead = """
            D5 . E5 F#5 . E5 D5 . B4 . D5 . E5 . . . |
            F#5 . E5 D5 . B4 A4 . B4 . D5 . E5 . . . |
            D5 . B4 A4 . B4 D5 . E5 . F#5 . A5 . . . |
            F#5 . E5 . D5 . . . B4 . . . . . . . |
            A4 . B4 D5 . E5 F#5 . A5 . F#5 . E5 . . . |
            D5 . E5 . F#5 . E5 . D5 . B4 . A4 . . . |
            B4 . D5 . E5 . F#5 . E5 . D5 . B4 . . . |
            A4 . . . . . . . D4 . . . . . . . |
        """.trimIndent(),
        bass = """
            D2 - - - - - - - A2 - - - - - - - |
            B1 - - - - - - - A2 - - - - - - - |
            G2 - - - - - - - D2 - - - - - - - |
            B1 - - - - - - - A2 - - - - - - - |
            D2 - - - - - - - A2 - - - - - - - |
            B1 - - - - - - - G2 - - - - - - - |
            D2 - - - - - - - A2 - - - - - - - |
            D2 - - - - - - - - - - - - - - - |
        """.trimIndent(),
        drums = """
            k . . . . . h . . . k . . . h . |
            k . . . . . h . . . k . . . h . |
            k . . . . . h . . . k . . . h . |
            k . . . . . h . . . k . . . h . |
            k . . . . . h . . . k . . . h . |
            k . . . . . h . . . k . . . h . |
            k . . . . . h . . . k . . . h . |
            k . . . . . . . . . . . . . . . |
        """.trimIndent(),
        leadWave = 0,
        leadAmp = 0.30f,
        pad = true,
        padAmp = 0.08f
    )

    private val L3 = Song(
        140,
        lead = """
            D5 D5 . E5 . D5 B4 . D5 . E5 . F#5 . . . |
            A5 . F#5 F#5 . E5 D5 . E5 . D5 . B4 . . . |
            D5 . E5 . F#5 . A5 . B5 . A5 . F#5 . . . |
            E5 . D5 . B4 . A4 . B4 . D5 . E5 . . . |
            F#5 F#5 . E5 . D5 B4 . D5 . E5 . F#5 . . . |
            A5 . B5 . A5 . F#5 . E5 . D5 . B4 . . . |
            D5 . F#5 . A5 . B5 . A5 . F#5 . E5 . . . |
            D5 . . . . . . . D5 . . . . . . . |
        """.trimIndent(),
        bass = """
            D2 . D3 . D2 . D3 . A2 . A3 . A2 . A3 . |
            B1 . B2 . B1 . B2 . A2 . A3 . A2 . A3 . |
            G2 . G3 . G2 . G3 . A2 . A3 . A2 . A3 . |
            D2 . D3 . D2 . D3 . A2 . A3 . A2 . A3 . |
            D2 . D3 . D2 . D3 . A2 . A3 . A2 . A3 . |
            B1 . B2 . B1 . B2 . A2 . A3 . A2 . A3 . |
            G2 . G3 . G2 . G3 . A2 . A3 . A2 . A3 . |
            D2 . D3 . D2 . D3 . D2 . D3 . A2 . A3 . |
        """.trimIndent(),
        drums = """
            K . h . S . h . K . h . S . h h |
            K . h . S . h . K . h . S . h . |
            K . h . S . h . K . h . S . h h |
            K . h . S . h . K . s . s . h . |
            K . h . S . h . K . h . S . h h |
            K . h . S . h . K . h . S . h . |
            K . h . S . h . K . h . S . h h |
            K . . . S . . . K . . . S S h . |
        """.trimIndent(),
        leadWave = 1,
        leadAmp = 0.30f
    )

    fun build(name: String): Array<ShortArray> {
        val s = when (name) {
            "l1" -> L1
            "l2" -> L2
            "l3" -> L3
            else -> MENU
        }
        val lead = parse(s.lead)
        val bass = parse(s.bass)
        val drum = parseDrums(s.drums)
        if (lead.isEmpty()) return arrayOf(ShortArray(SR), ShortArray(SR), ShortArray(SR))

        val spf = (SR * 60f / (s.bpm * 4f)).toInt().coerceAtLeast(64)
        val total = lead.size * spf
        val outLead = ShortArray(total)
        val outBass = ShortArray(total)
        val outDrum = ShortArray(total)

        // ---- 旋律 ----
        var i = 0
        while (i < lead.size) {
            val n = lead[i]
            if (n == REST) { i++; continue }
            var len = 1
            while (i + len < lead.size && lead[i + len] == HOLD) len++
            val at = i * spf
            val durF = len * spf / SR.toFloat()
            val staccato = if (len == 1) 0.86f else 0.97f
            val atk = if (s.leadWave == 0) 0.02f else 0.004f
            Synth.tone(
                outLead, at, durF * staccato, Synth.mtof(n), -1f, s.leadAmp,
                s.leadWave, atk, durF * 0.5f, 0.9f
            )
            if (s.leadWave == 1) {
                // 方波加一点泛音，像素感更足
                Synth.tone(outLead, at, durF * 0.6f, Synth.mtof(n) * 2f, -1f, s.leadAmp * 0.22f, 4, 0.004f, 0.12f)
            }
            i += len
        }

        // ---- 低音 ----
        i = 0
        while (i < bass.size) {
            val n = bass[i]
            if (n == REST) { i++; continue }
            var len = 1
            while (i + len < bass.size && bass[i + len] == HOLD) len++
            val at = i * spf
            val durF = len * spf / SR.toFloat()
            Synth.tone(outBass, at, durF * 0.95f, Synth.mtof(n), -1f, 0.42f, 2, 0.012f, 0.08f, 1.1f)
            Synth.tone(outBass, at, durF * 0.9f, Synth.mtof(n) * 2f, -1f, 0.10f, 0, 0.01f, 0.08f, 1.4f)
            if (s.pad) {
                // 每小节起点铺一层和音，垫出暖意
                if (i % 16 == 0) {
                    val root = n
                    for (iv in intArrayOf(7, 12, 16)) {
                        Synth.tone(outBass, at, durF * 1.6f, Synth.mtof(root + iv), -1f, s.padAmp, 0, 0.16f, 0.5f, 3f)
                    }
                }
            }
            i += len
        }

        // ---- 鼓 ----
        for (k in drum.indices) {
            val at = k * spf
            when (drum[k]) {
                1 -> { kick(outDrum, at); hat(outDrum, at, 0.10f) }
                2 -> snare(outDrum, at)
                3 -> hat(outDrum, at, 0.13f)
                4 -> { kick(outDrum, at); snare(outDrum, at + spf / 2) }
                else -> {}
            }
        }

        Synth.normalize(outDrum, 0.30f)
        Synth.normalize(outBass, 0.34f)
        Synth.normalize(outLead, 0.36f)
        return arrayOf(outDrum, outBass, outLead)
    }

    // ---------------- 记谱解析 ----------------

    private fun parse(src: String): IntArray {
        val toks = tokens(src)
        val out = IntArray(toks.size)
        for (i in toks.indices) {
            val tk = toks[i]
            out[i] = when (tk) {
                "." -> REST
                "-" -> HOLD
                else -> midi(tk)
            }
        }
        return out
    }

    private fun parseDrums(src: String): IntArray {
        val toks = tokens(src)
        return IntArray(toks.size) {
            when (toks[it]) {
                "k" -> 1
                "s" -> 2
                "h" -> 3
                "K" -> 1
                "S" -> 2
                "ks" -> 4
                else -> 0
            }
        }
    }

    private fun tokens(src: String): List<String> =
        src.replace("\n", " ").split(Regex("\\s+")).filter { it.isNotEmpty() && it != "|" }

    /** "D5" / "F#4" / "Bb3" → MIDI */
    private fun midi(tk: String): Int {
        val letter = tk[0]
        var idx = 1
        var semi = 0
        if (idx < tk.length && (tk[idx] == '#' || tk[idx] == 'b')) {
            semi = if (tk[idx] == '#') 1 else -1
            idx++
        }
        val oct = tk.substring(idx).toIntOrNull() ?: 4
        val base = when (letter) {
            'C' -> 0
            'D' -> 2
            'E' -> 4
            'F' -> 5
            'G' -> 7
            'A' -> 9
            else -> 11
        }
        return (oct + 1) * 12 + base + semi
    }

    private fun kick(out: ShortArray, at: Int) {
        Synth.tone(out, at, 0.16f, 130f, 46f, 0.85f, 0, 0.002f, 0.09f)
        Synth.noise(out, at, 0.05f, 0.16f, 9f, 0.5f)
    }

    private fun snare(out: ShortArray, at: Int) {
        Synth.noise(out, at, 0.13f, 0.26f, 6f, 0.28f)
        Synth.tone(out, at, 0.07f, 240f, 170f, 0.15f, 2, 0.002f, 0.04f)
    }

    private fun hat(out: ShortArray, at: Int, amp: Float) {
        Synth.noise(out, at, 0.045f, amp, 13f, 0.06f)
    }
}
