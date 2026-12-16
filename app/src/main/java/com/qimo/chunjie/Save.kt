package com.qimo.chunjie

import android.content.Context
import android.content.SharedPreferences

class Save(ctx: Context) {
    private val sp: SharedPreferences = ctx.getSharedPreferences("qimo_save", Context.MODE_PRIVATE)

    /** 存档被外部改坏时不要让游戏崩掉，读不到就回退默认值 */
    private fun f(key: String, def: Float): Float = try {
        sp.getFloat(key, def)
    } catch (e: ClassCastException) {
        def
    }

    private fun b(key: String, def: Boolean): Boolean = try {
        sp.getBoolean(key, def)
    } catch (e: ClassCastException) {
        def
    }

    private fun i(key: String, def: Int): Int = try {
        sp.getInt(key, def)
    } catch (e: ClassCastException) {
        def
    }

    var musicVol: Float
        get() = f("music", 0.7f)
        set(v) = sp.edit().putFloat("music", v.coerceIn(0f, 1f)).apply()

    var sfxVol: Float
        get() = f("sfx", 0.85f)
        set(v) = sp.edit().putFloat("sfx", v.coerceIn(0f, 1f)).apply()

    var shake: Boolean
        get() = b("shake", true)
        set(v) = sp.edit().putBoolean("shake", v).apply()

    fun stars(level: Int): Int = i("stars$level", 0)

    fun setStars(level: Int, v: Int) {
        if (v > stars(level)) sp.edit().putInt("stars$level", v).apply()
    }

    /** 第 1 关默认解锁；通过后解锁下一关 */
    fun unlocked(level: Int): Boolean = when (level) {
        1 -> true
        else -> stars(level - 1) > 0
    }

}
