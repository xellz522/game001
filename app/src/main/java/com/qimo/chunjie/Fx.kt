package com.qimo.chunjie

import android.graphics.Canvas
import kotlin.math.abs
import kotlin.random.Random

class Particle {
    var alive = false
    var x = 0f; var y = 0f
    var vx = 0f; var vy = 0f
    var life = 0f; var max = 1f
    var size = 3f
    var color = 0
    var grav = 0f
    var drag = 0.98f
    var round = false
    var spin = 0f
}

class FloatText {
    var x = 0f; var y = 0f
    var text = ""
    var life = 0f; var max = 1f
    var size = 16f
    var color = 0
    var vy = -34f
}

/** 粒子池 + 漂浮文字 + 震屏 */
class Fx {
    val parts = Array(360) { Particle() }
    private var pCursor = 0
    val texts = ArrayList<FloatText>()
    private val textPool = Array(24) { FloatText() }
    private var tCursor = 0

    var shakeMag = 0f
    var shakeX = 0f
    var shakeY = 0f
    private var shakeT = 0f
    var enabled = true
    private val rnd = Random(System.nanoTime())

    fun clear() {
        for (p in parts) p.alive = false
        texts.clear()
        shakeMag = 0f; shakeX = 0f; shakeY = 0f
    }

    fun spawn(
        x: Float, y: Float, vx: Float, vy: Float, life: Float,
        size: Float, color: Int, grav: Float = 0f, drag: Float = 0.985f, round: Boolean = false
    ) {
        val p = parts[pCursor]
        pCursor = (pCursor + 1) % parts.size
        p.alive = true
        p.x = x; p.y = y; p.vx = vx; p.vy = vy
        p.life = life; p.max = life
        p.size = size; p.color = color; p.grav = grav; p.drag = drag
        p.round = round
        p.spin = rnd.nextFloat() * 6.28f
    }

    fun burst(
        x: Float, y: Float, n: Int, color: Int, speed: Float,
        size: Float = 4f, life: Float = 0.6f, grav: Float = 60f, round: Boolean = false
    ) {
        for (i in 0 until n) {
            val a = rnd.nextFloat() * 6.2831855f
            val sp = speed * (0.35f + rnd.nextFloat() * 0.85f)
            spawn(
                x, y,
                kotlin.math.cos(a) * sp, kotlin.math.sin(a) * sp - 20f,
                life * (0.6f + rnd.nextFloat() * 0.7f),
                size * (0.6f + rnd.nextFloat() * 0.8f),
                color, grav, 0.96f, round
            )
        }
    }

    fun ring(x: Float, y: Float, n: Int, color: Int, speed: Float, size: Float, life: Float) {
        for (i in 0 until n) {
            val a = i.toFloat() / n * 6.2831855f
            spawn(x, y, kotlin.math.cos(a) * speed, kotlin.math.sin(a) * speed, life, size, color, 0f, 0.94f, true)
        }
    }

    fun sparkle(x: Float, y: Float, n: Int, color: Int, radius: Float) {
        for (i in 0 until n) {
            val a = rnd.nextFloat() * 6.2831855f
            val r = rnd.nextFloat() * radius
            spawn(
                x + kotlin.math.cos(a) * r, y + kotlin.math.sin(a) * r,
                rnd.nextFloat() * 20f - 10f, -20f - rnd.nextFloat() * 30f,
                0.5f + rnd.nextFloat() * 0.5f, 2f + rnd.nextFloat() * 2f,
                color, -8f, 0.99f, true
            )
        }
    }

    fun firework(x: Float, y: Float) {
        val cols = intArrayOf(Pal.redHi, Pal.gold, Pal.goldHi, Pal.warmGlow, Pal.white, 0xFFFF9BD6.toInt(), 0xFF8BD8FF.toInt())
        val c = cols[rnd.nextInt(cols.size)]
        burst(x, y, 26, c, 210f, 4.5f, 1.5f, 55f, true)
        burst(x, y, 14, Pal.goldHi, 120f, 3f, 1.1f, 30f, true)
        shake(1.5f)
    }

    fun text(x: Float, y: Float, s: String, size: Float = 16f, color: Int = Pal.white) {
        val t = if (texts.size < 20) {
            val f = textPool[tCursor]
            tCursor = (tCursor + 1) % textPool.size
            texts.add(f)
            f
        } else texts[rnd.nextInt(texts.size)]
        t.x = x; t.y = y; t.text = s; t.size = size; t.color = color
        t.life = 1.1f; t.max = 1.1f
    }

    fun shake(mag: Float) {
        if (!enabled) return
        if (mag > shakeMag) shakeMag = mag
        shakeT = 0f
    }

    fun update(dt: Float) {
        for (p in parts) {
            if (!p.alive) continue
            p.life -= dt
            if (p.life <= 0f) { p.alive = false; continue }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += p.grav * dt
            val d = Math.pow(p.drag.toDouble(), dt * 60.0).toFloat()
            p.vx *= d; p.vy *= d
        }
        var i = texts.size - 1
        while (i >= 0) {
            val t = texts[i]
            t.life -= dt
            t.y += t.vy * dt
            t.vy *= 0.94f
            if (t.life <= 0f) texts.removeAt(i)
            i--
        }
        if (shakeMag > 0.05f) {
            shakeT += dt
            shakeMag *= Math.pow(0.0006, dt.toDouble()).toFloat()
            val a = shakeMag
            shakeX = (rnd.nextFloat() * 2f - 1f) * a
            shakeY = (rnd.nextFloat() * 2f - 1f) * a
        } else {
            shakeMag = 0f; shakeX = 0f; shakeY = 0f
        }
    }

    fun draw(c: Canvas) {
        val p = android.graphics.Paint()
        for (part in parts) {
            if (!part.alive) continue
            val a = (part.life / part.max).coerceIn(0f, 1f)
            p.color = part.color
            p.alpha = (a * 255f).toInt().coerceIn(0, 255)
            val s = part.size * (0.4f + a * 0.6f)
            if (part.round) {
                p.isAntiAlias = true
                c.drawCircle(part.x, part.y, s * 0.5f, p)
            } else {
                p.isAntiAlias = false
                c.drawRect(part.x - s * 0.5f, part.y - s * 0.5f, part.x + s * 0.5f, part.y + s * 0.5f, p)
            }
        }
        p.isAntiAlias = true
        p.textAlign = android.graphics.Paint.Align.CENTER
        p.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        for (t in texts) {
            val a = (t.life / t.max).coerceIn(0f, 1f)
            p.textSize = t.size
            p.color = t.color
            p.alpha = (a * 255f).toInt()
            c.drawText(t.text, t.x, t.y, p)
        }
    }
}
