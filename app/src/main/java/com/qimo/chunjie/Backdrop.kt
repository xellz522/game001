package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import kotlin.math.sin
import kotlin.random.Random

/** 夜空背景：渐变 + 月 + 星 + 远山 */
object Backdrop {
    private var shader: LinearGradient? = null
    private val p = Paint()
    private val rnd = Random(2024)
    private val N = 80f.toInt()
    private val sx = FloatArray(N) { rnd.nextFloat() * Layout.VW }
    private val sy = FloatArray(N) { rnd.nextFloat() * 330f }
    private val sr = FloatArray(N) { 0.7f + rnd.nextFloat() * 1.7f }
    private val sp = FloatArray(N) { rnd.nextFloat() * 6.28f }
    private val ss = FloatArray(N) { 0.5f + rnd.nextFloat() * 1.5f }

    fun sky(c: Canvas, t: Float) {
        if (shader == null) {
            shader = LinearGradient(
                0f, 0f, 0f, Layout.VH,
                intArrayOf(0xFF080D20.toInt(), Pal.sky2, 0xFF2B3A6E.toInt(), 0xFF3A4A7E.toInt()),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
            p.isAntiAlias = true
        }
        p.shader = shader
        c.drawRect(0f, 0f, Layout.VW, Layout.VH, p)
        p.shader = null

        for (i in 0 until N) {
            val a = (0.35f + 0.65f * (0.5f + 0.5f * sin(t * ss[i] + sp[i])))
            p.color = Pal.white
            p.alpha = (a * 200).toInt()
            c.drawCircle(sx[i], sy[i], sr[i], p)
        }
        p.alpha = 255

        // 月亮
        Gfx.glow(c, 812f, 96f, 96f, 0xFFBFD8FF.toInt(), 6)
        Gfx.circle(c, 812f, 96f, 30f, 0xFFF2F7FF.toInt())
        Gfx.circle(c, 802f, 88f, 5f, 0x33A0B8D8.toInt())
        Gfx.circle(c, 820f, 104f, 3.5f, 0x33A0B8D8.toInt())
        Gfx.circle(c, 818f, 86f, 2.5f, 0x33A0B8D8.toInt())
    }

    /**
     * 2.5D 关卡背景：像素风的雪夜楼群。
     * 远层剪影 + 近层沿街楼房（暖窗、雪顶、招牌），基线压在地面板后方。
     */
    fun city(c: Canvas, t: Float, baseY: Float = 300f) {
        // ---- 远层剪影 ----
        var x = -30f
        var i = 0
        while (x < Layout.VW + 40f) {
            val w = 58f + ((i * 37) % 52)
            val h = 46f + ((i * 61) % 96)
            val col = if (i % 2 == 0) 0xFF141E3A.toInt() else 0xFF172142.toInt()
            Gfx.rect(c, x, baseY - h, w, h, col)
            // 檐口要和楼体贴住，往上留 5px 会变成悬空的一条灰杠
            Gfx.rrect(c, x - 3f, baseY - h - 6f, w + 6f, 9f, 3f, 0xFF2A3860.toInt())
            val cols = (w / 22f).toInt()
            val rowN = (h / 24f).toInt()
            for (ry in 0 until rowN) for (rx in 0 until cols) {
                if ((i * 7 + ry * 3 + rx * 5) % 4 == 0) {
                    val a = if ((i + ry + rx) % 7 == 0) 0xC0 else 0x70
                    Gfx.rect(
                        c, x + 10f + rx * 22f, baseY - h + 12f + ry * 24f, 5f, 7f,
                        (a shl 24) or 0x00E8A85A
                    )
                }
            }
            x += w + 7f
            i++
        }

        // ---- 近层：沿街楼房 ----
        val near = arrayOf(
            floatArrayOf(-20f, 132f, 118f),
            floatArrayOf(120f, 96f, 86f),
            floatArrayOf(224f, 128f, 146f),
            floatArrayOf(360f, 104f, 96f),
            floatArrayOf(472f, 140f, 122f),
            floatArrayOf(620f, 100f, 88f),
            floatArrayOf(728f, 132f, 140f),
            floatArrayOf(868f, 110f, 100f)
        )
        for ((k, b) in near.withIndex()) {
            var nx = b[0]
            var nw = b[1]
            val nh = b[2]
            // 屏幕很宽时右侧补一栋，别留空
            if (nx > Layout.VW) continue
            if (nx + nw > Layout.VW + 20f) nw = Layout.VW + 20f - nx
            val top = baseY - nh
            // 楼体
            Gfx.rect(c, nx, top, nw, nh, 0xFF1F2B4E.toInt())
            Gfx.rect(c, nx, top, 6f, nh, 0xFF27355C.toInt())
            // 屋檐积雪
            Gfx.rrect(c, nx - 6f, top - 9f, nw + 12f, 12f, 5f, 0xFFEAF2FF.toInt())
            Gfx.rrect(c, nx - 6f, top - 9f, nw + 12f, 6f, 5f, 0xFFFFFFFF.toInt())
            // 窗户
            val cols = ((nw - 26f) / 34f).toInt().coerceAtLeast(1)
            val rowN = ((nh - 42f) / 40f).toInt().coerceAtLeast(1)
            for (ry in 0 until rowN) for (rx in 0 until cols) {
                val wx = nx + 16f + rx * 34f
                val wy = top + 22f + ry * 40f
                if (wy + 22f > baseY - 12f) continue
                val lit = (k * 5 + ry * 3 + rx * 7) % 5 != 0
                if (lit) {
                    Gfx.rect(c, wx, wy, 18f, 22f, 0xFFF0B45C.toInt())
                    Gfx.rect(c, wx, wy, 18f, 8f, 0xFFFFD894.toInt())
                    Gfx.rect(c, wx + 8f, wy, 2f, 22f, 0xFF1F2B4E.toInt())
                    Gfx.rect(c, wx, wy + 10f, 18f, 2f, 0xFF1F2B4E.toInt())
                } else {
                    Gfx.rect(c, wx, wy, 18f, 22f, 0xFF121A34.toInt())
                    Gfx.rect(c, wx, wy, 18f, 3f, 0xFF2A3860.toInt())
                }
                // 窗台雪
                Gfx.rect(c, wx - 2f, wy + 22f, 22f, 3f, 0xCCEAF2FF.toInt())
            }
            // 一层的门
            if (k % 2 == 0) {
                Gfx.rect(c, nx + nw / 2f - 15f, baseY - 44f, 30f, 44f, 0xFF8E1B2A.toInt())
                Gfx.rect(c, nx + nw / 2f - 11f, baseY - 40f, 22f, 40f, 0xFFC0303A.toInt())
                Gfx.text(c, "福", nx + nw / 2f, baseY - 18f, 15f, 0xFFFFE6A8.toInt())
            }
            // 招牌
            if (k % 3 == 1) {
                val sx = nx + nw - 34f
                Gfx.rect(c, sx, top + 14f, 16f, 62f, 0xFFB32432.toInt())
                val txt = if (k % 2 == 0) "茶" else "灯"
                Gfx.text(c, txt, sx + 8f, top + 40f, 13f, 0xFFFFE6A8.toInt())
            }
        }

        // ---- 屋檐下的灯笼串 ----
        val wireY = 78f
        Gfx.rect(c, 0f, wireY, Layout.VW, 1.5f, 0x55BFD8FF)
        var lx = 60f
        var n = 0
        while (lx < Layout.VW - 30f) {
            if (n % 3 == 1) {
                val sw = sin(t * 1.4f + n * 0.9f) * 3f
                Art.lantern(c, lx + sw, wireY + 26f, true, t + n, 0.55f)
            }
            lx += 96f
            n++
        }
    }

    fun hills(c: Canvas, t: Float, treeBase: Float = 372f) {
        // 远山
        Gfx.circle(c, 120f, 470f, 190f, 0xFF22305A.toInt())
        Gfx.circle(c, 420f, 500f, 230f, 0xFF1D2A50.toInt())
        Gfx.circle(c, 760f, 480f, 210f, 0xFF22305A.toInt())
        Gfx.circle(c, Layout.VW + 40f, 500f, 180f, 0xFF1D2A50.toInt())
        // 雪地上的松树：树根压在雪地边线上
        Art.pine(c, 46f, treeBase, 58f, t)
        Art.pine(c, 118f, treeBase - 4f, 44f, t)
        Art.pine(c, 204f, treeBase - 2f, 52f, t)
        Art.pine(c, 966f, treeBase - 3f, 48f, t)
        Art.pine(c, 1052f, treeBase, 60f, t)
        Art.pine(c, 1136f, treeBase - 5f, 40f, t)
    }
}

/** 飘雪 */
class Snowfall(n: Int = 90) {
    private val rnd = Random(System.nanoTime())
    private val x = FloatArray(n) { rnd.nextFloat() * Layout.VW }
    private val y = FloatArray(n) { rnd.nextFloat() * Layout.VH }
    private val v = FloatArray(n) { 18f + rnd.nextFloat() * 44f }
    private val r = FloatArray(n) { 1.2f + rnd.nextFloat() * 2.4f }
    private val ph = FloatArray(n) { rnd.nextFloat() * 6.28f }
    private val count = n
    var intensity = 1f

    fun update(dt: Float) {
        for (i in 0 until count) {
            y[i] += v[i] * dt
            x[i] += sin(ph[i] + y[i] * 0.01f) * 12f * dt
            if (y[i] > Layout.VH + 8) {
                y[i] = -8f
                x[i] = rnd.nextFloat() * Layout.VW
            }
            if (x[i] < -10) x[i] = Layout.VW + 10
            if (x[i] > Layout.VW + 10) x[i] = -10f
        }
    }

    fun draw(c: Canvas) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Pal.white
        for (i in 0 until count) {
            p.alpha = (70 * intensity * (0.5f + 0.5f * (r[i] / 3.6f))).toInt().coerceIn(0, 255)
            c.drawCircle(x[i], y[i], r[i], p)
        }
    }
}
