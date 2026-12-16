package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.sin

/**
 * 每关开始前的提示框：说明目标与操作，点「开始」后才真正开始。
 * 作为 overlay 压在本关上面，游戏本身暂停。
 */
class IntroScene(
    g: Game,
    val level: Int,
    val title: String,
    val goal: String,
    val lines: List<String>
) : Scene(g) {
    private var t = 0f
    private val pw = 560f
    // 高度随说明条数自适应，避免多一行就压到按钮
    private val ph: Float get() = 226f + (lines.size - 1) * 27f
    private val px: Float get() = (Layout.VW - pw) / 2f
    private val py = 118f
    private val bx: Float get() = Layout.VW / 2f - 88f

    override fun enter() {
        t = 0f
    }

    override fun update(dt: Float) {
        t += dt
        g.input.consumeDir()
        g.input.consumeInteract()
    }

    override fun draw(c: Canvas) {
        Gfx.rect(c, 0f, 0f, Layout.VW, Layout.VH, 0xCC050A18.toInt())
        val k = (t / 0.3f).coerceIn(0f, 1f)
        val y = py + (1f - k) * 16f
        Ui.panel(c, px, y, pw, ph, 245)

        // 顶部红条
        Gfx.rrect(c, px + 1.5f, y + 1.5f, pw - 3f, 54f, 18f, 0xFFB32432.toInt())
        Gfx.rect(c, px + 1.5f, y + 30f, pw - 3f, 25f, 0xFFB32432.toInt())
        Gfx.text(c, "第 $level 关", px + 34f, y + 35f, 14f, 0xFFFFD9A0.toInt(), Paint.Align.LEFT)
        Gfx.text(c, title, px + pw / 2f + 26f, y + 36f, 26f, 0xFFFFF3D6.toInt())

        // 目标
        val gb = sin(t * 1.6f) * 1.5f
        Gfx.rrect(c, px + 28f, y + 70f, pw - 56f, 40f, 10f, 0x33FFC864)
        Gfx.text(c, goal, px + pw / 2f, y + 96f + gb, 17f, Pal.goldHi)

        // 说明
        var ly = y + 136f
        for (s in lines) {
            Gfx.text(c, s, px + pw / 2f, ly, 15.5f, 0xE6E8F0FF.toInt())
            ly += 27f
        }

        Ui.button(c, bx, y + ph - 64f, 176f, 46f, "开 始", true, t)
    }

    override fun onDown(x: Float, y: Float) {
        if (Ui.hit(bx, py + ph - 62f, 176f, 46f, x, y)) {
            start()
            return
        }
        // 点面板外也等于开始，避免卡住
        if (!Ui.hit(px, py, pw, ph, x, y)) start()
    }

    private fun start() {
        g.audio.play(g.audio.bank.click, 0.8f)
        g.popOverlay()
    }

    override fun onBack(): Boolean {
        g.popOverlay()
        return true
    }
}
