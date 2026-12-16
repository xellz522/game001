package com.qimo.chunjie

import android.content.Context
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    val game: Game = Game(this)

    @Volatile private var running = false
    @Volatile private var hostPaused = false
    private var thread: Thread? = null

    init {
        holder.addCallback(this)
        isFocusable = true
        keepScreenOn = true
    }

    fun onHostPause() { hostPaused = true }

    fun onHostResume() { hostPaused = false }

    override fun surfaceCreated(h: SurfaceHolder) {
        startLoop()
    }

    override fun surfaceChanged(h: SurfaceHolder, format: Int, width: Int, height: Int) {
        game.resize(width, height)
    }

    override fun surfaceDestroyed(h: SurfaceHolder) {
        stopLoop()
    }

    private fun startLoop() {
        if (running) return
        running = true
        thread = Thread(this, "render").also { it.start() }
    }

    private fun stopLoop() {
        running = false
        try { thread?.join(600) } catch (e: InterruptedException) { }
        thread = null
    }

    override fun run() {
        var last = System.nanoTime()
        var acc = 0f
        val step = 1f / 60f
        while (running) {
            val now = System.nanoTime()
            var dt = (now - last) / 1_000_000_000f
            last = now
            if (dt > 0.2f) dt = 0.2f
            if (hostPaused) {
                acc = 0f
                try { Thread.sleep(32) } catch (e: InterruptedException) { }
                continue
            }
            acc += dt
            var guard = 0
            while (acc >= step && guard < 4) {
                game.update(step)
                acc -= step
                guard++
            }
            if (guard >= 4) acc = 0f

            var canvas: android.graphics.Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) game.draw(canvas)
            } catch (e: Exception) {
                // 忽略偶发的 surface 失效
            } finally {
                if (canvas != null) {
                    try { holder.unlockCanvasAndPost(canvas) } catch (e: Exception) { }
                }
            }

            val frameNs = System.nanoTime() - now
            val sleepMs = ((1_000_000_000L / 60L - frameNs) / 1_000_000L)
            if (sleepMs > 1) {
                try { Thread.sleep(sleepMs) } catch (e: InterruptedException) { }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        game.handleTouch(event)
        return true
    }
}
