package com.qimo.chunjie

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class Level3Scene(g: Game) : BoardScene(g) {
    override val cols = 16
    override val rows = 6
    override val offX: Float get() = ((Layout.VW - cols * TILE) / 2f).coerceAtLeast(0f)
    override val offY: Float get() = 512f - rows * TILEH
    override val levelIndex = 3

    private val rnd = Random(System.nanoTime())
    private val snow = Snowfall(80)
    private var t = 0f
    private var elapsed = 0f

    // 年兽
    private var bx = 15f
    private var by = 2f
    private var bdx = -1
    private var bdy = 0
    private var bTimer = 0f
    private var hp = 100f
    private var state = 0 // 0 走 1 眩晕 2 闪白 3 服了 4 逃跑 5 消失
    private var stunT = 0f
    private var flashT = 0f
    private var surrenderT = 0f
    private var pushCd = 0f
    private var walkT = 0f

    private var won = false
    private var winT = 0f
    private var failed = false
    private var miss = 0
    private var toastMsg = ""
    private var toastT = 0f

    // 道具
    private class Item(val x: Int, val y: Int, val type: Int) {
        var alive = true
        var respawn = 0f
    }

    private val items = ArrayList<Item>()
    private var carrying = -1

    // 投掷物
    private class Shot(
        var x: Float, var y: Float,
        val dx: Float, val dy: Float,
        val type: Int
    ) {
        var dist = 0f
    }

    private val shots = ArrayList<Shot>()

    override fun enter() {
        place(2, 3, 1)
        g.audio.playSong("l3")
        g.input.clearEdges()
        bx = 12f; by = 2.5f; bdx = -1; bdy = 0; bTimer = 0f
        hp = 100f; state = 0; stunT = 0f; flashT = 0f; surrenderT = 0f; pushCd = 0f
        won = false; failed = false; winT = 0f; miss = 0
        carrying = -1
        items.clear()
        spawnAll(true)
        shots.clear()
        t = 0f
        elapsed = 0f
        android.util.Log.i("Qimo", "l3 off=$offX,$offY cols=$cols rows=$rows tileH=$TILEH player=$gx,$gy beast=$bx,$by")
        if (g.fastRestart) {
            g.fastRestart = false
            Stats.startRun(3)
        } else {
            g.pushOverlay(
                CutsceneScene(
                    g, this, 3, "小福",
                    listOf(
                        "咚咚咚——",
                        "年兽来了。它不咬人，就是有点冒失。",
                        "鞭炮、灯笼、春联……把它请回家吧。"
                    )
                ) { showIntro() }
            )
        }
    }

    private fun showIntro() {
        Stats.startRun(3)
        g.pushOverlay(
            IntroScene(
                g, 3, "年兽来了",
                "用鞭炮、春联、灯笼把年兽请出场",
                listOf(
                    "年兽慢悠悠地逛着，撞到你只会轻轻推一下",
                    "捡起鞭炮 / 春联 / 灯笼，一次只能拿一个",
                    "走到年兽跟前，面朝它按「使用」",
                    "打中 3 次，它就会服气地跑掉"
                )
            )
        )
    }

    // ---------------- 地图 ----------------

    override fun walkable(x: Int, y: Int): Boolean {
        if (x !in 1 until cols - 1) return false
        if (y !in 1..4) return false
        // 道具摆在雪地上，要走过去得先把它捡起来（不能踩过去）
        if (itemAt(x, y) != null) return false
        // 年兽挡路：走过去会顿一下并面朝它，正好按互动
        if (abs(x - bx) < 0.7f && abs(y - by) < 0.7f) return false
        return true
    }

    private fun tileOf(f: Float) = kotlin.math.floor(f).toInt()

    // ---------------- 道具 ----------------

    private fun spawnAll(initial: Boolean) {
        for (i in 0 until 4) {
            val pos = randomSpot()
            val type = if (i < 2) rnd.nextInt(0, 2) else rnd.nextInt(0, 3)
            items.add(Item(pos[0], pos[1], type))
        }
    }

    private fun randomSpot(): IntArray {
        repeat(60) {
            val x = rnd.nextInt(2, cols - 2)
            val y = rnd.nextInt(1, 5)
            if (abs(x - bx) < 3f && abs(y - by) < 3f) return@repeat
            if (abs(x - gx) < 1 && abs(y - gy) < 1) return@repeat
            for (it in items) {
                if (it.alive && it.x == x && it.y == y) return@repeat
            }
            return intArrayOf(x, y)
        }
        return intArrayOf(rnd.nextInt(2, cols - 2), rnd.nextInt(1, 5))
    }

    private fun itemAt(x: Int, y: Int): Item? {
        for (it in items) if (it.alive && it.x == x && it.y == y) return it
        return null
    }

    private fun damageCount(): Int {
        var n = 0
        for (it in items) if (it.alive && it.type != 2) n++
        if (carrying != -1 && carrying != 2) n++
        return n
    }

    override fun interactState(): Int {
        if (won || failed) return 0
        if (carrying >= 0) return if (beastInFront()) 2 else 1
        return if (itemAt(targetX(), targetY()) != null) 2 else 0
    }

    override fun interactLabel(): String = if (carrying >= 0) "使用" else "互动"

    private fun beastInFront(): Boolean {
        val tx = targetX()
        val ty = targetY()
        val dx = bx - tx
        val dy = by - ty
        return dx * dx + dy * dy <= 1.4f * 1.4f
    }

    override fun onInteract() {
        if (won || failed) return
        if (carrying >= 0) {
            if (beastInFront()) throwItem() else { toastMsg = "要面朝年兽才能用哦"; toastT = 2.4f }
            return
        }
        val it = itemAt(targetX(), targetY()) ?: return
        carrying = it.type
        it.alive = false
        it.respawn = 4f
        Stats.inc("pick")
        g.audio.play(g.audio.bank.pickup, 0.8f)
        val cx = cxOf(it.x.toFloat())
        val cy = cyOf(it.y.toFloat())
        g.fx.sparkle(cx, cy, 10, Pal.goldHi, 22f)
        g.fx.text(cx, cy - 30f, when (it.type) { 0 -> "鞭炮"; 1 -> "春联"; else -> "灯笼" }, 15f, Pal.goldHi)
    }

    private fun throwItem() {
        val type = carrying
        carrying = -1
        val sx = curX
        val sy = curY
        var dx = bx - sx
        var dy = by - sy
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        dx /= len
        dy /= len
        shots.add(Shot(sx, sy, dx, dy, type))
        armT = 0.2f
        g.audio.play(g.audio.bank.throwSfx, 0.75f)
    }

    // ---------------- 命中 ----------------

    private fun applyHit(s: Shot) {
        if (state == 3 || state == 4 || state == 5) return
        val stunned = state == 1
        var dmg = 0f
        var knock = 0f
        when (s.type) {
            0 -> { dmg = 40f; knock = 2f }
            1 -> { dmg = 25f; knock = 3f }
            else -> { dmg = 0f; knock = 0f }
        }
        if (stunned) dmg *= 1.5f
        hp -= dmg
        if (knock > 0f) {
            bx = (bx + s.dx * knock).coerceIn(1f, cols - 2f)
            by = (by + s.dy * knock).coerceIn(1f, 4f)
        }
        val px = cxOf(bx)
        val py = cyOf(by)

        when (s.type) {
            0 -> {
                Stats.inc("hit_fire")
                g.audio.play(g.audio.bank.hitBang, 0.95f)
                g.fx.shake(8f)
                g.fx.burst(px, py, 24, Pal.redHi, 240f, 5f, 0.7f, 160f)
                g.fx.burst(px, py, 12, Pal.gold, 170f, 4f, 0.6f, 120f)
                g.fx.ring(px, py, 16, Pal.goldHi, 220f, 4f, 0.4f)
                g.fx.text(px, py - 46f, "啪！", 24f, Pal.redHi)
            }
            1 -> {
                Stats.inc("hit_couplet")
                g.audio.play(g.audio.bank.hitPaper, 0.9f)
                g.fx.shake(4f)
                g.fx.burst(px, py, 22, Pal.white, 150f, 4f, 1.4f, 60f, round = false)
                g.fx.burst(px, py, 14, Pal.goldHi, 130f, 4f, 1.6f, 55f, round = false)
                g.fx.text(px, py - 46f, "逃！", 22f, Pal.goldHi)
            }
            else -> {
                Stats.inc("hit_lantern")
                g.audio.play(g.audio.bank.hitChime, 0.85f)
                g.fx.burst(px, py, 18, Pal.warmGlow, 110f, 4f, 1.0f, 10f)
                g.fx.ring(px, py, 30, Pal.warmGlow, 180f, 4f, 0.7f)
                g.fx.text(px, py - 46f, "愣住", 20f, Pal.warmGlow)
                stunT = 2f
                state = 1
                if (hp <= 0f) hp = 1f
                return
            }
        }

        if (hp <= 0f) {
            hp = 0f
            state = 3
            surrenderT = 1.6f
            g.audio.play(g.audio.bank.fule, 0.9f)
        } else {
            state = 2
            flashT = 0.18f
        }
    }

    // ---------------- 更新 ----------------

    private fun pickDir() {
        if (rnd.nextFloat() < 0.6f) {
            val dx = (curX - bx)
            val dy = (curY - by)
            if (abs(dx) > abs(dy)) {
                bdx = if (dx > 0) 1 else -1
                bdy = 0
            } else {
                bdx = 0
                bdy = if (dy > 0) 1 else -1
            }
        } else {
            when (rnd.nextInt(4)) {
                0 -> { bdx = 1; bdy = 0 }
                1 -> { bdx = -1; bdy = 0 }
                2 -> { bdx = 0; bdy = 1 }
                else -> { bdx = 0; bdy = -1 }
            }
        }
        bTimer = 0.7f + rnd.nextFloat() * 0.9f
    }

    private fun updateBeast(dt: Float) {
        when (state) {
            0 -> {
                walkT += dt
                bTimer -= dt
                if (bTimer <= 0f) pickDir()
                val sp = if (hp < 50f) 0.6f else 0.5f
                bx += bdx * sp * dt
                by += bdy * sp * dt
                if (by < 1f || by > 4f) { by = by.coerceIn(1f, 4f); bdy = -bdy }
                if (bx > cols - 2f) { bx = cols - 2f; pickDir() }
                if (bx <= 1.15f) {
                    // 治愈向：年兽走到门口只会掉头，不会判负
                    bx = 1.5f
                    pickDir()
                }
            }
            1 -> {
                stunT -= dt
                if (stunT <= 0f) { state = 0; bTimer = 0f }
            }
            2 -> {
                flashT -= dt
                if (flashT <= 0f) state = if (stunT > 0f) 1 else 0
            }
            3 -> {
                surrenderT -= dt
                if (surrenderT <= 0f) { state = 4; g.audio.play(g.audio.bank.roar, 0.7f) }
            }
            4 -> {
                bx += 7f * dt
                walkT += dt * 4f
                if (bx > cols + 2f) {
                    state = 5
                    won = true
                    winT = 0f
                    g.audio.play(g.audio.bank.firework, 0.95f)
                    g.fx.firework(cxOf(cols - 1f), cyOf(by) - 20f)
                    g.fx.firework(cxOf(cols - 4f), cyOf(by) - 50f)
                    g.fx.burst(cxOf(cols - 1f), cyOf(by), 34, Pal.goldHi, 230f, 5f, 1.6f, 40f)
                }
            }
        }
    }

    private fun failLevel() {
        if (failed || won) return
        failed = true
        g.audio.play(g.audio.bank.roar, 0.9f)
        g.audio.play(g.audio.bank.lose, 0.8f)
        g.fx.shake(6f)
        g.pushOverlay(FailScene(g, 3, "年兽进门啦", "它其实只是想拜个年～再试一次吧"))
    }

    private fun stars(): Int = when {
        miss <= 1 -> 3
        miss <= 3 -> 2
        else -> 1
    }

    override fun update(dt: Float) {
        t += dt
        snow.update(dt)
        if (failed) return
        if (won) {
            winT += dt
            updateShots(dt)
        if (winT > 2.8f && state == 5) {
                val s = stars()
                g.save.setStars(3, s)
                Stats.finish(s)
                g.pushOverlay(
                    ResultScene(
                        g, 3, s,
                        "年兽被你赶跑啦 · 用时 ${"%.1f".format(elapsed)} 秒 · 丢了 $miss 次"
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
        if (pushCd > 0) pushCd -= dt
        updateBeast(dt)
        updateShots(dt)
        updateItems(dt)
        checkCollision()
    }

    private fun updateItems(dt: Float) {
        for (it in items) {
            if (!it.alive) {
                it.respawn -= dt
                if (it.respawn <= 0f) {
                    var type = rnd.nextInt(0, 3)
                    if (type == 2 && damageCount() <= 1) type = rnd.nextInt(0, 2)
                    it.alive = true
                    it.respawn = 0f
                    val spot = randomSpot()
                    // Item 字段是 val，重建
                    val idx = items.indexOf(it)
                    items[idx] = Item(spot[0], spot[1], type).also { n -> n.alive = true }
                }
            }
        }
    }

    private fun updateShots(dt: Float) {
        val sp = 7f / 0.15f
        val kill = ArrayList<Shot>()
        for (s in shots) {
            val step = sp * dt
            s.x += s.dx * step
            s.y += s.dy * step
            s.dist += step
            val cxd = s.x - bx
            val cyd = s.y - by
            if (cxd * cxd + cyd * cyd <= 0.8f * 0.8f) {
                applyHit(s)
                kill.add(s)
                continue
            }
            if (s.dist >= 7f) {
                kill.add(s)
                miss++
            }
            if (s.x < 0f || s.x > cols.toFloat() || s.y < 0f || s.y > rows.toFloat()) kill.add(s)
        }
        shots.removeAll(kill)
    }

    private fun checkCollision() {
        if (state == 3 || state == 4 || state == 5) return
        if (pushCd > 0f) return
        val dx = curX - bx
        val dy = curY - by
        if (dx * dx + dy * dy > 0.85f * 0.85f) return
        pushCd = 0.8f
        Stats.inc("push")
        val nx = gx + if (dx >= 0) 1 else -1
        if (walkable(nx, gy)) teleport(nx, gy)
        g.audio.play(g.audio.bank.bump, 0.5f)
        g.fx.text(cxOf(curX), cyOf(curY) - 30f, "哎呀", 15f, 0xFFFFD27A.toInt())
    }

    override fun onStep() {
        val it = itemAt(gx, gy)
        if (it != null && carrying < 0) {
            // 允许踩上去，但提示按互动
        }
    }

    // ---------------- 绘制 ----------------

    override fun draw(c: Canvas) {
        Backdrop.sky(c, t)
        Backdrop.city(c, t, offY - 6f)
        drawField(c)
        drawItems(c)
        drawBeast(c)
        drawShots(c)
        drawPlayer(c)
        snow.draw(c)
        if (g.cinematic) return
        drawHud(c)
        drawControls(c)
    }

    private fun drawField(c: Canvas) {
        val w = cols * TILE
        val h = rows * TILEH
        // 雪台厚度
        Gfx.rrect(c, offX - 34f, offY + 22f, w + 68f, h + 50f, 22f, 0x33203058)
        Gfx.rrect(c, offX - 26f, offY - 14f, w + 52f, h + 44f, 20f, 0xFFA9BDDB.toInt())
        Gfx.rrect(c, offX - 26f, offY - 14f, w + 52f, h + 30f, 20f, 0xFFCBDCF4.toInt())
        Gfx.rrect(c, offX - 18f, offY - 20f, w + 36f, h + 26f, 18f, 0xFFE7F0FF.toInt())

        for (y in 0 until rows) {
            for (x in 0 until cols) {
                val px = offX + x * TILE
                val py = offY + y * TILEH
                if (y == 0) {
                    Gfx.rrect(c, px + 1f, py - 4f, TILE - 2f, TILEH + 8f, 8f, 0xFFF3F8FF.toInt())
                    Gfx.rect(c, px + 1f, py + TILEH, TILE - 2f, 2f, 0x33203058)
                } else if (y == rows - 1) {
                    Gfx.rrect(c, px + 1f, py, TILE - 2f, TILEH + 2f, 8f, 0xFFD5E2F7.toInt())
                } else {
                    val v = ((x * 3 + y * 5) % 3)
                    val col = when (v) {
                        0 -> 0xFFDCE8FA.toInt()
                        1 -> 0xFFD5E2F7.toInt()
                        else -> 0xFFD0DEF5.toInt()
                    }
                    Gfx.rect(c, px, py, TILE, TILEH, col)
                    if ((x + y) % 2 == 0) Gfx.rect(c, px, py, TILE, TILEH, 0x0E3A4A78)
                    Gfx.rect(c, px + TILE - 1f, py, 1f, TILEH, 0x14304A78)
                    Gfx.rect(c, px, py + TILEH - 1f, TILE, 1f, 0x14304A78)
                }
                if ((x * 11 + y * 7) % 7 == 0) {
                    Gfx.circle(c, px + 9f, py + TILEH * 0.7f, 1.5f, 0x77FFFFFF.toInt())
                }
            }
        }
        Art.pine(c, offX - 70f, cyOf(3.4f), 30f, t)
    }

    private fun drawItems(c: Canvas) {
        for (it in items) {
            if (!it.alive) continue
            val cx = cxOf(it.x.toFloat())
            val cy = cyOf(it.y.toFloat())
            val bob = sin(t * 3f + it.x) * 2.5f
            Gfx.circle(c, cx, cy + 12f, 12f, 0x22000000.toInt())
            when (it.type) {
                0 -> Art.firecracker(c, cx, cy + bob, 1.15f)
                1 -> Art.couplet(c, cx, cy + bob, 1.0f)
                else -> Art.lantern(c, cx, cy + bob, false, t, 0.78f)
            }
            if (itemAt(targetX(), targetY()) === it) {
                Gfx.rrectStroke(c, cx - 17f, cy - 17f, 34f, 34f, 8f, 0xAAFFD27A.toInt(), 2f)
            }
        }
    }

    private fun drawBeast(c: Canvas) {
        if (state == 5) return
        val cx = cxOf(bx)
        val cy = cyOf(by)
        if (state == 1) Gfx.glow(c, cx, cy, 46f, 0x55FFC864.toInt(), 5)
        Gfx.circle(c, cx, cy + 15f, 16f, 0x33000000.toInt())
        val flick = if (state == 2 && (flashT * 20f).toInt() % 2 == 0) 1 else 0
        Art.beast(c, cx, cy, t, if (flick == 1) 2 else state, bdx < 0, walkT)
        if (state == 3 || state == 4) {
            val bob = sin(t * 6f) * 2f
            Gfx.rrect(c, cx - 27f, cy - 58f + bob, 54f, 22f, 8f, 0xE620263C.toInt())
            Gfx.text(c, "服了", cx, cy - 42f + bob, 15f, Pal.goldHi)
        }
    }

    private fun drawShots(c: Canvas) {
        for (s in shots) {
            val x = cxOf(s.x)
            val y = cyOf(s.y)
            when (s.type) {
                0 -> {
                    Gfx.circle(c, x, y, 7f, 0x55FF4A3A.toInt())
                    Gfx.rrect(c, x - 4f, y - 8f, 8f, 16f, 3f, Pal.redHi)
                    Gfx.rect(c, x - 1f, y - 10f, 2f, 4f, Pal.gold)
                }
                1 -> {
                    Gfx.rrect(c, x - 7f, y - 9f, 14f, 18f, 2f, 0xFFF6E6C8.toInt())
                    Gfx.rect(c, x - 2f, y - 9f, 4f, 18f, Pal.red)
                }
                else -> {
                    Gfx.glow(c, x, y, 18f, 0x66FFC864.toInt(), 4)
                    Gfx.circle(c, x, y, 6f, Pal.warmGlow)
                }
            }
        }
    }

    private fun drawHud(c: Canvas) {
        Ui.topBar(c, "第 3 关  年兽来了", "")

        // 血量条
        val hx = Layout.VW / 2 - 153f
        Gfx.rrect(c, hx, 12f, 306f, 32f, 12f, 0x99101830.toInt())
        Gfx.text(c, "年兽", hx + 26f, 34f, 15f, Pal.goldHi, align = Paint.Align.LEFT)
        val ratio = (hp / 100f).coerceIn(0f, 1f)
        Gfx.rrect(c, hx + 70f, 17f, 228f, 22f, 11f, 0xFF2A1620.toInt())
        if (ratio > 0f) {
            Gfx.rrect(c, hx + 72f, 19f, 224f * ratio, 18f, 9f, if (ratio < 0.35f) 0xFFFF6A4A.toInt() else 0xFFE0452F.toInt())
            Gfx.rrect(c, hx + 72f, 19f, 224f * ratio, 8f, 8f, 0x55FFFFFF.toInt())
        }
        Gfx.text(c, "${hp.toInt()}", hx + 184f, 35f, 14f, Pal.white)

        // 携带
        val carryName = when (carrying) {
            0 -> "鞭炮"
            1 -> "春联"
            2 -> "灯笼"
            else -> "空手"
        }
        Gfx.rrect(c, 18f, 50f, 132f, 30f, 10f, 0x99101830.toInt())
        Gfx.text(c, "携带：$carryName", 28f, 70f, 14f, if (carrying >= 0) Pal.goldHi else 0x88FFFFFF.toInt(), align = Paint.Align.LEFT)

        if (t < 5f) {
            Ui.toast(c, "捡起道具，走到年兽旁边面朝它按「使用」", offY - 46f, t)
        } else if (hp <= 0f && !won) {
            Ui.toast(c, "年兽服了！", offY - 46f, t)
        } else if (state == 1) {
            Ui.toast(c, "年兽愣住了，快动手！", offY - 46f, t)
        } else if (carrying >= 0) {
            Ui.toast(c, "面朝年兽，按「使用」", offY - 46f, t)
        } else {
            Ui.toast(c, "走到道具旁面朝它，按「互动」捡起", offY - 46f, t)
        }
    }
}
