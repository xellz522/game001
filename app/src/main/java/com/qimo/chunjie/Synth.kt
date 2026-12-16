package com.qimo.chunjie

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** 极简软件合成器：所有声音在运行时生成 PCM，无素材文件 */
object Synth {
    const val SR = 44100

    fun mtof(m: Int): Float = (440.0 * 2.0.pow((m - 69) / 12.0)).toFloat()

    fun samples(dur: Float): Int = (dur * SR).toInt().coerceAtLeast(1)

    fun buf(dur: Float): ShortArray = ShortArray(samples(dur))

    private fun freq(t: Float, f0: Float, f1: Float): Float = if (f1 <= 0f) f0 else f0 + (f1 - f0) * t

    /**
     * 单音，带包络。
     * wave: 0 正弦 1 方波 2 三角 3 锯齿 4 方波+正弦混合(柔)
     */
    fun tone(
        out: ShortArray,
        start: Int,
        dur: Float,
        f0: Float,
        f1: Float = -1f,
        amp: Float = 0.3f,
        wave: Int = 0,
        attack: Float = 0.005f,
        release: Float = 0.03f,
        decay: Float = 0f,
        vib: Float = 0f,
        vibRate: Float = 5.5f
    ) {
        val n = samples(dur)
        if (start >= out.size) return
        val count = minOf(n, out.size - start)
        val aN = (attack * SR).toInt().coerceAtLeast(1)
        val rN = (release * SR).toInt().coerceAtLeast(1)
        var phase = 0f
        var vibPhase = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / n
            var env = 1f
            if (i < aN) env = i.toFloat() / aN
            val fromEnd = count - i
            if (fromEnd < rN) env *= fromEnd.toFloat() / rN
            if (decay > 0f) env *= exp(-decay * t * 6f)
            var f = freq(t, f0, f1)
            if (vib > 0f) {
                vibPhase += vibRate / SR * 6.2831855f
                f *= 1f + sin(vibPhase) * vib
            }
            phase += f / SR
            if (phase > 1f) phase -= 1f
            val w = when (wave) {
                1 -> if (phase < 0.5f) 1f else -1f
                2 -> 4f * abs(phase - 0.5f) - 1f
                3 -> 2f * phase - 1f
                4 -> (if (phase < 0.5f) 1f else -1f) * 0.6f + sin(phase * 6.2831855f) * 0.4f
                else -> sin(phase * 6.2831855f)
            }
            out[start + i] = (out[start + i] + (w * env * amp * 32767f)).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    /** 噪声，lp 为低通系数 0..1（越大越闷） */
    fun noise(
        out: ShortArray,
        start: Int,
        dur: Float,
        amp: Float = 0.3f,
        decay: Float = 3f,
        lp: Float = 0.2f,
        attack: Float = 0.002f
    ) {
        val n = samples(dur)
        if (start >= out.size) return
        val count = minOf(n, out.size - start)
        val rnd = Random(System.nanoTime())
        var state = 0f
        val aN = (attack * SR).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toFloat() / n
            var env = exp(-decay * t * 3f)
            if (i < aN) env *= i.toFloat() / aN
            val w = rnd.nextFloat() * 2f - 1f
            state += (w - state) * (1f - lp)
            out[start + i] = (out[start + i] + (state * env * amp * 32767f)).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    fun peak(b: ShortArray): Float {
        var m = 0
        for (v in b) { val a = abs(v.toInt()); if (a > m) m = a }
        return m / 32767f
    }

    fun normalize(b: ShortArray, target: Float) {
        val p = peak(b)
        if (p < 0.0001f) return
        val g = target / p
        for (i in b.indices) b[i] = (b[i] * g).toInt().coerceIn(-32768, 32767).toShort()
    }

    fun concat(vararg parts: ShortArray): ShortArray {
        var n = 0
        for (p in parts) n += p.size
        val out = ShortArray(n)
        var o = 0
        for (p in parts) { System.arraycopy(p, 0, out, o, p.size); o += p.size }
        return out
    }

    fun silence(dur: Float): ShortArray = ShortArray(samples(dur))

    fun mixInto(dst: ShortArray, src: ShortArray, offset: Int = 0) {
        for (i in src.indices) {
            val j = i + offset
            if (j >= dst.size) break
            dst[j] = (dst[j] + src[i]).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    /** 一声"叮"的灯笼音，五声音阶 */
    fun bell(midi: Int, dur: Float = 0.9f, amp: Float = 0.42f): ShortArray {
        val b = buf(dur)
        val f = mtof(midi)
        tone(b, 0, dur, f, -1f, amp, 0, 0.004f, 0.3f, 1.4f)
        tone(b, 0, dur, f * 2f, -1f, amp * 0.32f, 0, 0.004f, 0.25f, 2.4f)
        tone(b, 0, dur, f * 3.01f, -1f, amp * 0.14f, 0, 0.004f, 0.2f, 3.2f)
        return b
    }
}
