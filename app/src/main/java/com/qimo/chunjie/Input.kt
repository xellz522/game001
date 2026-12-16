package com.qimo.chunjie

/** 逻辑分辨率与固定 UI 布局，绘制与触摸共用同一套坐标 */
object Layout {
    /** 逻辑高度固定，宽度随屏幕比例变化（16:9 为 960，20:9 约 1200） */
    var VH = 540f
        private set
    var VW = 960f
        private set

    /** 左下虚拟摇杆 */
    var PAD_CX = 150f
        private set
    var PAD_CY = 436f
        private set
    var PAD_R = 118f
        private set
    var PAD_ARM = 50f
        private set

    /** 右下互动键 */
    var BTN_CX = 870f
        private set
    var BTN_CY = 448f
        private set
    var BTN_R = 52f
        private set

    /** 右上暂停键 */
    var PAUSE_X = 926f
        private set
    var PAUSE_Y = 28f
        private set
    var PAUSE_R = 18f
        private set

    /** 格子宽 */
    const val TILE = 40f

    /** 格子高（2.5D 俯视压缩，行高小于列宽） */
    const val TILE_H = 30f

    /** 按屏幕宽高比重新排布：拉宽视野而不是加黑边 */
    fun configure(width: Float, height: Float) {
        VH = 540f
        VW = if (width / height > 16f / 9f) VH * width / height else 960f
        PAD_CX = 150f
        PAD_CY = VH - 124f
        PAD_R = 118f
        PAD_ARM = 50f
        BTN_CX = VW - 90f
        BTN_CY = VH - 92f
        BTN_R = 52f
        PAUSE_X = VW - 34f
        PAUSE_Y = 28f
        PAUSE_R = 18f
    }
}

class Input {
    private val queue = ArrayDeque<Int>()

    private var padId = -1
    private var pdir = -1
    private var holdT = 0f
    private var repT = 0f

    val padDir: Int get() = if (padId >= 0) pdir else -1
    val padPressed: Boolean get() = padId >= 0

    private var btnId = -1
    var interactHeld = false
        private set
    private var interactEdge = false

    var padEnabled = false

    fun clear() {
        queue.clear()
        padId = -1; pdir = -1; holdT = 0f; repT = 0f
        btnId = -1; interactHeld = false; interactEdge = false
    }

    private fun push(d: Int) {
        if (queue.size < 3) queue.addLast(d)
    }

    /** 返回 true 表示该点被虚拟手柄吃掉 */
    fun down(id: Int, x: Float, y: Float): Boolean {
        if (!padEnabled) return false
        val dx = x - Layout.PAD_CX
        val dy = y - Layout.PAD_CY
        if (padId < 0 && dx * dx + dy * dy <= Layout.PAD_R * Layout.PAD_R) {
            padId = id
            pdir = -1
            holdT = 0f
            repT = 0f
            updateDir(x, y, true)
            return true
        }
        val bx = x - Layout.BTN_CX
        val by = y - Layout.BTN_CY
        val br = Layout.BTN_R * 1.3f
        if (btnId < 0 && bx * bx + by * by <= br * br) {
            btnId = id
            interactHeld = true
            interactEdge = true
            return true
        }
        return false
    }

    fun move(id: Int, x: Float, y: Float) {
        if (id == padId) updateDir(x, y, false)
    }

    fun up(id: Int) {
        if (id == padId) { padId = -1; pdir = -1 }
        if (id == btnId) { btnId = -1; interactHeld = false }
    }

    private fun updateDir(x: Float, y: Float, initial: Boolean) {
        val dx = x - Layout.PAD_CX
        val dy = y - Layout.PAD_CY
        val ax = kotlin.math.abs(dx)
        val ay = kotlin.math.abs(dy)
        // 中心死区：手指压在轮盘正中时的细微抖动不产生方向
        val dead = if (initial) 26f else 22f
        if (ax * ax + ay * ay < dead * dead) return
        // 换方向要越过中线一段余量，避免轻微抖动让角色原地乱转
        val margin = 16f
        var d = pdir
        if (d < 0) {
            d = if (ax > ay) (if (dx > 0) 1 else 3) else (if (dy > 0) 2 else 0)
        } else when (d) {
            1 -> if (dx < -margin) d = 3 else if (ay > ax + margin) d = if (dy > 0) 2 else 0
            3 -> if (dx > margin) d = 1 else if (ay > ax + margin) d = if (dy > 0) 2 else 0
            0 -> if (dy > margin) d = 2 else if (ax > ay + margin) d = if (dx > 0) 1 else 3
            2 -> if (dy < -margin) d = 0 else if (ax > ay + margin) d = if (dx > 0) 1 else 3
        }
        if (d != pdir) {
            pdir = d
            holdT = 0f
            repT = 0f
            push(d)
        }
    }

    fun tick(dt: Float) {
        if (padId >= 0) {
            holdT += dt
            if (holdT >= 0.18f) {
                repT += dt
                var guard = 0
                while (repT >= 0.14f && guard < 3) {
                    repT -= 0.14f
                    if (pdir >= 0) push(pdir)
                    guard++
                }
            }
        }
    }

    fun consumeDir(): Int = queue.removeFirstOrNull() ?: -1

    fun consumeInteract(): Boolean {
        if (interactEdge) { interactEdge = false; return true }
        return false
    }

    fun clearEdges() {
        interactEdge = false
        queue.clear()
    }
}
