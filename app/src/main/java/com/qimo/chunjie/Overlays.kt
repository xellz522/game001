package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.sin

class PauseScene(g: Game) : Scene(g) {
    private var t = 0f
    private val lv: Int get() = g.scene.levelIndex

    private val bx: Float get() = Layout.VW / 2f - 96f
    private val bw = 192f
    private val bh = 44f

    override fun update(dt: Float) {
        t += dt
        g.input.consumeInteract()
        g.input.consumeDir()
    }

    override fun draw(c: Canvas) {
        Gfx.rect(c, 0f, 0f, Layout.VW, Layout.VH, 0xB3000000.toInt())
        Ui.panel(c, Layout.VW / 2f - 180f, 90f, 360f, 366f, 235)
        Gfx.text(c, "已 暂 停", Layout.VW / 2, 142f, 30f, Pal.goldHi)
        Gfx.text(c, "雪停了一会儿", Layout.VW / 2, 168f, 13f, 0x99BFD8FF.toInt())

        Ui.button(c, bx, 196f, bw, bh, "继 续", true, t)
        Ui.button(c, bx, 252f, bw, bh, "重开本关", false, t)
        Ui.button(c, bx, 308f, bw, bh, "回选关", false, t)
        Ui.button(c, bx, 364f, bw, bh, "回主菜单", false, t)
    }

    override fun onDown(x: Float, y: Float) {
        if (Ui.hit(bx, 196f, bw, bh, x, y) || !Ui.hit(Layout.VW / 2f - 180f, 90f, 360f, 366f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.7f)
            g.popOverlay()
            return
        }
        if (Ui.hit(bx, 252f, bw, bh, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.restartLevel(lv.coerceAtLeast(1))
            return
        }
        if (Ui.hit(bx, 308f, bw, bh, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.changeScene(LevelSelectScene(g))
            return
        }
        if (Ui.hit(bx, 364f, bw, bh, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.changeScene(MenuScene(g))
        }
    }

    override fun onBack(): Boolean {
        g.popOverlay()
        return true
    }
}

class ResultScene(
    g: Game,
    val level: Int,
    val stars: Int,
    val info: String
) : Scene(g) {
    private var t = 0f
    private val ox: Float get() = (Layout.VW - 960f) / 2f
    private var fired = false

    override fun enter() {
        t = 0f
        fired = false
        g.audio.stopMusic()
        g.audio.play(g.audio.bank.win, 0.8f)
    }

    override fun update(dt: Float) {
        t += dt
        g.input.consumeDir()
        g.input.consumeInteract()
        if (!fired && t > 0.6f) {
            fired = true
            val cx = Layout.VW / 2
            g.fx.firework(cx - 150f, 150f)
            g.fx.firework(cx + 140f, 120f)
        }
        if (t > 1.2f && t < 4.5f && (t * 1.5f).toInt() != ((t - dt) * 1.5f).toInt()) {
            g.fx.firework(
                Layout.VW * (0.15f + 0.7f * ((t * 37f) % 100f) / 100f),
                100f + 140f * ((t * 61f) % 100f) / 100f
            )
            g.audio.play(g.audio.bank.firework, 0.5f)
        }
    }

    override fun draw(c: Canvas) {
        Gfx.rect(c, 0f, 0f, Layout.VW, Layout.VH, 0x99000000.toInt())
        Ui.panel(c, 230f + ox, 74f, 500f, 392f, 240)
        val k = (t / 0.45f).coerceIn(0f, 1f)
        val scale = 0.85f + 0.15f * k
        Gfx.text(c, if (level >= 3) "全部通关啦！" else "通 关 啦", Layout.VW / 2, 138f, 34f * scale, Pal.goldHi)
        Gfx.text(c, info, Layout.VW / 2, 176f, 15f, 0xCCBFD8FF.toInt())
        Gfx.text(c, Stats.reportLine(), Layout.VW / 2, 201f, 11f, 0x99BFD8FF.toInt())

        // 星星逐个弹出
        for (i in 0 until 3) {
            val st = 0.35f + i * 0.22f
            val on = i < stars && t > st
            val pop = if (t > st) (1f + 0.35f * sin(((t - st) / 0.35f).coerceIn(0f, 1f) * Math.PI.toFloat())).toFloat() else 1f
            val sx = Layout.VW / 2 + (i - 1) * 74f
            if (!on) {
                Gfx.star(c, sx, 232f, 24f, 0x44FFFFFF.toInt(), false)
            } else {
                Gfx.glow(c, sx, 232f, 42f, 0xFFFFCF5C.toInt(), 4)
                Gfx.star(c, sx, 232f, 26f * pop, Pal.gold, true)
                Gfx.star(c, sx, 232f, 15f * pop, Pal.goldHi, true)
            }
        }

        Ui.button(c, 250f + ox, 292f, 140f, 46f, "再玩一次", false, t, true)
        if (level < 3) {
            Ui.button(c, 410f + ox, 292f, 140f, 46f, "下一关", true, t, true)
        } else {
            Ui.button(c, 410f + ox, 292f, 140f, 46f, "回主菜单", true, t, true)
        }
        Ui.button(c, 570f + ox, 292f, 140f, 46f, "回选关", false, t, true)

        Gfx.text(c, "点击继续", Layout.VW / 2, 404f, 12f, 0x77BFD8FF.toInt())
    }

    override fun onDown(x: Float, y: Float) {
        if (Ui.hit(250f + ox, 292f, 140f, 46f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.restartLevel(level)
            return
        }
        if (Ui.hit(410f + ox, 292f, 140f, 46f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            if (level < 3) g.startLevel(level + 1) else g.changeScene(MenuScene(g))
            return
        }
        if (Ui.hit(570f + ox, 292f, 140f, 46f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.changeScene(LevelSelectScene(g))
        }
    }

    override fun onBack(): Boolean {
        g.changeScene(LevelSelectScene(g))
        return true
    }
}

class FailScene(
    g: Game,
    val level: Int,
    val title: String,
    val message: String
) : Scene(g) {
    private var t = 0f
    private val ox: Float get() = (Layout.VW - 960f) / 2f

    override fun enter() {
        t = 0f
        g.audio.stopMusic()
        g.audio.play(g.audio.bank.lose, 0.75f)
    }

    override fun update(dt: Float) {
        t += dt
        g.input.consumeDir()
        g.input.consumeInteract()
    }

    override fun draw(c: Canvas) {
        Gfx.rect(c, 0f, 0f, Layout.VW, Layout.VH, 0xAA000000.toInt())
        Ui.panel(c, Layout.VW / 2f - 220f, 120f, 440f, 300f, 240)
        Gfx.text(c, title, Layout.VW / 2, 186f, 32f, Pal.goldHi)
        Gfx.text(c, message, Layout.VW / 2, 236f, 16f, 0xE6E8F0FF.toInt())
        Gfx.text(c, "别担心，年兽只是想拜个年", Layout.VW / 2, 268f, 13f, 0x99BFD8FF.toInt())

        Ui.button(c, 290f + ox, 316f, 170f, 46f, "再试一次", true, t, true)
        Ui.button(c, 500f + ox, 316f, 170f, 46f, "回选关", false, t, true)
    }

    override fun onDown(x: Float, y: Float) {
        if (Ui.hit(290f + ox, 316f, 170f, 46f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.restartLevel(level)
            return
        }
        if (Ui.hit(500f + ox, 316f, 170f, 46f, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.popOverlay()
            g.changeScene(LevelSelectScene(g))
        }
    }

    override fun onBack(): Boolean {
        g.changeScene(LevelSelectScene(g))
        return true
    }
}
