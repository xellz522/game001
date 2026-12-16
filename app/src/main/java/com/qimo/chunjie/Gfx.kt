package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

/** 全局配色：冬夜蓝紫 + 春节红金 + 暖光橙 */
object Pal {
    val sky      = 0xFF0B1026.toInt()
    val sky2     = 0xFF17224C.toInt()
    val sky3     = 0xFF243263.toInt()
    val snow     = 0xFFF0F5FF.toInt()
    val snowMid  = 0xFFCBD9F3.toInt()
    val snowDeep = 0xFF9BABD2.toInt()
    val snowShade= 0xFF7C8CB8.toInt()
    val ice      = 0xFFB7DEF3.toInt()
    val red      = 0xFFE23A3A.toInt()
    val redHi    = 0xFFFF6555.toInt()
    val redDark  = 0xFF8E1B2A.toInt()
    val gold     = 0xFFFFCF5C.toInt()
    val goldHi   = 0xFFFFEDB4.toInt()
    val warm     = 0xFFFFAE4A.toInt()
    val warmGlow = 0xFFFFD48C.toInt()
    val wood     = 0xFF6B4230.toInt()
    val woodHi   = 0xFF9A6448.toInt()
    val green    = 0xFF2C7A5B.toInt()
    val ink      = 0xFF120C22.toInt()
    val white    = 0xFFFFFFFF.toInt()
    val grey     = 0xFF6E7A9C.toInt()
    val purple   = 0xFF3B2A6B.toInt()
    val skin     = 0xFFFFD9B8.toInt()
    val blue     = 0xFF4C7BD9.toInt()
    val orange   = 0xFFF07A2B.toInt()
    val amber    = 0xFFFFA23A.toInt()
}

object Gfx {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    private val starPath = Path()

    fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawRect(x, y, x + w, y + h, fill)
    }

    fun rrect(c: Canvas, x: Float, y: Float, w: Float, h: Float, r: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawRoundRect(x, y, x + w, y + h, r, r, fill)
    }

    fun rrectStroke(c: Canvas, x: Float, y: Float, w: Float, h: Float, r: Float, color: Int, sw: Float) {
        fill.style = Paint.Style.STROKE
        fill.strokeWidth = sw
        fill.color = color
        c.drawRoundRect(x, y, x + w, y + h, r, r, fill)
        fill.style = Paint.Style.FILL
    }

    fun circle(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawCircle(cx, cy, r, fill)
    }

    fun circleStroke(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, sw: Float) {
        fill.style = Paint.Style.STROKE
        fill.strokeWidth = sw
        fill.color = color
        c.drawCircle(cx, cy, r, fill)
        fill.style = Paint.Style.FILL
    }

    fun line(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, w: Float) {
        fill.style = Paint.Style.STROKE
        fill.strokeWidth = w
        fill.strokeCap = Paint.Cap.ROUND
        fill.color = color
        c.drawLine(x1, y1, x2, y2, fill)
        fill.style = Paint.Style.FILL
    }

    fun text(
        c: Canvas,
        s: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        align: Paint.Align = Paint.Align.CENTER,
        alpha: Int = 255
    ) {
        txt.textSize = size
        txt.textAlign = align
        txt.color = color
        txt.alpha = alpha
        c.drawText(s, x, y, txt)
        txt.alpha = 255
    }

    fun width(s: String, size: Float): Float {
        txt.textSize = size
        return txt.measureText(s)
    }

    fun star(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, filled: Boolean) {
        starPath.reset()
        for (i in 0 until 10) {
            val ang = (-90f + i * 36f) * Math.PI.toFloat() / 180f
            val rad = if (i % 2 == 0) r else r * 0.44f
            val x = cx + cos(ang) * rad
            val y = cy + sin(ang) * rad
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        if (filled) {
            fill.style = Paint.Style.FILL
            fill.color = color
            c.drawPath(starPath, fill)
        } else {
            fill.style = Paint.Style.STROKE
            fill.strokeWidth = 2f
            fill.color = color
            c.drawPath(starPath, fill)
            fill.style = Paint.Style.FILL
        }
    }

    /** 柔和光晕：用若干同心圆近似径向渐变，避免每帧创建 RadialGradient */
    fun glow(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, steps: Int = 5) {
        fill.style = Paint.Style.FILL
        for (i in steps downTo 1) {
            val t = i.toFloat() / steps
            val a = (18 * (1f - t) * 8).toInt().coerceIn(0, 60)
            fill.color = (color and 0x00FFFFFF.toInt()) or (a shl 24)
            c.drawCircle(cx, cy, r * t, fill)
        }
    }
}
