package com.qimo.chunjie

import android.graphics.Canvas
import kotlin.math.abs
import kotlin.math.sin

object Art {

    private const val PI2 = 6.2831855f

    /**
     * 主角：红棉袄 + 金围巾 + 红帽子的小人
     * @param cx 脚底中心 x
     * @param feetY 脚底 y
     * @param facing 0 上 1 右 2 下 3 左
     * @param walk 0..1 行走相位，0 表示站立
     * @param arm 0..1 抬手程度（互动时）
     */
    fun player(c: Canvas, cx: Float, feetY: Float, facing: Int, walk: Float, arm: Float) {
        val bob = if (walk > 0f) sin(walk * PI2) * 1.2f else 0f
        val y = feetY + bob

        // 影子
        Gfx.rrect(c, cx - 11, feetY - 4, 22f, 7f, 4f, 0x33000000.toInt())

        // 腿
        val sw = if (walk > 0f) sin(walk * PI2) * 3.2f else 0f
        Gfx.rrect(c, cx - 7 + sw, y - 10, 6f, 10f, 2.5f, Pal.ink)
        Gfx.rrect(c, cx + 1 - sw, y - 10, 6f, 10f, 2.5f, Pal.ink)
        // 靴子
        Gfx.rrect(c, cx - 8 + sw, y - 4, 8f, 4f, 2f, Pal.redDark)
        Gfx.rrect(c, cx + 1 - sw, y - 4, 8f, 4f, 2f, Pal.redDark)

        // 棉袄
        Gfx.rrect(c, cx - 10, y - 27, 20f, 19f, 6f, Pal.red)
        Gfx.rrect(c, cx - 10, y - 27, 20f, 7f, 6f, Pal.redHi)
        // 盘扣
        Gfx.circle(c, cx, y - 18, 1.6f, Pal.gold)
        Gfx.circle(c, cx, y - 13, 1.6f, Pal.gold)

        // 手臂
        val raise = (arm * 10f)
        val la = if (facing == 1) raise else 0f
        val ra = if (facing == 3) raise else 0f
        Gfx.rrect(c, cx - 14, y - 25 - ra, 5f, 12f, 2.5f, Pal.red)
        Gfx.rrect(c, cx + 9, y - 25 - la, 5f, 12f, 2.5f, Pal.red)
        // 手
        Gfx.circle(c, cx - 11.5f, y - 13 - ra, 2.8f, Pal.skin)
        Gfx.circle(c, cx + 11.5f, y - 13 - la, 2.8f, Pal.skin)

        // 围巾
        Gfx.rrect(c, cx - 11, y - 29, 22f, 5f, 2.5f, Pal.gold)
        val flap = if (walk > 0f) sin(walk * PI2) * 3f else 0f
        Gfx.rrect(c, cx + 7.5f + flap, y - 28, 4.5f, 8f, 2f, Pal.goldHi)

        // 头
        Gfx.rrect(c, cx - 8.5f, y - 44, 17f, 16f, 6f, Pal.skin)
        // 帽子
        Gfx.rrect(c, cx - 9.5f, y - 48, 19f, 9f, 4f, Pal.red)
        Gfx.rect(c, cx - 9.5f, y - 41, 19f, 3f, Pal.snow)
        Gfx.circle(c, cx, y - 49, 3f, Pal.snow)

        // 五官
        when (facing) {
            0 -> { // 背对：只看到帽子
                Gfx.rrect(c, cx - 9.5f, y - 44, 19f, 6f, 3f, Pal.redDark)
            }
            2 -> { // 正面
                Gfx.rect(c, cx - 5.5f, y - 37, 2.6f, 3.4f, Pal.ink)
                Gfx.rect(c, cx + 2.9f, y - 37, 2.6f, 3.4f, Pal.ink)
                Gfx.rect(c, cx - 3f, y - 31, 6f, 1.8f, Pal.redDark)
                Gfx.circle(c, cx - 6.2f, y - 32.4f, 1.7f, 0x55FF7C8A.toInt())
                Gfx.circle(c, cx + 6.2f, y - 32.4f, 1.7f, 0x55FF7C8A.toInt())
            }
            1 -> { // 朝右
                Gfx.rect(c, cx + 1.5f, y - 37, 2.6f, 3.4f, Pal.ink)
                Gfx.rect(c, cx + 6.2f, y - 37, 2.2f, 3.4f, Pal.ink)
                Gfx.rect(c, cx + 3.5f, y - 31, 4.5f, 1.8f, Pal.redDark)
            }
            3 -> { // 朝左
                Gfx.rect(c, cx - 4.1f, y - 37, 2.6f, 3.4f, Pal.ink)
                Gfx.rect(c, cx - 8.4f, y - 37, 2.2f, 3.4f, Pal.ink)
                Gfx.rect(c, cx - 8f, y - 31, 4.5f, 1.8f, Pal.redDark)
            }
        }
    }

    /** 灯笼 */
    fun lantern(c: Canvas, cx: Float, cy: Float, lit: Boolean, t: Float, scale: Float = 1f) {
        val s = scale
        val sway = sin(t * 1.6f + cx * 0.05f) * 2f * s
        val x = cx + sway
        if (lit) {
            Gfx.glow(c, x, cy, 46f * s, 0xFFFFB347.toInt(), 6)
        }
        // 提绳
        Gfx.rect(c, x - 1f, cy - 26f * s, 2f, 6f * s, Pal.wood)
        // 顶盖
        Gfx.rrect(c, x - 7f * s, cy - 21f * s, 14f * s, 4f * s, 1.5f, Pal.gold)
        // 灯身
        val body = if (lit) Pal.redHi else 0xFFB43434.toInt()
        Gfx.rrect(c, x - 11f * s, cy - 17f * s, 22f * s, 24f * s, 9f * s, body)
        Gfx.rrect(c, x - 11f * s, cy - 17f * s, 7f * s, 24f * s, 9f * s, 0x33FFFFFF.toInt())
        // 竹骨
        Gfx.line(c, x - 3f * s, cy - 16f * s, x - 3f * s, cy + 6f * s, 0x55000000.toInt(), 1.4f)
        Gfx.line(c, x + 3f * s, cy - 16f * s, x + 3f * s, cy + 6f * s, 0x55000000.toInt(), 1.4f)
        // 底盖
        Gfx.rrect(c, x - 6f * s, cy + 6f * s, 12f * s, 4f * s, 1.5f, Pal.gold)
        // 流苏
        Gfx.rect(c, x - 1.5f, cy + 10f * s, 3f, 8f * s, Pal.gold)
        if (lit) {
            Gfx.circle(c, x, cy - 4f * s, 4f * s, 0xFFFFF0B0.toInt())
            Gfx.text(c, "福", x, cy + 0f * s + 3f, 7f * s, 0xFFFFE9A8.toInt())
        }
    }

    /** 鞭炮 */
    fun firecracker(c: Canvas, cx: Float, cy: Float, s: Float = 1f) {
        // 引线
        Gfx.line(c, cx, cy - 12f * s, cx + 5f * s, cy - 18f * s, Pal.woodHi, 2f)
        Gfx.circle(c, cx + 5f * s, cy - 18f * s, 2f * s, Pal.amber)
        // 主体
        Gfx.rrect(c, cx - 9f * s, cy - 12f * s, 18f * s, 22f * s, 3f * s, Pal.red)
        Gfx.rrect(c, cx - 9f * s, cy - 12f * s, 18f * s, 22f * s, 3f * s, Pal.red)
        // 金箍
        Gfx.rect(c, cx - 9f * s, cy - 6f * s, 18f * s, 3.5f * s, Pal.gold)
        Gfx.rect(c, cx - 9f * s, cy + 3f * s, 18f * s, 3.5f * s, Pal.gold)
        // 高光
        Gfx.rect(c, cx - 6f * s, cy - 10f * s, 2.5f * s, 18f * s, 0x44FFFFFF.toInt())
        // 底部
        Gfx.rrect(c, cx - 7f * s, cy + 9f * s, 14f * s, 4f * s, 1.5f, Pal.redDark)
    }

    /** 春联（竖幅） */
    fun couplet(c: Canvas, cx: Float, cy: Float, s: Float = 1f) {
        Gfx.rrect(c, cx - 8f * s, cy - 16f * s, 16f * s, 32f * s, 2f * s, Pal.red)
        Gfx.rrectStroke(c, cx - 8f * s, cy - 16f * s, 16f * s, 32f * s, 2f * s, Pal.gold, 1.6f * s)
        // 假装是字
        for (i in 0 until 4) {
            val yy = cy - 10f * s + i * 6.2f * s
            Gfx.rect(c, cx - 3f * s, yy, 6f * s, 1.6f * s, Pal.goldHi)
            Gfx.rect(c, cx - 2.2f * s, yy + 2.4f * s, 4.4f * s, 1.2f * s, 0xCCFFCF5C.toInt())
        }
    }

    /** 一横一竖的"福"字方块，用于地面装饰 */
    fun fuTile(c: Canvas, cx: Float, cy: Float, s: Float = 1f) {
        Gfx.rrect(c, cx - 9f * s, cy - 9f * s, 18f * s, 18f * s, 2f, Pal.redDark)
        Gfx.rrectStroke(c, cx - 9f * s, cy - 9f * s, 18f * s, 18f * s, 2f, Pal.gold, 1.4f)
        Gfx.text(c, "福", cx, cy + 5f * s, 11f * s, Pal.goldHi)
    }

    /**
     * 年兽：圆滚滚的橘红小怪兽
     * @param state 0 前进 1 眩晕 2 受击闪白 3 服了 4 逃跑
     */
    fun beast(c: Canvas, cx: Float, cy: Float, t: Float, state: Int, facingLeft: Boolean, walkT: Float) {
        val bob = if (state == 1) sin(t * 20f) * 1f else sin(walkT * PI2) * 2.2f
        val y = cy + bob
        val flip = if (facingLeft) -1f else 1f
        val bodyCol = if (state == 3) 0xFFE8A0A0.toInt() else Pal.orange
        val dark = 0xFF9E3A18.toInt()

        // 影子
        Gfx.rrect(c, cx - 26, cy + 24, 52f, 9f, 5f, 0x33000000.toInt())

        // 尾巴
        val tailSwing = sin(t * 4f) * 6f
        Gfx.rrect(c, cx + 22 * flip - 4, y - 6 + tailSwing * 0.3f, 10f, 6f, 3f, dark)
        Gfx.circle(c, cx + 30 * flip, y - 8 + tailSwing * 0.5f, 6f, Pal.amber)

        // 后腿
        val legSw = sin(walkT * PI2) * 4f
        Gfx.rrect(c, cx - 16 + legSw, y + 12, 11f, 15f, 4f, dark)
        Gfx.rrect(c, cx + 6 - legSw, y + 12, 11f, 15f, 4f, dark)

        // 身体
        Gfx.rrect(c, cx - 26, y - 20, 52f, 40f, 18f, bodyCol)
        // 肚皮
        Gfx.rrect(c, cx - 15, y - 6, 30f, 24f, 12f, 0xFFFFD9A8.toInt())
        // 背部刺
        Gfx.rrect(c, cx - 20, y - 16, 8f, 8f, 4f, dark)
        Gfx.rrect(c, cx - 6, y - 19, 8f, 8f, 4f, dark)
        Gfx.rrect(c, cx + 8, y - 16, 8f, 8f, 4f, dark)

        // 角
        Gfx.rrect(c, cx - 18 * flip - 5, y - 30, 9f, 14f, 4f, Pal.gold)
        Gfx.rrect(c, cx + 6 * flip - 5, y - 32, 9f, 14f, 4f, Pal.gold)

        // 眼睛
        val ex = 9f * flip
        if (state == 3) {
            // 服了：眯眼
            Gfx.line(c, cx + ex - 6, y - 10, cx + ex + 4, y - 10, Pal.ink, 2.4f)
            Gfx.line(c, cx + 4 - ex, y - 10, cx + 14 - ex, y - 10, Pal.ink, 2.4f)
        } else {
            Gfx.circle(c, cx + ex, y - 9, 7.5f, Pal.white)
            Gfx.circle(c, cx + ex + 2f * flip, y - 9, 4f, Pal.ink)
            Gfx.circle(c, cx + ex + 3.2f * flip, y - 10.5f, 1.4f, Pal.white)
            Gfx.circle(c, cx - ex, y - 9, 7.5f, Pal.white)
            Gfx.circle(c, cx - ex + 2f * flip, y - 9, 4f, Pal.ink)
            Gfx.circle(c, cx - ex + 3.2f * flip, y - 10.5f, 1.4f, Pal.white)
            // 眉毛
            Gfx.line(c, cx + ex - 6, y - 18, cx + ex + 5, y - 15, Pal.ink, 2.4f)
            Gfx.line(c, cx - ex - 5, y - 15, cx - ex + 6, y - 18, Pal.ink, 2.4f)
        }

        // 嘴与獠牙
        Gfx.rrect(c, cx - 10, y + 2, 20f, 9f, 4f, 0xFF6B1B12.toInt())
        Gfx.rect(c, cx - 6, y + 2, 3.5f, 5f, Pal.white)
        Gfx.rect(c, cx + 3, y + 2, 3.5f, 5f, Pal.white)

        // 腮红
        Gfx.circle(c, cx - 18, y + 1, 4f, 0x66FF6B6B.toInt())
        Gfx.circle(c, cx + 18, y + 1, 4f, 0x66FF6B6B.toInt())

        if (state == 1) {
            // 眩晕星星
            for (i in 0 until 3) {
                val a = t * 6f + i * 2.1f
                val sx = cx + kotlin.math.cos(a) * 22f
                val sy = y - 40 + sin(a) * 5f
                Gfx.star(c, sx, sy, 5f, Pal.goldHi, true)
            }
        }
    }

    /** 场边的门（年兽出口 / 玩家防线） */
    /**
     * 像素门楼：雪顶屋檐 + 暖红墙身 + 半开的朱红大门 + 门前台阶。
     * cx 为中轴，baseY 为门槛所在地面，h 为门楼总高。
     * 说明：现版本第三关已不放门楼，此函数作为备用的场景素材保留。
     */
    fun gate(c: Canvas, cx: Float, baseY: Float, h: Float, open: Boolean) {
        val w = h * 0.60f
        val bodyH = h * 0.70f
        val bodyTop = baseY - bodyH
        val roofH = h * 0.17f
        val roofY = bodyTop - roofH * 0.5f
        val doorW = w * 0.50f
        val doorH = bodyH * 0.62f
        val doorTop = baseY - bodyH * 0.08f - doorH
        val lx = cx - w / 2f
        val rx = cx + w / 2f

        // 地面投影
        Gfx.rrect(c, cx - w * 0.62f, baseY - h * 0.03f, w * 1.24f, h * 0.055f, h * 0.027f, 0x44000000)

        // 台阶
        Gfx.rrect(c, lx - w * 0.16f, baseY - h * 0.045f, w * 1.32f, h * 0.05f, 3f, 0xFFB9CBE4.toInt())
        Gfx.rrect(c, lx - w * 0.08f, baseY - h * 0.09f, w * 1.16f, h * 0.05f, 3f, 0xFFD3E0F4.toInt())

        // 墙身
        Gfx.rrect(c, lx, bodyTop, w, bodyH, 3f, 0xFF7F2724.toInt())
        Gfx.rrect(c, lx + 3f, bodyTop + 3f, w - 6f, bodyH - 6f, 2f, 0xFF9C332E.toInt())
        Gfx.rect(c, lx, baseY - h * 0.11f, w, 2f, 0xFF5C1A18.toInt())

        // 廊柱
        Gfx.rrect(c, lx - 2f, bodyTop + bodyH * 0.05f, 7f, bodyH * 0.93f, 2f, 0xFF5C1A18.toInt())
        Gfx.rrect(c, rx - 5f, bodyTop + bodyH * 0.05f, 7f, bodyH * 0.93f, 2f, 0xFF5C1A18.toInt())

        // 门洞
        val dx = cx - doorW / 2f
        Gfx.rrect(c, dx - 3f, doorTop - 3f, doorW + 6f, doorH + 3f, 4f, 0xFF33100E.toInt())
        Gfx.rrect(c, dx, doorTop, doorW, doorH, 3f, 0xFF241310.toInt())
        // 门里透出的暖光
        Gfx.glow(c, cx, doorTop + doorH * 0.58f, h * 0.20f, 0xFFFFC06A.toInt(), 3)
        if (open) {
            Gfx.glow(c, cx, doorTop + doorH * 0.55f, h * 0.55f, 0xFFFFB347.toInt(), 5)
        } else {
            // 两扇门微微向内开，门缝漏出暖光
            Gfx.rrect(c, dx, doorTop, doorW * 0.44f, doorH, 2f, 0xFFB03A2E.toInt())
            Gfx.rrect(c, cx + doorW * 0.06f, doorTop, doorW * 0.44f, doorH, 2f, 0xFFB03A2E.toInt())
            Gfx.rect(c, cx - doorW * 0.05f, doorTop, doorW * 0.10f, doorH, 0xFFFFC06A.toInt())
            Gfx.rrect(c, lx + 2f, doorTop - 2f, w - 4f, 3f, 1f, 0xFF5C1A18.toInt())
            // 门钉
            for (i in 0 until 2) for (j in 0 until 3) {
                val py = doorTop + doorH * 0.16f + j * doorH * 0.22f
                Gfx.circle(c, cx - doorW * 0.30f + i * doorW * 0.14f, py, 1.5f, Pal.gold)
                Gfx.circle(c, cx + doorW * 0.16f + i * doorW * 0.14f, py, 1.5f, Pal.gold)
            }
            // 门环
            Gfx.circle(c, cx - doorW * 0.12f, doorTop + doorH * 0.66f, 2.4f, Pal.gold)
            Gfx.circle(c, cx + doorW * 0.12f, doorTop + doorH * 0.66f, 2.4f, Pal.gold)
        }

        // 门额（红底金边 + 福字牌）
        Gfx.rrect(c, dx - 7f, doorTop - h * 0.10f, doorW + 14f, h * 0.075f, 2f, Pal.red)
        Gfx.rrectStroke(c, dx - 7f, doorTop - h * 0.10f, doorW + 14f, h * 0.075f, 2f, Pal.gold, 1f)
        Gfx.rrect(
            c, cx - h * 0.045f, doorTop - h * 0.098f, h * 0.09f, h * 0.07f, 1.5f, 0xFFD8352A.toInt()
        )
        Gfx.text(c, "福", cx, doorTop - h * 0.042f, h * 0.055f, Pal.goldHi)

        // 春联
        Gfx.rrect(c, lx - w * 0.02f - 9f, doorTop - h * 0.02f, 8f, doorH * 0.82f, 1.5f, Pal.red)
        Gfx.rrect(c, rx + w * 0.02f + 1f, doorTop - h * 0.02f, 8f, doorH * 0.82f, 1.5f, Pal.red)

        // 屋檐（雪顶 + 上翘檐角）
        Gfx.rrect(c, lx - w * 0.18f, roofY, w * 1.36f, roofH, roofH * 0.45f, 0xFF262B45.toInt())
        Gfx.rrect(c, lx - w * 0.20f, roofY - roofH * 0.20f, w * 1.40f, roofH * 0.36f, 3f, 0xFFEFF6FF.toInt())
        Gfx.rrect(c, lx - w * 0.27f, roofY - roofH * 0.50f, w * 0.13f, roofH * 0.55f, 2f, 0xFF262B45.toInt())
        Gfx.rrect(c, rx + w * 0.14f, roofY - roofH * 0.50f, w * 0.13f, roofH * 0.55f, 2f, 0xFF262B45.toInt())
        Gfx.rect(c, lx, bodyTop, w, 2.5f, 0x66000000)

        // 檐下两只小灯笼
        for (sx in listOf(cx - w * 0.42f, cx + w * 0.42f)) {
            Gfx.rect(c, sx - 0.7f, roofY + roofH * 0.9f, 1.4f, h * 0.05f, 0xFF6B4A2E.toInt())
            Gfx.glow(c, sx, roofY + roofH + h * 0.075f, h * 0.13f, 0xFFFF9A5A.toInt(), 3)
            Gfx.rrect(c, sx - h * 0.032f, roofY + roofH + h * 0.04f, h * 0.064f, h * 0.075f, 3f, 0xFFE0452F.toInt())
            Gfx.rect(c, sx - h * 0.034f, roofY + roofH + h * 0.038f, h * 0.068f, 1.5f, Pal.gold)
        }
    }

    /** 雪堆 */
    fun snowPile(c: Canvas, cx: Float, cy: Float, r: Float) {
        Gfx.rrect(c, cx - r, cy - r * 0.2f, r * 2, r * 0.9f, r * 0.5f, Pal.snowMid)
        Gfx.rrect(c, cx - r * 0.8f, cy - r * 0.55f, r * 1.6f, r * 0.8f, r * 0.4f, Pal.snow)
    }

    /** 松树 */
    fun pine(c: Canvas, cx: Float, baseY: Float, h: Float, t: Float) {
        val sway = sin(t * 1.2f + cx * 0.02f) * 1.5f
        Gfx.rect(c, cx - 3, baseY - h * 0.25f, 6f, h * 0.25f, Pal.wood)
        val layers = 3
        for (i in 0 until layers) {
            val ly = baseY - h * 0.22f - i * h * 0.24f
            val lw = h * (0.34f - i * 0.07f)
            val lh = h * 0.34f
            Gfx.rrect(c, cx - lw + sway, ly - lh, lw * 2, lh, lh * 0.4f, Pal.green)
            Gfx.rrect(c, cx - lw + sway, ly - lh, lw * 2, lh * 0.35f, lh * 0.3f, Pal.snow)
        }
        Gfx.circle(c, cx + sway, baseY - h - 2, 2.5f, Pal.redHi)
    }

    fun starRow(c: Canvas, cx: Float, y: Float, count: Int, total: Int, r: Float) {
        val gap = r * 2.6f
        val startX = cx - (total - 1) * gap / 2f
        for (i in 0 until total) {
            Gfx.star(c, startX + i * gap, y, r, if (i < count) Pal.gold else 0x55FFFFFF.toInt(), i < count)
        }
    }

    fun heart(c: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
        Gfx.circle(c, cx - s * 0.45f, cy - s * 0.3f, s * 0.55f, color)
        Gfx.circle(c, cx + s * 0.45f, cy - s * 0.3f, s * 0.55f, color)
        val p = android.graphics.Path()
        p.moveTo(cx - s, cy - s * 0.1f)
        p.lineTo(cx, cy + s * 0.95f)
        p.lineTo(cx + s, cy - s * 0.1f)
        p.close()
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        paint.color = color
        c.drawPath(p, paint)
    }
}
