package com.qimo.chunjie

import android.util.Log

/**
 * 轻量埋点：把关键交互记成结构化事件，输出到 Logcat（tag = QIMO_STATS），
 * 同时在内存里累计本局次数，供结算界面展示。
 *
 * 事件格式：level=1 event=dig
 * 后续接入统计 SDK / 服务端时，只需要替换 emit() 的实现，业务代码不用动。
 */
object Stats {
    private const val TAG = "QIMO_STATS"

    private var level = 0
    private var started = 0L
    private val counts = LinkedHashMap<String, Int>()

    /** 事件 key -> 中文名（结算界面展示用） */
    private val labels = mapOf(
        "dig" to "铲雪",
        "chain" to "连锁",
        "flag" to "插旗",
        "boom" to "踩雷",
        "pick" to "拾取",
        "match_ok" to "配对",
        "match_bad" to "配错",
        "hit_fire" to "鞭炮",
        "hit_lantern" to "灯笼",
        "hit_couplet" to "春联",
        "push" to "被撞"
    )

    /** 进入某一关时调用，重置本局计时与计数 */
    fun startRun(levelIndex: Int) {
        level = levelIndex
        started = System.currentTimeMillis()
        counts.clear()
        emit("run_start")
    }

    /** 记录一次事件 */
    fun inc(key: String) {
        counts[key] = (counts[key] ?: 0) + 1
        emit(key)
    }

    fun elapsedMs(): Long = if (started == 0L) 0L else System.currentTimeMillis() - started

    fun finish(stars: Int) {
        emit("run_end", " stars=$stars dur=${elapsedMs()}")
    }

    fun elapsedText(): String {
        val s = (elapsedMs() / 1000).toInt()
        return "%02d:%02d".format(s / 60, s % 60)
    }

    /** 结算面板上的小字：用时 + 次数最多的三个动作 */
    fun reportLine(): String {
        val sb = StringBuilder("用时 ").append(elapsedText())
        counts.entries
            .filter { (k, v) -> v > 0 && labels.containsKey(k) }
            .sortedByDescending { it.value }
            .take(3)
            .forEach { (k, v) ->
                sb.append(" · ").append(labels[k]).append(' ').append(v)
            }
        return sb.toString()
    }

    private fun emit(key: String, extra: String = "") {
        Log.i(TAG, "level=$level event=$key$extra")
    }
}
