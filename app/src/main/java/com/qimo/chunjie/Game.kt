package com.qimo.chunjie

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import kotlin.math.min

class Game(val view: GameView) {
    val ctx: Context get() = view.context
    val save = Save(view.context)
    val audio = Audio(view.context)
    val fx = Fx()
    val input = Input()

    var time = 0f

    private var scale = 1f
    private var offX = 0f
    private var offY = 0f
    private var fade = 0f

    lateinit var scene: Scene
    var overlay: Scene? = null

    /** 开场剧情镜头期间：关卡内的 HUD / 方向键 / 提示都先不画 */
    val cinematic: Boolean get() = overlay is CutsceneScene

    init {
        audio.musicVol = save.musicVol
        audio.sfxVol = save.sfxVol
        fx.enabled = save.shake
        audio.init()
        audio.prewarm("menu")
        scene = MenuScene(this)
        scene.enter()
    }

    fun resize(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        Layout.configure(w.toFloat(), h.toFloat())
        scale = min(w / Layout.VW, h / Layout.VH)
        offX = (w - Layout.VW * scale) / 2f
        offY = (h - Layout.VH * scale) / 2f
        android.util.Log.i("Qimo", "resize ${w}x$h scale=$scale off=$offX,$offY")
    }

    fun changeScene(s: Scene) {
        android.util.Log.i("Qimo", "scene -> " + s.javaClass.simpleName)
        scene.exit()
        scene = s
        input.clear()
        input.clearEdges()
        fx.clear()
        s.enter()
        fade = 1f
    }

    fun pushOverlay(s: Scene) {
        android.util.Log.i("Qimo", "overlay -> " + s.javaClass.simpleName)
        overlay?.exit()
        overlay = s
        input.clear()
        input.clearEdges()
        s.enter()
    }

    fun popOverlay() {
        android.util.Log.i("Qimo", "overlay closed")
        overlay?.exit()
        overlay = null
        input.clear()
        input.clearEdges()
    }

    fun togglePause() {
        if (overlay is PauseScene) {
            popOverlay()
        } else if (overlay == null) {
            pushOverlay(PauseScene(this))
        }
    }

    fun update(dt: Float) {
        time += dt
        input.tick(dt)
        val ov = overlay
        if (ov != null) ov.update(dt) else scene.update(dt)
        fx.update(dt)
        if (fade > 0f) fade -= dt * 3.2f
    }

    fun draw(c: Canvas) {
        c.drawColor(Pal.sky)
        if (scale <= 0f) return
        c.save()
        c.translate(offX + fx.shakeX * scale, offY + fx.shakeY * scale)
        c.scale(scale, scale)
        c.clipRect(0f, 0f, Layout.VW, Layout.VH)
        val cam = overlay as? CutsceneScene
        c.save()
        if (cam != null) c.scale(cam.zoom, cam.zoom, cam.focusX, cam.focusY)
        scene.draw(c)
        fx.draw(c)
        c.restore()
        overlay?.draw(c)
        if (fade > 0f) {
            val a = (fade * 255f).toInt().coerceIn(0, 255)
            Gfx.rect(c, 0f, 0f, Layout.VW, Layout.VH, (a shl 24))
        }
        c.restore()
    }

    private fun lx(x: Float) = (x - offX) / scale

    private fun ly(y: Float) = (y - offY) / scale

    fun handleTouch(e: MotionEvent) {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex
                onDown(e.getPointerId(i), lx(e.getX(i)), ly(e.getY(i)))
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until e.pointerCount) {
                    input.move(e.getPointerId(i), lx(e.getX(i)), ly(e.getY(i)))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                input.up(e.getPointerId(e.actionIndex))
            }
            MotionEvent.ACTION_CANCEL -> input.clear()
        }
    }

    private fun onDown(id: Int, x: Float, y: Float) {
        val ov = overlay
        if (ov != null) {
            ov.onDown(x, y)
            return
        }
        // 暂停键
        val dx = x - Layout.PAUSE_X
        val dy = y - Layout.PAUSE_Y
        if (dx * dx + dy * dy < (Layout.PAUSE_R * 1.8f) * (Layout.PAUSE_R * 1.8f)) {
            audio.play(audio.bank.click, 0.7f)
            pushOverlay(PauseScene(this))
            return
        }
        input.padEnabled = scene.usesPad
        if (scene.usesPad && input.down(id, x, y)) return
        scene.onDown(x, y)
    }

    /** 返回键；返回 true 表示已消费 */
    fun onBack(): Boolean {
        val ov = overlay
        if (ov != null) {
            if (ov.onBack()) return true
            popOverlay()
            return true
        }
        return scene.onBack()
    }

    fun startLevel(level: Int) {
        when (level) {
            1 -> changeScene(Level1Scene(this))
            2 -> changeScene(Level2Scene(this))
            3 -> changeScene(Level3Scene(this))
        }
    }

    /** 这一关是否从「重来 / 再来一次」直接进入（跳过开场镜头和规则卡） */
    var fastRestart = false

    fun restartLevel(level: Int) {
        fastRestart = true
        startLevel(level)
    }
}
