package com.qimo.chunjie

import android.graphics.Canvas
import kotlin.math.abs
import kotlin.math.PI
import kotlin.math.sin

abstract class Scene(val g: Game) {
    open val usesPad: Boolean = false
    open val levelIndex: Int = 0
    open fun enter() {}
    open fun exit() {}
    open fun update(dt: Float) {}
    open fun draw(c: Canvas) {}
    open fun onDown(x: Float, y: Float) {}
    open fun onBack(): Boolean = false
}

/** 格子移动基类：单击走一格，按住连走，撞墙顿一下 */
abstract class BoardScene(g: Game) : Scene(g) {
    override val usesPad = true
    val TILE = Layout.TILE
    val TILEH = Layout.TILE_H

    abstract val cols: Int
    abstract val rows: Int
    abstract val offX: Float
    abstract val offY: Float

    var gx = 0
    var gy = 0
    var facing = 2
    var moving = false
    private var mvT = 0f
    private var sx = 0; private var sy = 0; private var ex = 0; private var ey = 0
    var curX = 0f
    var curY = 0f
    var bumpT = 0f
    var armT = 0f
    var steps = 0
    private var tx = -1
    private var ty = -1

    /** 点击地图：自动朝目标格走 */
    override fun onDown(x: Float, y: Float) {
        val cx = ((x - offX) / TILE).toInt()
        val cy = ((y - offY) / TILEH).toInt()
        if (cx in 0 until cols && cy in 0 until rows) {
            tx = cx; ty = cy
        }
    }

    fun cxOf(gxf: Float) = offX + (gxf + 0.5f) * TILE
    fun cyOf(gyf: Float) = offY + (gyf + 0.5f) * TILEH
    fun pxX() = cxOf(curX)
    fun pxY() = cyOf(curY)

    open fun walkable(x: Int, y: Int): Boolean = x in 0 until cols && y in 0 until rows
    open fun onStep() {}
    open fun onInteract() {}
    /** 互动键亮度：0 暗 1 微亮 2 亮 */
    open fun interactState(): Int = 0
    open fun interactLabel(): String = "互动"

    fun place(x: Int, y: Int, f: Int) {
        gx = x; gy = y; curX = x.toFloat(); curY = y.toFloat(); facing = f
        moving = false; bumpT = 0f; armT = 0f
    }

    fun dirDX(d: Int) = when (d) { 1 -> 1; 3 -> -1; else -> 0 }
    fun dirDY(d: Int) = when (d) { 0 -> -1; 2 -> 1; else -> 0 }
    fun targetX() = gx + dirDX(facing)
    fun targetY() = gy + dirDY(facing)

    /** 立即瞬移（撞墙后退、被推开） */
    fun teleport(x: Int, y: Int) {
        if (x !in 0 until cols || y !in 0 until rows) return
        gx = x; gy = y; curX = x.toFloat(); curY = y.toFloat()
        moving = false
    }

    /** 过场用：脚本驱动走一格（不查输入、不播音效），由调用方 update 推进 */
    fun scriptWalk(dx: Int, dy: Int): Boolean {
        val nx = gx + dx
        val ny = gy + dy
        if (!walkable(nx, ny)) return false
        facing = when {
            dx > 0 -> 1
            dx < 0 -> 3
            dy > 0 -> 2
            else -> 0
        }
        sx = gx; sy = gy; ex = nx; ey = ny
        mvT = 0f
        moving = true
        return true
    }

    override fun update(dt: Float) {
        val inp = g.input
        if (bumpT > 0) bumpT -= dt
        if (armT > 0) armT -= dt
        if (!moving) {
            val d = inp.consumeDir()
            if (d >= 0) {
                tx = -1; ty = -1
                facing = d
                val nx = gx + dirDX(d)
                val ny = gy + dirDY(d)
                if (walkable(nx, ny)) {
                    sx = gx; sy = gy; ex = nx; ey = ny
                    mvT = 0f
                    moving = true
                } else {
                    bumpT = 0.14f
                    g.audio.play(g.audio.bank.bump, 0.55f)
                }
            } else if (tx >= 0) {
                stepToward()
            }
        }
        if (moving) {
            mvT += dt / 0.105f
            val t = mvT.coerceAtMost(1f)
            val e = t * t * (3f - 2f * t)
            curX = sx + (ex - sx) * e
            curY = sy + (ey - sy) * e
            if (mvT >= 1f) {
                moving = false
                curX = ex.toFloat(); curY = ey.toFloat()
                gx = ex; gy = ey
                steps++
                onStep()
            }
        }
        if (inp.consumeInteract()) {
            armT = 0.2f
            onInteract()
        }
    }

    private fun stepToward() {
        val dx = tx - gx
        val dy = ty - gy
        if (dx == 0 && dy == 0) {
            tx = -1; ty = -1
            return
        }
        val hx = if (dx > 0) 1 else if (dx < 0) 3 else -1
        val vy = if (dy > 0) 2 else if (dy < 0) 0 else -1
        fun ok(d: Int) = d >= 0 && walkable(gx + dirDX(d), gy + dirDY(d))
        var pick = -1
        if (abs(dx) >= abs(dy)) {
            if (ok(hx)) pick = hx else if (ok(vy)) pick = vy
        } else {
            if (ok(vy)) pick = vy else if (ok(hx)) pick = hx
        }
        if (pick < 0) {
            tx = -1; ty = -1
            return
        }
        facing = pick
        val nx = gx + dirDX(pick)
        val ny = gy + dirDY(pick)
        if (nx == tx && ny == ty) {
            tx = -1; ty = -1
        }
        sx = gx; sy = gy; ex = nx; ey = ny
        mvT = 0f
        moving = true
    }

    fun drawPlayer(c: Canvas) {
        val px = pxX()
        val py = pxY()
        val k = if (bumpT > 0f) sin((1f - bumpT / 0.14f) * PI.toFloat()) * 4.5f else 0f
        val wx = px + dirDX(facing) * k
        val wy = py + dirDY(facing) * k * 0.8f
        val walk = if (moving) mvT.coerceIn(0f, 1f) else 0f
        val arm = if (armT > 0f) sin((1f - armT / 0.2f) * PI.toFloat()) else 0f
        Art.player(c, wx, wy + TILEH * 0.46f, facing, walk, arm)
    }

    fun drawControls(c: Canvas) {
        Ui.dpad(c, g.input.padDir, g.input.padPressed)
        val st = interactState()
        Ui.interactButton(c, st, g.time, interactLabel())
    }

    /** 返回键：回到关卡选择 */
    override fun onBack(): Boolean {
        g.changeScene(LevelSelectScene(g))
        return true
    }
}
