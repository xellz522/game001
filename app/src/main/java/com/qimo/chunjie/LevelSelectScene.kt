package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.sin

class LevelSelectScene(g: Game) : Scene(g) {
    private val snow = Snowfall(70)
    private var t = 0f

    private val cardW = 250f
    private val cardH = 240f
    private val gap = 34f
    private val startX: Float get() = (Layout.VW - (cardW * 3 + gap * 2)) / 2f
    private val cardY = 190f

    private val names = arrayOf("雪地扫雷", "雪夜对联", "年兽来了")
    private val subs = arrayOf(
        "铲开积雪，翻出所有安全格",
        "把下联挂回对得上的上联旁",
        "用年货，把年兽请出场"
    )

    override fun enter() {
        g.audio.playSong("menu")
        t = 0f
    }

    override fun update(dt: Float) {
        t += dt
        snow.update(dt)
        g.input.consumeDir()
        g.input.consumeInteract()
    }

    override fun draw(c: Canvas) {
        Backdrop.sky(c, t)
        Backdrop.hills(c, t, 496f)
        Gfx.rrect(c, -40f, 496f, Layout.VW + 80f, 100f, 50f, Pal.snow)
        snow.draw(c)

        Gfx.text(c, "选 择 关 卡", Layout.VW / 2, 96f, 34f, Pal.goldHi)
        Gfx.text(c, "三个冬天的小故事", Layout.VW / 2, 126f, 15f, 0x99BFD8FF.toInt())

        for (i in 0 until 3) {
            drawCard(c, i)
        }

        drawBack(c)
    }

    private fun drawCard(c: Canvas, i: Int) {
        val x = startX + i * (cardW + gap)
        val y = cardY + sin(t * 1.4f + i * 0.8f) * 3f
        val unlocked = g.save.unlocked(i + 1)
        val stars = g.save.stars(i + 1)

        Gfx.rrect(c, x + 3, y + 6, cardW, cardH, 16f, 0x55000000.toInt())
        Gfx.rrect(c, x, y, cardW, cardH, 16f, if (unlocked) 0xF01A2342.toInt() else 0xF0121828.toInt())
        Gfx.rrectStroke(c, x, y, cardW, cardH, 16f, if (unlocked) 0x99FFCF5C.toInt() else 0x33FFFFFF.toInt(), 2f)

        // 编号
        Gfx.circle(c, x + 34, y + 34, 20f, if (unlocked) Pal.red else 0xFF2A3248.toInt())
        Gfx.text(c, "${i + 1}", x + 34, y + 42, 22f, if (unlocked) Pal.white else 0x66FFFFFF.toInt())

        Gfx.text(c, names[i], x + cardW / 2, y + 100, 24f, if (unlocked) Pal.white else 0x77FFFFFF.toInt())
        Gfx.text(c, subs[i], x + cardW / 2, y + 130, 12f, if (unlocked) 0xCCBFD8FF.toInt() else 0x55FFFFFF.toInt())

        if (unlocked) {
            Art.starRow(c, x + cardW / 2, y + 168, stars, 3, 12f)
            Gfx.text(c, if (stars > 0) "再来一次" else "点击开始", x + cardW / 2, y + 212, 13f, Pal.gold)
        } else {
            Gfx.text(c, "通关上一关解锁", x + cardW / 2, y + 176, 13f, 0x88FFFFFF.toInt())
            // 锁
            Gfx.rrect(c, x + cardW / 2 - 11, y + 196, 22f, 16f, 4f, 0x88FFCF5C.toInt())
            Gfx.circleStroke(c, x + cardW / 2, y + 196, 8f, 0x88FFCF5C.toInt(), 3f)
        }
    }

    private fun drawBack(c: Canvas) {
        Gfx.rrect(c, 26f, 18f, 108f, 40f, 10f, 0x99101830.toInt())
        Gfx.rrectStroke(c, 26f, 18f, 108f, 40f, 10f, 0x66FFCF5C.toInt(), 1.5f)
        Gfx.text(c, "← 返回", 80f, 45f, 16f, Pal.white)
    }

    override fun onDown(x: Float, y: Float) {
        if (Ui.hit(26f, 18f, 108f, 40f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.7f)
            g.changeScene(MenuScene(g))
            return
        }
        for (i in 0 until 3) {
            val cx = startX + i * (cardW + gap)
            if (Ui.hit(cx, cardY - 10f, cardW, cardH + 20f, x, y)) {
                if (g.save.unlocked(i + 1)) {
                    g.audio.play(g.audio.bank.click, 0.85f)
                    g.startLevel(i + 1)
                } else {
                    g.audio.play(g.audio.bank.wrong, 0.7f)
                    g.fx.text(cx + cardW / 2, cardY + 40f, "还没解锁", 16f, Pal.goldHi)
                }
                return
            }
        }
    }

    override fun onBack(): Boolean {
        g.changeScene(MenuScene(g))
        return true
    }
}
