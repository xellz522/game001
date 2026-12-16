package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.sin

class MenuScene(g: Game) : Scene(g) {
    private val snow = Snowfall(120)
    private var panel = 0
    private var t = 0f

    private val px: Float get() = (Layout.VW - 460f) / 2f

    private val bx: Float get() = (Layout.VW - bw) / 2f
    private val bw = 224f
    private val bh = 54f
    private val b1 = 296f
    private var b2 = 366f

    override fun enter() {
        g.audio.playSong("menu")
        g.audio.stopAllSfx()
        // 后台把三关的曲子都生成好，进关时无缝切换
        g.audio.prewarm("l1")
        g.audio.prewarm("l2")
        g.audio.prewarm("l3")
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
        Backdrop.hills(c, t, 492f)
        // 地面雪
        Gfx.rrect(c, -40f, 486f, Layout.VW + 80f, 120f, 60f, Pal.snowMid)
        Gfx.rrect(c, -40f, 500f, Layout.VW + 80f, 120f, 60f, Pal.snow)
        snow.draw(c)

        // 两侧灯笼
        Art.lantern(c, 150f, 120f, true, t, 1.5f)
        Art.lantern(c, Layout.VW - 150f, 120f, true, t + 0.7f, 1.5f)

        // 标题
        val bob = sin(t * 1.1f) * 4f
        Gfx.text(c, "雪 夜 春 节", Layout.VW / 2 + 2, 186f + bob + 3, 58f, 0x66000000.toInt())
        Gfx.text(c, "雪 夜 春 节", Layout.VW / 2, 186f + bob, 58f, Pal.goldHi)
        Gfx.text(c, "一个很治愈的冬天", Layout.VW / 2, 226f + bob, 17f, 0xCCBFD8FF.toInt())

        Ui.button(c, bx, b1, bw, bh, "开始游戏", true, t)
        Ui.button(c, bx, b2, bw, bh, "设 置", false, t)

        if (panel == 1) drawSettings(c)
    }

    private fun drawSettings(c: Canvas) {
        Gfx.rect(c, 0f, 0f, Layout.VW, Layout.VH, 0xAA000000.toInt())
        Ui.panel(c, px, 110f, 460f, 320f, 240)
        Gfx.text(c, "设 置", Layout.VW / 2, 158f, 26f, Pal.goldHi)

        drawVolumeRow(c, "音乐", 210f, g.save.musicVol) { g.save.musicVol = it; g.audio.musicVol = it }
        drawVolumeRow(c, "音效", 272f, g.save.sfxVol) { g.save.sfxVol = it; g.audio.sfxVol = it }

        val on = g.save.shake
        Gfx.text(c, "震屏", px + 30f, 346f, 19f, Pal.white, Paint.Align.LEFT)
        Ui.button(c, px + 250f, 322f, 130f, 40f, if (on) "开" else "关", on, t, true)
        Gfx.rrect(c, px + 30f, 368f, 400f, 4f, 2f, 0x33FFFFFF.toInt())

        Ui.button(c, px + 120f, 386f, 220f, 42f, "返 回", false, t, true)
    }

    private fun drawVolumeRow(c: Canvas, label: String, y: Float, v: Float, set: (Float) -> Unit) {
        Gfx.text(c, label, px + 30f, y + 8f, 19f, Pal.white, Paint.Align.LEFT)
        // 进度条
        Gfx.rrect(c, px + 100f, y - 2f, 180f, 12f, 6f, 0x44201A38.toInt())
        Gfx.rrect(c, px + 100f, y - 2f, 180f * v, 12f, 6f, Pal.gold)
        // 加减
        Ui.button(c, px + 300f, y - 12f, 38f, 34f, "-", false, t, true)
        Ui.button(c, px + 346f, y - 12f, 38f, 34f, "+", false, t, true)
    }

    override fun onDown(x: Float, y: Float) {
        if (panel == 1) {
            if (Ui.hit(px + 300f, 198f, 38f, 34f, x, y)) { setMusic(-0.1f); return }
            if (Ui.hit(px + 346f, 198f, 38f, 34f, x, y)) { setMusic(0.1f); return }
            if (Ui.hit(px + 300f, 260f, 38f, 34f, x, y)) { setSfx(-0.1f); return }
            if (Ui.hit(px + 346f, 260f, 38f, 34f, x, y)) { setSfx(0.1f); return }
            if (Ui.hit(px + 250f, 322f, 130f, 40f, x, y)) {
                g.save.shake = !g.save.shake
                g.fx.enabled = g.save.shake
                g.audio.play(g.audio.bank.click, 0.7f)
                return
            }
            if (Ui.hit(px + 120f, 386f, 220f, 42f, x, y) || !Ui.hit(px, 110f, 460f, 320f, x, y)) {
                panel = 0
                g.audio.play(g.audio.bank.click, 0.6f)
            }
            return
        }
        if (Ui.hit(bx, b1, bw, bh, x, y)) {
            g.audio.play(g.audio.bank.click, 0.8f)
            g.changeScene(LevelSelectScene(g))
            return
        }
        if (Ui.hit(bx, b2, bw, bh, x, y)) {
            g.audio.play(g.audio.bank.click, 0.7f)
            panel = 1
        }
    }

    private fun setMusic(d: Float) {
        var v = (g.save.musicVol + d).coerceIn(0f, 1f)
        v = Math.round(v * 10f) / 10f
        g.save.musicVol = v
        g.audio.musicVol = v
        g.audio.play(g.audio.bank.click, 0.6f)
    }

    private fun setSfx(d: Float) {
        var v = (g.save.sfxVol + d).coerceIn(0f, 1f)
        v = Math.round(v * 10f) / 10f
        g.save.sfxVol = v
        g.audio.sfxVol = v
        g.audio.play(g.audio.bank.click, 0.6f)
    }

    override fun onBack(): Boolean {
        if (panel != 0) { panel = 0; return true }
        return false
    }
}
