package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Ui {

    fun panel(c: Canvas, x: Float, y: Float, w: Float, h: Float, alpha: Int = 205) {
        Gfx.rrect(c, x + 3, y + 5, w, h, 14f, 0x66000000.toInt())
        Gfx.rrect(c, x, y, w, h, 14f, (alpha shl 24) or 0x101830)
        Gfx.rrectStroke(c, x, y, w, h, 14f, 0x66FFCF5C.toInt(), 2f)
    }

    fun hit(x: Float, y: Float, w: Float, h: Float, px: Float, py: Float) =
        px >= x && px <= x + w && py >= y && py <= y + h

    fun button(
        c: Canvas, x: Float, y: Float, w: Float, h: Float, label: String,
        hot: Boolean, t: Float, small: Boolean = false
    ) {
        val pulse = if (hot) 0.5f + 0.5f * sin(t * 6f) else 0f
        Gfx.rrect(c, x + 2, y + 4, w, h, 12f, 0x66000000.toInt())
        val base = if (hot) 0xFFE23A3A.toInt() else 0xFF243052.toInt()
        Gfx.rrect(c, x, y, w, h, 12f, base)
        Gfx.rrectStroke(c, x, y, w, h, 12f, if (hot) Pal.goldHi else 0x88FFCF5C.toInt(), 2f)
        if (hot) {
            Gfx.rrectStroke(c, x - 3 - pulse * 3, y - 3 - pulse * 3, w + 6 + pulse * 6, h + 6 + pulse * 6, 15f, 0x55FFCF5C.toInt(), 2f)
        }
        Gfx.text(c, label, x + w / 2, y + h / 2 + (if (small) 6f else 8f), if (small) 17f else 21f, Pal.white)
    }

    fun dpad(c: Canvas, dir: Int, pressed: Boolean) {
        val cx = Layout.PAD_CX
        val cy = Layout.PAD_CY
        Gfx.circle(c, cx, cy, 88f, 0x33101830.toInt())
        Gfx.circleStroke(c, cx, cy, 88f, 0x44FFCF5C.toInt(), 2f)
        // 四向箭头
        for (d in 0 until 4) {
            val a = (d * 90f - 90f) * PI.toFloat() / 180f
            val ax = cx + cos(a) * 58f
            val ay = cy + sin(a) * 58f
            val on = pressed && dir == d
            val col = if (on) Pal.goldHi else 0xBBFFFFFF.toInt()
            val s = if (on) 1.15f else 1f
            val p = Path()
            val px = cos(a)
            val py = sin(a)
            val tx = -py
            val ty = px
            p.moveTo(ax + px * 17f * s, ay + py * 17f * s)
            p.lineTo(ax - px * 10f * s + tx * 15f * s, ay - py * 10f * s + ty * 15f * s)
            p.lineTo(ax - px * 10f * s - tx * 15f * s, ay - py * 10f * s - ty * 15f * s)
            p.close()
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.color = col
            c.drawPath(p, paint)
        }
        // 中心
        Gfx.circle(c, cx, cy, 16f, 0x55FFFFFF.toInt())
        Gfx.circleStroke(c, cx, cy, 16f, 0x88000000.toInt(), 2f)
    }

    fun interactButton(c: Canvas, state: Int, t: Float, label: String) {
        val cx = Layout.BTN_CX
        val cy = Layout.BTN_CY
        val r = Layout.BTN_R
        val pulse = 0.5f + 0.5f * sin(t * 5f)
        if (state == 2) {
            Gfx.glow(c, cx, cy, r + 34f + pulse * 12f, 0xFFFFB347.toInt(), 6)
        } else if (state == 1) {
            Gfx.glow(c, cx, cy, r + 14f, 0xFFFFCF5C.toInt(), 3)
        }
        Gfx.circle(c, cx, cy + 3f, r, 0x66000000.toInt())
        val bg = when (state) {
            2 -> 0xFFE23A3A.toInt()
            1 -> 0xFF7A4A2A.toInt()
            else -> 0xFF222C4A.toInt()
        }
        Gfx.circle(c, cx, cy, r, bg)
        val ring = when (state) {
            2 -> Pal.goldHi
            1 -> 0xAAFFCF5C.toInt()
            else -> 0x55FFFFFF.toInt()
        }
        Gfx.circleStroke(c, cx, cy, r - 2, ring, if (state == 2) 3.5f else 2f)
        if (state == 2) {
            Gfx.circleStroke(c, cx, cy, r + 6 + pulse * 8, (ring and 0x00FFFFFF.toInt()) or 0x66000000.toInt(), 2f)
        }
        // 手形图标
        val hx = cx
        val hy = cy - 12f
        Gfx.rrect(c, hx - 9, hy - 2, 18f, 15f, 5f, ring)
        Gfx.rrect(c, hx - 12, hy + 6, 6f, 9f, 3f, ring)
        Gfx.rrect(c, hx - 6, hy - 9, 4.5f, 12f, 2f, ring)
        Gfx.rrect(c, hx - 0.5f, hy - 12, 4.5f, 15f, 2f, ring)
        Gfx.rrect(c, hx + 5, hy - 8, 4.5f, 11f, 2f, ring)
        Gfx.text(c, label, cx, cy + 40f, 14f, if (state == 2) Pal.goldHi else 0xCCFFFFFF.toInt())
    }

    fun pauseIcon(c: Canvas, hot: Boolean = false) {
        val cx = Layout.PAUSE_X
        val cy = Layout.PAUSE_Y
        Gfx.circle(c, cx, cy, Layout.PAUSE_R, if (hot) 0xCC3A2A4A.toInt() else 0x66201A38.toInt())
        Gfx.circleStroke(c, cx, cy, Layout.PAUSE_R, 0x66FFCF5C.toInt(), 1.5f)
        Gfx.rrect(c, cx - 6.5f, cy - 8, 4f, 16f, 1.5f, Pal.white)
        Gfx.rrect(c, cx + 2.5f, cy - 8, 4f, 16f, 1.5f, Pal.white)
    }

    fun topBar(c: Canvas, title: String, sub: String) {
        Gfx.rrect(c, 18f, 10f, 400f, 40f, 10f, 0x99101830.toInt())
        Gfx.text(c, title, 34f, 38f, 20f, Pal.white, Paint.Align.LEFT)
        if (sub.isNotEmpty()) {
            Gfx.text(c, sub, 400f + 14f, 38f, 15f, 0xCCFFCF5C.toInt(), Paint.Align.LEFT)
        }
        pauseIcon(c)
    }

    /** 底部提示气泡 */
    fun toast(c: Canvas, text: String, y: Float, t: Float) {
        val w = Gfx.width(text, 16f) + 44f
        val x = (Layout.VW - w) / 2
        Gfx.rrect(c, x, y, w, 38f, 12f, 0xCC101830.toInt())
        Gfx.rrectStroke(c, x, y, w, 38f, 12f, 0x88FFCF5C.toInt(), 1.5f)
        Gfx.text(c, text, Layout.VW / 2, y + 26f, 16f, Pal.goldHi)
    }
}
