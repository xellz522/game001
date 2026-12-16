package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * 第 2 关：对联配对。
 * 后墙上挂着三副上联，雪地里散着对应的下联；
 * 捡起下联，走到对得上的那副上联前按互动挂上去，三副都挂好即通关。
 */
class Level2Scene(g: Game) : BoardScene(g) {
    override val cols = 14
    override val rows = 6
    override val offX: Float get() = ((Layout.VW - cols * TILE) / 2f).coerceAtLeast(0f)
    override val offY: Float get() = 512f - rows * TILEH
    override val levelIndex = 2

    private val PAIRS = arrayOf(
        arrayOf("爆竹声声脆", "梅花点点红"),
        arrayOf("雪里江山美", "花间岁月新"),
        arrayOf("岁岁平安日", "年年如意春")
    )

    /** 上联挂的位置（后墙一行） */
    private val postX = intArrayOf(2, 6, 10)
    private val postY = 1

    /** 下联散落的格子 */
    private val scrollX = intArrayOf(3, 7, 11)
    private val scrollY = intArrayOf(3, 4, 2)
    /** 每个位置放哪一副的下联 */
    private val scrollPair = IntArray(3)

    private val alive = BooleanArray(3) { true }
    private val matched = BooleanArray(3) { false }

    private var carry = -1
    private var wrong = 0
    private var won = false
    private var winT = 0f
    private var t = 0f
    private var elapsed = 0f

    private var toastMsg = ""
    private var toastT = 0f

    private val rnd = Random(System.nanoTime())
    private val snow = Snowfall(70)

    override fun enter() {
        g.audio.playSong("l2")
        // 三个下联随机分配到三个位置
        val order = intArrayOf(0, 1, 2)
        order.shuffle(rnd)
        for (i in 0 until 3) scrollPair[i] = order[i]
        place(6, 4, 0)
        g.input.clearEdges()
        t = 0f
        if (g.fastRestart) {
            g.fastRestart = false
            Stats.startRun(2)
        } else {
            g.pushOverlay(
                CutsceneScene(
                    g, this, 2, "小福",
                    listOf(
                        "风把对联吹散了。",
                        "趁天还没黑，一副一副对回去——上联下联，可别挂反了。"
                    )
                ) { showIntro() }
            )
        }
    }

    private fun showIntro() {
        Stats.startRun(2)
        g.pushOverlay(
            IntroScene(
                g, 2, "雪夜对联",
                "把散落的下联，挂回对得上的上联下面",
                listOf(
                    "后墙挂着三副上联，雪地里躲着三副下联",
                    "走到下联旁按「拾起」，一次只能拿一副",
                    "走到对得上的上联前按「挂上」",
                    "三副都挂对就过年了"
                )
            )
        )
    }

    // ---------------- 地图查询 ----------------

    private fun postAt(x: Int, y: Int): Int {
        if (y != postY) return -1
        for (i in postX.indices) if (postX[i] == x) return i
        return -1
    }

    private fun scrollAt(x: Int, y: Int): Int {
        for (i in 0 until 3) {
            if (alive[i] && scrollX[i] == x && scrollY[i] == y) return i
        }
        return -1
    }

    override fun walkable(x: Int, y: Int): Boolean {
        if (x !in 1 until cols - 1 || y !in 1..4) return false
        if (postAt(x, y) >= 0) return false
        if (scrollAt(x, y) >= 0) return false
        return true
    }

    // ---------------- 互动 ----------------

    private fun tIdx(): Int {
        val tx = targetX()
        val ty = targetY()
        val p = postAt(tx, ty)
        if (p >= 0) return 10 + p
        val s = scrollAt(tx, ty)
        if (s >= 0) return s
        return -1
    }

    override fun interactState(): Int {
        if (won) return 0
        return if (tIdx() >= 0) 2 else 0
    }

    override fun interactLabel(): String = when {
        tIdx() >= 10 -> if (carry >= 0) "挂上" else "上联"
        tIdx() >= 0 -> "拾起"
        else -> "互动"
    }

    override fun onInteract() {
        if (won) return
        val k = tIdx()
        if (k < 0) return
        if (k >= 10) {
            val p = k - 10
            if (matched[p]) { say("这副已经挂好了呀"); return }
            if (carry < 0) { say("先捡一副下联再来"); return }
            if (carry == p) match(p) else wrongTry(p)
            return
        }
        // 捡下联
        if (carry >= 0) { say("先把手里的挂上去"); return }
        carry = scrollPair[k]
        alive[k] = false
        Stats.inc("pick")
        g.audio.play(g.audio.bank.pickup, 0.85f)
        val cx = cxOf(scrollX[k].toFloat())
        val cy = cyOf(scrollY[k].toFloat())
        g.fx.sparkle(cx, cy, 10, Pal.goldHi, 20f)
        g.fx.text(cx, cy - 26f, PAIRS[carry][1], 13f, Pal.goldHi)
        say("拿到了下联：「${PAIRS[carry][1]}」")
    }

    private fun match(p: Int) {
        matched[p] = true
        carry = -1
        Stats.inc("match_ok")
        val cx = cxOf(postX[p].toFloat())
        val cy = cyOf(postY.toFloat())
        g.audio.play(g.audio.bank.hitChime, 0.9f)
        g.fx.ring(cx, cy - 40f, 26, Pal.warmGlow, 150f, 4f, 0.6f)
        g.fx.sparkle(cx, cy - 40f, 14, Pal.warmGlow, 18f)
        g.fx.burst(cx, cy - 40f, 18, Pal.goldHi, 120f, 3.5f, 1.2f, 40f, round = false)
        g.fx.text(cx, cy - 100f, "对上了！", 17f, Pal.goldHi)
        if (matched.all { it }) {
            won = true
            winT = 0f
            g.audio.play(g.audio.bank.win, 0.9f)
            g.fx.firework(cxOf(4f), cyOf(1f) - 60f)
            g.fx.firework(cxOf(9f), cyOf(1f) - 80f)
            g.fx.burst(cxOf(6.5f), cyOf(2f), 30, Pal.goldHi, 200f, 4f, 1.4f, 30f)
        }
    }

    private fun wrongTry(p: Int) {
        wrong++
        Stats.inc("match_bad")
        val cx = cxOf(postX[p].toFloat())
        val cy = cyOf(postY.toFloat())
        g.audio.play(g.audio.bank.wrong, 0.7f)
        g.fx.text(cx, cy - 96f, "对不上", 15f, 0xFFFF9A8A.toInt())
        say("这副对不上，再找找")
    }

    private fun say(s: String) {
        toastMsg = s
        toastT = 2.4f
    }

    private fun stars(): Int = when {
        wrong == 0 -> 3
        wrong <= 2 -> 2
        else -> 1
    }

    // ---------------- 更新 ----------------

    override fun update(dt: Float) {
        t += dt
        snow.update(dt)
        if (toastT > 0f) toastT -= dt
        if (won) {
            winT += dt
            if (winT > 2.2f) {
                val s = stars()
                g.save.setStars(2, s)
                Stats.finish(s)
                g.pushOverlay(
                    ResultScene(
                        g, 2, s,
                        "三副对联都挂好了 · 用时 ${"%.1f".format(elapsed)} 秒 · 拿错 $wrong 次"
                    )
                )
                won = false
                winT = -999f
            }
            return
        }
        if (winT < -100f) return
        super.update(dt)
        elapsed += dt
    }

    // ---------------- 绘制 ----------------

    override fun draw(c: Canvas) {
        Backdrop.sky(c, t)
        Backdrop.city(c, t, offY - 6f)
        snow.draw(c)
        drawGround(c)
        drawPosts(c)
        drawScrolls(c)
        drawPlayer(c)
        if (g.cinematic) return
        drawHud(c)
        drawControls(c)
    }

    private fun drawGround(c: Canvas) {
        val w = cols * TILE
        val h = rows * TILEH
        val x = offX
        val y = offY
        Gfx.rrect(c, x - 46f, y + 26f, w + 92f, h + 46f, 26f, 0x33203058)
        Gfx.rrect(c, x - 34f, y - 12f, w + 68f, h + 46f, 22f, 0xFFA9BDDB.toInt())
        Gfx.rrect(c, x - 34f, y - 12f, w + 68f, h + 34f, 22f, 0xFFCBDCF4.toInt())
        Gfx.rrect(c, x - 26f, y - 18f, w + 52f, h + 26f, 20f, 0xFFE7F0FF.toInt())

        // 雪地上浅浅的格子线
        for (gy in 0 until rows) {
            for (gx in 0 until cols) {
                val px = x + gx * TILE
                val py = y + gy * TILEH
                if ((gx + gy) % 2 == 0) {
                    Gfx.rrect(c, px + 1f, py + 1f, TILE - 2f, TILEH - 4f, 6f, 0x0E3A4A78)
                }
                if ((gx * 7 + gy * 3) % 11 == 0) {
                    Gfx.circle(c, px + 11f, py + 12f, 1.4f, 0x66FFFFFF)
                }
            }
        }
    }

    /** 后墙的上联 + 空着的挂钩 */
    private fun drawPosts(c: Canvas) {
        for (p in 0 until 3) {
            val cx = cxOf(postX[p].toFloat())
            val cy = cyOf(postY.toFloat())
            val up = cy + 8f          // 横幅底边
            val hgt = 104f

            // 木柱
            Gfx.rect(c, cx - 3f, up - hgt - 8f, 6f, hgt + 14f, 0xFF6B4A2E.toInt())
            Gfx.rect(c, cx - 3f, up - hgt - 8f, 2f, hgt + 14f, 0xFF8A6440.toInt())

            // 上联（左）
            val bx = cx - 30f
            drawBanner(c, bx, up - hgt, 26f, hgt, PAIRS[p][0], "上", false, p, t)

            // 下联位置（右）
            if (matched[p]) {
                val glow = 0.5f + 0.5f * sin(t * 3f)
                Gfx.glow(c, cx + 17f, up - hgt / 2f, 40f, 0x44FFC864, 4)
                drawBanner(c, cx + 4f, up - hgt, 26f, hgt, PAIRS[p][1], "下", true, p, t + 1f)
                if (glow > 0f) Gfx.circle(c, cx + 17f, up + 2f, 2.5f, 0xFFFFE6A8.toInt())
            } else {
                Gfx.rrectStroke(c, cx + 4f, up - hgt, 26f, hgt, 4f, 0x55FFD8A0, 1.5f)
                Gfx.text(c, "下联", cx + 17f, up - hgt / 2f, 11f, 0x77FFD8A0.toInt())
            }
        }
    }

    private fun drawBanner(
        c: Canvas, x: Float, y: Float, w: Float, h: Float,
        text: String, seal: String, lit: Boolean, idx: Int, time: Float
    ) {
        val base = if (lit) 0xFFD23A3A.toInt() else 0xFFB32432.toInt()
        Gfx.rrect(c, x, y, w, h, 3f, 0xFF7A1220.toInt())
        Gfx.rrect(c, x + 1.5f, y + 1.5f, w - 3f, h - 3f, 2.5f, base)
        Gfx.rect(c, x + 3f, y + 3f, w - 6f, 2f, 0x33FFE6A8)
        // 竖排字
        val n = text.length
        val step = (h - 26f) / n
        for (i in 0 until n) {
            Gfx.text(
                c, text[i].toString(), x + w / 2f, y + 16f + i * step,
                if (n > 5) 11f else 13f, 0xFFFFF0D2.toInt()
            )
        }
        // 底部印章
        Gfx.rrect(c, x + w / 2f - 7f, y + h - 17f, 14f, 13f, 2f, 0xFFE8B24A.toInt())
        Gfx.text(c, seal, x + w / 2f, y + h - 6.5f, 9f, 0xFF6B1A12.toInt())
        // 顶部横杆
        Gfx.rrect(c, x - 3f, y - 4f, w + 6f, 4f, 2f, 0xFF8A6440.toInt())
        if (lit) {
            val bob = sin(time * 2f) * 1.5f
            Gfx.text(c, "✓", x + w / 2f, y - 12f + bob, 10f, 0xFF9CE8A8.toInt())
        }
    }

    private fun drawScrolls(c: Canvas) {
        for (i in 0 until 3) {
            if (!alive[i]) continue
            val cx = cxOf(scrollX[i].toFloat())
            val cy = cyOf(scrollY[i].toFloat())
            val bob = sin(t * 2.6f + i) * 1.6f
            // 影子
            Gfx.circle(c, cx, cy + 11f, 13f, 0x22000000)
            // 卷着的红纸
            Gfx.rrect(c, cx - 22f, cy - 5f + bob, 44f, 13f, 5f, 0xFF9E1B28.toInt())
            Gfx.rrect(c, cx - 22f, cy - 5f + bob, 44f, 5f, 5f, 0xFFD23A3A.toInt())
            Gfx.rrect(c, cx - 24f, cy - 7f + bob, 5f, 17f, 2f, 0xFFE8B24A.toInt())
            Gfx.rrect(c, cx + 19f, cy - 7f + bob, 5f, 17f, 2f, 0xFFE8B24A.toInt())
            Gfx.text(c, "下", cx, cy + 3f + bob, 9f, 0xFFFFE6A8.toInt())

            if (scrollAt(targetX(), targetY()) == i) {
                Gfx.rrectStroke(c, cx - 26f, cy - 12f, 52f, 24f, 6f, 0xAAFFD27A.toInt(), 2f)
            }
        }
    }

    private fun drawHud(c: Canvas) {
        Ui.topBar(c, "第 2 关  雪夜对联", "")
        val done = matched.count { it }
        Gfx.rrect(c, Layout.VW / 2f - 76f, 10f, 152f, 40f, 10f, 0x99101830.toInt())
        Gfx.text(c, "对联 $done / 3", Layout.VW / 2f, 38f, 16f, Pal.goldHi)
        Gfx.rrect(c, Layout.VW - 142f, 10f, 108f, 40f, 10f, 0x99101830.toInt())
        Gfx.text(c, "拿错 $wrong", Layout.VW - 88f, 38f, 14f, if (wrong > 0) 0xFFFF9A8A.toInt() else 0xCCFFFFFF.toInt())

        // 手上的下联
        val txt = if (carry >= 0) "手上：「${PAIRS[carry][1]}」" else "手上：空"
        Gfx.rrect(c, 18f, 58f, 210f, 30f, 10f, 0x99101830.toInt())
        Gfx.text(c, txt, 30f, 78f, 13f, if (carry >= 0) Pal.goldHi else 0x88FFFFFF.toInt(), align = Paint.Align.LEFT)

        // 面朝下联时，把字亮出来
        val s = scrollAt(targetX(), targetY())
        if (s >= 0 && toastT <= 0f) {
            Ui.toast(c, "「${PAIRS[scrollPair[s]][1]}」", offY - 112f, 3f)
        } else if (toastT > 0f) {
            Ui.toast(c, toastMsg, offY - 112f, toastT)
        } else if (carry >= 0) {
            Ui.toast(c, "走到对得上的上联前，按「挂上」", offY - 112f, 3f)
        } else {
            Ui.toast(c, "走到雪地里的下联旁，按「拾起」", offY - 112f, 3f)
        }
    }
}
