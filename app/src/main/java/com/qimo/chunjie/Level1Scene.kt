package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class Level1Scene(g: Game) : BoardScene(g) {
    override val cols = 8
    override val rows = 8
    override val offX: Float get() = ((Layout.VW - cols * TILE) / 2f).coerceAtLeast(0f)
    override val offY: Float get() = 512f - rows * TILEH
    override val levelIndex = 1

    private val N = cols * rows
    private val hidden = BooleanArray(N) { true }
    private val bomb = BooleanArray(N)
    private val num = IntArray(N)
    private val exploded = BooleanArray(N)
    private val flagged = BooleanArray(N)
    private val rnd = Random(System.nanoTime())
    private val snow = Snowfall(60)

    private var placed = false
    private var revealed = 0
    private var booms = 0
    private var flags = 0
    private var elapsed = 0f
    private var won = false
    private var winT = 0f
    private var t = 0f

    private val chainQ = ArrayDeque<Int>()
    private var chainT = 0f
    private var chainPitch = 0

    private var digCell = -1
    private var digT = 0f

    private var toastMsg = ""
    private var toastT = 0f

    private val total = 15
    private val safeTotal = N - total

    // 插旗按钮（互动键左侧）
    private val flagCX: Float get() = Layout.BTN_CX - 116f
    private val flagCY: Float get() = Layout.BTN_CY - 2f
    private val flagR = 34f

    override fun enter() {
        g.audio.playSong("l1")
        place(0, 4, 1)
        g.input.clearEdges()
        t = 0f
        if (g.fastRestart) {
            g.fastRestart = false
            Stats.startRun(1)
        } else {
            g.pushOverlay(
                CutsceneScene(
                    g, this, 1, "小福",
                    listOf(
                        "下雪了……明天就过年了。",
                        "先把院子里的雪扫开吧。就是雪底下还埋着炮仗，别一铲子给点着了。"
                    ),
                    walkSteps = 2
                ) { showIntro() }
            )
        }
    }

    private fun showIntro() {
        Stats.startRun(1)
        g.pushOverlay(
            IntroScene(
                g, 1, "雪地扫雷",
                "把院子里的雪扫开，找出所有安全格",
                listOf(
                    "走到雪块上按右下角「铲雪」，铲的是你脚下这一块",
                    "雪下埋着 15 串鞭炮，铲到不会失败，只会被弹开一格",
                    "翻开数字＝周围 8 格里的鞭炮数；翻到 0 会连锁化开",
                    "拿不准的格子按右下角小旗按钮，插旗做记号就不会忘",
                    "扫开全部安全格即可通关"
                )
            )
        )
    }

    override fun walkable(x: Int, y: Int) = x in 0 until cols && y in 0 until rows

    private fun idx(x: Int, y: Int) = y * cols + x

    private fun inBounds(x: Int, y: Int) = x in 0 until cols && y in 0 until rows

    // ---------------- 互动 ----------------

    override fun interactState(): Int {
        if (won) return 0
        if (!inBounds(gx, gy)) return 0
        return if (hidden[idx(gx, gy)]) 2 else 0
    }

    override fun interactLabel(): String {
        if (inBounds(gx, gy) && flagged[idx(gx, gy)]) return "已标记"
        return "铲雪"
    }

    override fun onInteract() {
        if (won) return
        // 铲脚底下这一块雪
        val tx = gx
        val ty = gy
        if (!inBounds(tx, ty)) return
        val i = idx(tx, ty)
        if (!hidden[i]) return
        if (flagged[i]) {
            say("先取消红旗再铲")
            g.audio.play(g.audio.bank.wrong, 0.5f)
            return
        }
        if (!placed) placeBombs(i)
        digCell = i
        digT = 0.24f
        Stats.inc("dig")
        g.audio.play(g.audio.bank.dig, 0.7f)
        val px = cxOf(tx.toFloat())
        val py = cyOf(ty.toFloat())
        g.fx.burst(px, py, 10, Pal.snow, 120f, 4f, 0.4f, 200f)
        if (bomb[i]) {
            Stats.inc("boom")
            hidden[i] = false
            explode(i)
        } else {
            revealOne(i, true)
            checkWin()
        }
    }

    override fun onDown(x: Float, y: Float) {
        if (won) return
        val dx = x - flagCX
        val dy = y - flagCY
        if (dx * dx + dy * dy <= (flagR * 1.45f) * (flagR * 1.45f)) {
            toggleFlag()
            return
        }
        super.onDown(x, y)
    }

    private fun toggleFlag() {
        val tx = targetX()
        val ty = targetY()
        if (!inBounds(tx, ty)) {
            say("走到雪块旁，面朝它再插旗")
            return
        }
        val i = idx(tx, ty)
        if (!hidden[i]) {
            say("这格已经翻开了")
            return
        }
        flagged[i] = !flagged[i]
        flags += if (flagged[i]) 1 else -1
        if (flagged[i]) Stats.inc("flag")
        g.audio.play(g.audio.bank.click, 0.8f)
        val cx = cxOf(tx.toFloat())
        val cy = cyOf(ty.toFloat())
        if (flagged[i]) g.fx.sparkle(cx, cy - 8f, 5, 0xFFFF8A7A.toInt(), 14f)
    }

    private fun say(s: String) {
        toastMsg = s
        toastT = 2.2f
    }

    // ---------------- 布雷 / 翻开 ----------------

    private fun placeBombs(first: Int) {
        placed = true
        val forbid = BooleanArray(N)
        val fx = first % cols
        val fy = first / cols
        for (dy in -1..1) for (dx in -1..1) {
            val nx = fx + dx
            val ny = fy + dy
            if (inBounds(nx, ny)) forbid[idx(nx, ny)] = true
        }
        val pool = ArrayList<Int>(N)
        for (i in 0 until N) if (!forbid[i]) pool.add(i)
        pool.shuffle(rnd)
        for (k in 0 until total) bomb[pool[k]] = true
        for (i in 0 until N) {
            if (bomb[i]) { num[i] = -1; continue }
            val cx = i % cols
            val cy = i / cols
            var cnt = 0
            for (dy in -1..1) for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val nx = cx + dx
                val ny = cy + dy
                if (inBounds(nx, ny) && bomb[idx(nx, ny)]) cnt++
            }
            num[i] = cnt
        }
    }

    private fun revealOne(i: Int, manual: Boolean) {
        if (i !in 0 until N) return
        if (!hidden[i]) return
        if (!manual) Stats.inc("chain")
        hidden[i] = false
        if (flagged[i]) { flagged[i] = false; flags-- }
        if (bomb[i]) return
        revealed++
        val cx = cxOf((i % cols).toFloat())
        val cy = cyOf((i / cols).toFloat())
        if (manual) {
            g.fx.burst(cx, cy, 12, Pal.snow, 110f, 4f, 0.45f, 160f)
        } else {
            g.fx.sparkle(cx, cy, 4, Pal.goldHi, 12f)
        }
        g.audio.play(g.audio.bank.chain[chainPitch % 16], if (manual) 0.5f else 0.34f)
        chainPitch++
        if (num[i] == 0) {
            for (dy in -1..1) for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val nx = i % cols + dx
                val ny = i / cols + dy
                if (inBounds(nx, ny)) {
                    val j = idx(nx, ny)
                    if (hidden[j] && !bomb[j]) chainQ.addLast(j)
                }
            }
        }
    }

    private fun explode(i: Int) {
        booms++
        exploded[i] = true
        val cx = cxOf((i % cols).toFloat())
        val cy = cyOf((i / cols).toFloat())
        g.audio.play(g.audio.bank.boom, 0.95f)
        g.fx.shake(9f)
        g.fx.burst(cx, cy, 26, Pal.redHi, 250f, 6f, 0.7f, 220f)
        g.fx.burst(cx, cy, 14, Pal.gold, 180f, 5f, 0.6f, 180f)
        g.fx.burst(cx, cy, 10, Pal.ink, 150f, 4f, 0.5f, 200f)
        g.fx.ring(cx, cy, 14, Pal.goldHi, 190f, 4f, 0.35f)
        g.fx.text(cx, cy - 26f, "！", 34f, Pal.redHi)
        val bx = gx - dirDX(facing)
        val by = gy - dirDY(facing)
        if (inBounds(bx, by)) teleport(bx, by)
        checkWin()
    }

    private fun checkWin() {
        if (won) return
        if (revealed >= safeTotal) {
            won = true
            winT = 0f
            g.audio.play(g.audio.bank.win, 0.85f)
            g.fx.burst(cxOf(gx.toFloat()), cyOf(gy.toFloat()), 30, Pal.goldHi, 200f, 5f, 1.2f, 60f)
        }
    }

    private fun stars(): Int = when {
        booms <= 1 -> 3
        booms == 2 -> 2
        else -> 1
    }

    override fun update(dt: Float) {
        t += dt
        snow.update(dt)
        if (toastT > 0f) toastT -= dt
        if (digT > 0f) digT -= dt
        if (won) {
            winT += dt
            if (winT > 1.5f) {
                val s = stars()
                g.save.setStars(1, s)
                Stats.finish(s)
                g.pushOverlay(
                    ResultScene(
                        g, 1, s,
                        "用时 ${"%.1f".format(elapsed)} 秒 · 踩到鞭炮 $booms 次 · 插旗 $flags 面"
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
        if (chainQ.isNotEmpty()) {
            chainT -= dt
            if (chainT <= 0f) {
                chainT = 0.042f
                val j = chainQ.removeFirst()
                if (hidden[j] && !bomb[j]) {
                    revealOne(j, false)
                    checkWin()
                }
            }
        } else {
            chainPitch = 0
        }
    }

    // ---------------- 绘制 ----------------

    override fun draw(c: Canvas) {
        Backdrop.sky(c, t)
        Backdrop.city(c, t, offY - 6f)
        snow.draw(c)

        drawGround(c)
        drawBoard(c)
        drawPlayer(c)
        if (g.cinematic) return
        drawHud(c)
        drawControls(c)
        drawFlagButton(c)
    }

    /** 2.5D 雪地台面：一块有厚度的雪台 */
    private fun drawGround(c: Canvas) {
        val w = cols * TILE
        val h = rows * TILEH
        val x = offX
        val y = offY
        Gfx.rrect(c, x - 46f, y + 26f, w + 92f, h + 46f, 26f, 0x33203058)
        Gfx.rrect(c, x - 34f, y - 12f, w + 68f, h + 46f, 22f, 0xFFA9BDDB.toInt())
        Gfx.rrect(c, x - 34f, y - 12f, w + 68f, h + 34f, 22f, 0xFFCBDCF4.toInt())
        Gfx.rrect(c, x - 26f, y - 18f, w + 52f, h + 26f, 20f, 0xFFE7F0FF.toInt())
    }

    private fun drawBoard(c: Canvas) {
        val bx = offX
        val by = offY
        val tw = TILE
        val th = TILEH

        for (i in 0 until N) {
            val cx = bx + (i % cols) * tw
            val cy = by + (i / cols) * th
            val tx = i % cols
            val ty = i / cols
            val isTarget = hidden[i] && tx == gx && ty == gy && !won

            // 格子侧面（厚度）
            Gfx.rrect(c, cx + 1.5f, cy + 3f, tw - 3f, th - 2f, 6f, 0xFFA9BDDB.toInt())

            if (hidden[i]) {
                Gfx.rrect(c, cx + 1.5f, cy + 1f, tw - 3f, th - 5f, 6f, 0xFFE4EDFB.toInt())
                Gfx.rrect(c, cx + 4f, cy + 3.5f, tw - 8f, 4f, 2f, 0xBBFFFFFF.toInt())
                Gfx.circle(c, cx + 10f, cy + 12f, 1.5f, 0xAAFFFFFF.toInt())
                if ((i * 37) % 5 == 0) Gfx.circle(c, cx + 27f, cy + 9f, 1.2f, 0xAAFFFFFF.toInt())
            } else if (exploded[i]) {
                Gfx.rrect(c, cx + 2.5f, cy + 2f, tw - 5f, th - 6f, 6f, 0xFF3B2A2A.toInt())
                Gfx.circle(c, cx + tw / 2f, cy + th / 2f - 1f, 10f, 0xFF241818.toInt())
                Gfx.circle(c, cx + tw / 2f, cy + th / 2f - 1f, 6f, 0xFF5A2222.toInt())
                Gfx.circle(c, cx + tw / 2f, cy + th / 2f - 1f, 3f, 0xFFFF7A45.toInt())
            } else {
                // 扫开后的地面：青灰石板，和积雪明显区分
                Gfx.rrect(c, cx + 2.5f, cy + 2f, tw - 5f, th - 6f, 6f, 0xFF4A5870.toInt())
                Gfx.rrect(c, cx + 4.5f, cy + 3.5f, tw - 9f, th - 9f, 5f, 0xFF5D6D86.toInt())
                Gfx.rect(c, cx + 6f, cy + th - 9f, tw - 12f, 1.5f, 0x33404B60.toInt())
                val n = num[i]
                if (n > 0) {
                    val col = when (n) {
                        1 -> 0xFF8FC0FF.toInt()
                        2 -> 0xFF7DE2AE.toInt()
                        3 -> 0xFFFF8E8E.toInt()
                        4 -> 0xFFC9A6FF.toInt()
                        else -> 0xFFFFB27A.toInt()
                    }
                    Gfx.text(c, "$n", cx + tw / 2f, cy + th / 2f + 7f, 19f, col)
                }
            }

            // 红旗
            if (flagged[i]) {
                val fx = cx + tw / 2f
                val fy = cy + th / 2f - 4f
                Gfx.rect(c, fx - 1f, fy - 12f, 2f, 15f, 0xFF6B4A2E.toInt())
                Gfx.rrect(c, fx + 1f, fy - 12f, 11f, 8f, 2f, 0xFFE0452F.toInt())
                Gfx.rect(c, fx + 1f, fy - 12f, 11f, 2f, 0xFFFF8A7A.toInt())
            }

            if (isTarget) {
                Gfx.rrectStroke(c, cx + 1f, cy + 1f, tw - 2f, th - 4f, 6f, 0xAAFFD27A.toInt(), 2f)
            }
        }

        // 铲雪动画
        if (digT > 0f && digCell >= 0) {
            val cx = bx + (digCell % cols) * tw + tw / 2f
            val cy = by + (digCell / cols) * th + th / 2f
            val k = 1f - digT / 0.24f
            val a = (255 * (1f - k)).toInt().coerceIn(0, 255)
            Gfx.rect(c, cx - 3f, cy - 4f - k * 8f, 6f, 20f, (a shl 24) or 0x9A6448)
            Gfx.rrect(c, cx - 8f, cy + 10f - k * 8f, 16f, 8f, 3f, (a shl 24) or 0xC8D0E0)
        }
    }

    private fun drawHud(c: Canvas) {
        Ui.topBar(c, "第 1 关  雪地扫雷", "")
        val remain = (safeTotal - revealed).coerceAtLeast(0)
        Gfx.rrect(c, Layout.VW / 2f - 76f, 10f, 152f, 40f, 10f, 0x99101830.toInt())
        Gfx.text(c, "剩余 $remain", Layout.VW / 2f, 38f, 16f, Pal.goldHi)
        Gfx.rrect(c, Layout.VW - 258f, 10f, 108f, 40f, 10f, 0x99101830.toInt())
        Gfx.text(c, "旗 $flags", Layout.VW - 204f, 38f, 15f, 0xFFFF9A8A.toInt())
        Gfx.rrect(c, Layout.VW - 142f, 10f, 108f, 40f, 10f, 0x99101830.toInt())
        Gfx.text(c, "雷 $booms", Layout.VW - 88f, 38f, 15f, if (booms > 0) 0xFFFF8A7A.toInt() else 0xCCFFFFFF.toInt())

        if (toastT > 0f) {
            Ui.toast(c, toastMsg, offY - 44f, toastT)
        } else if (!placed) {
            Ui.toast(c, "走到雪块上按「铲雪」；面朝雪块按「插旗」做记号", offY - 44f, 3f)
        } else if (won) {
            Ui.toast(c, "雪地扫干净啦！", offY - 44f, 3f)
        }
    }

    private fun drawFlagButton(c: Canvas) {
        val enabled = !won
        val a = if (enabled) 1f else 0.4f
        Gfx.circle(c, flagCX, flagCY, flagR, if (flags > 0) 0xDD2A1A2E.toInt() else 0xCC1A2238.toInt())
        Gfx.circleStroke(c, flagCX, flagCY, flagR, (0.6f * a * 255).toInt().shl(24) or 0x00FFD27A, 2f)
        Gfx.rect(c, flagCX - 1.5f, flagCY - 15f, 3f, 20f, 0xFF6B4A2E.toInt())
        Gfx.rrect(c, flagCX + 1.5f, flagCY - 15f, 14f, 10f, 3f, 0xFFE0452F.toInt())
        Gfx.rect(c, flagCX + 1.5f, flagCY - 15f, 14f, 2f, 0xFFFF8A7A.toInt())
        Gfx.text(c, "插旗", flagCX, flagCY + 32f, 10f, 0x99FFD9C8.toInt())
    }
}
