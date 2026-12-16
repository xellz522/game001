package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint

/**
 * 关卡开场的“电影镜头”：黑边 + 镜头缓推 + 角色走入（可选）+ 逐句台词。
 *
 * - 台词逐句打字机显示，点一下补全当前句，再点进入下一句
 * - 右上角「跳过 ▸」直接跳到规则卡
 * - 每次进入都会重播；点右上角「跳过 ▸」可以随时略过
 */
class CutsceneScene(
    g: Game,
    private val level: BoardScene,
    private val no: Int,
    private val speaker: String,
    private val lines: List<String>,
    private val walkSteps: Int = 0,
    private val onDone: () -> Unit
) : Scene(g) {

    private var t = 0f
    private var idx = 0
    private var shown = 0f
    private var zoomT = 0f
    private var pending = walkSteps
    private var nextStepAt = 0.50f
    private var ended = false

    /** Game.draw 用：镜头缩放与焦点 */
    val zoom: Float get() = 1f + 0.05f * ease((zoomT / 1.2f).coerceIn(0f, 1f))
    val focusX: Float get() = level.pxX()
    // 缩放焦点放在「角色到屏幕底边」的中段，推近时场地底边不会被裁掉
    val focusY: Float get() = (level.pxY() + Layout.VH) * 0.5f

    private fun ease(x: Float): Float = x * x * (3f - 2f * x)

    override fun update(dt: Float) {
        if (ended) return
        t += dt
        zoomT += dt

        // 角色从左侧走入
        if (pending > 0 && !level.moving && t >= nextStepAt) {
            if (level.scriptWalk(1, 0)) {
                pending--
                nextStepAt = t + 0.26f
            } else {
                pending = 0
            }
        }
        if (level.moving) level.update(dt)

        // 打字机
        val cur = lines[idx]
        if (shown < cur.length) shown = (shown + dt * 20f).coerceAtMost(cur.length.toFloat())
    }

    override fun draw(c: Canvas) {
        val vw = Layout.VW
        val vh = Layout.VH
        val k = ease((t / 0.45f).coerceIn(0f, 1f))

        // 轻微压暗 + 电影黑边
        Gfx.rect(c, 0f, 0f, vw, vh, 0x440A1020)
        val topBar = 26f * k
        val botBar = 14f * k
        Gfx.rect(c, 0f, 0f, vw, topBar, 0xF0000000.toInt())
        Gfx.rect(c, 0f, vh - botBar, vw, botBar, 0xF0000000.toInt())

        // 角色身上的柔光，让人物在暗景里更亮
        Gfx.glow(c, level.pxX(), level.pxY() + 8f, 64f, 0x66FFC06A, 5)

        // 台词卡（放屏幕上方，别挡住下半场的角色和场地）
        val a = ease((t / 0.6f).coerceIn(0f, 1f))
        if (a <= 0f) return
        val boxX = 54f
        val boxW = vw - 108f
        val boxH = 92f
        val boxY = 40f
        Gfx.rrect(c, boxX, boxY, boxW, boxH, 14f, ((a * 0xE0).toInt() shl 24) or 0x151F38)
        Gfx.rrectStroke(c, boxX, boxY, boxW, boxH, 14f, ((a * 0x66).toInt() shl 24) or 0xFFD27A, 1.5f)

        // 名牌
        val nameW = Gfx.width(speaker, 13f) + 34f
        Gfx.rrect(c, boxX + 18f, boxY - 13f, nameW, 26f, 13f, ((a * 0xE6).toInt() shl 24) or 0x8C1F1F)
        Gfx.circle(c, boxX + 32f, boxY, 5f, 0xFFFFD27A.toInt())
        Gfx.text(c, speaker, boxX + 42f, boxY + 4.5f, 13f, 0xFFFFE6B8.toInt(), Paint.Align.LEFT, (a * 255).toInt())

        // 正文
        val cur = lines[idx]
        val n = shown.toInt().coerceAtMost(cur.length)
        Gfx.text(c, cur.substring(0, n), boxX + 22f, boxY + 48f, 18f, 0xFFF4F8FF.toInt(), Paint.Align.LEFT, (a * 255).toInt())

        // 进度点
        for (i in lines.indices) {
            val on = i <= idx
            Gfx.circle(c, boxX + 24f + i * 12f, boxY + boxH - 16f, 3f, if (on) 0xFFFFD27A.toInt() else 0x55FFFFFF)
        }

        // 提示 / 继续
        if (n >= cur.length) {
            val blink = 0.55f + 0.45f * kotlin.math.sin(t * 4f)
            Gfx.text(
                c, if (idx == lines.lastIndex) "点击开始" else "点击继续 ▸",
                boxX + boxW - 20f, boxY + boxH - 12f, 12f, 0xFFFFE6B8.toInt(),
                Paint.Align.RIGHT, (blink * a * 255).toInt()
            )
        }

        // 跳过（右上角黑边里，不挡场地）
        val sw = 86f
        val sx = vw - sw - 12f
        val sy = 2f
        Gfx.rrect(c, sx, sy, sw, 22f, 11f, ((a * 0xCC).toInt() shl 24) or 0x101828)
        Gfx.text(c, "跳过 ▸", sx + sw / 2f, sy + 15f, 11f, 0xCCD8E6FF.toInt(), Paint.Align.CENTER, (a * 255).toInt())
    }

    override fun onDown(x: Float, y: Float) {
        if (ended) return
        val sw = 86f
        val sx = Layout.VW - sw - 12f
        if (x >= sx && x <= sx + sw && y >= 0f && y <= 26f) {
            g.audio.play(g.audio.bank.click, 0.7f)
            finish()
            return
        }
        val cur = lines[idx]
        if (shown < cur.length) {
            shown = cur.length.toFloat()
            g.audio.play(g.audio.bank.click, 0.4f)
            return
        }
        if (idx < lines.lastIndex) {
            idx++
            shown = 0f
            g.audio.play(g.audio.bank.click, 0.5f)
        } else {
            g.audio.play(g.audio.bank.click, 0.7f)
            finish()
        }
    }

    override fun onBack(): Boolean {
        finish()
        return true
    }

    private fun finish() {
        if (ended) return
        ended = true
        g.popOverlay()
        onDone()
    }
}
