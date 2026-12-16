package com.qimo.chunjie

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager

class MainActivity : Activity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()
        gameView = GameView(this)
        setContentView(gameView)
    }

    private fun hideSystemUi() {
        // 注意：不能在 window 还没 attach 的时候调用 window.insetsController，
        // 某些系统版本（如 API 35 模拟器）会直接 NPE，所以统一用兼容性最好的 legacy 标志位。
        @Suppress("DEPRECATION")
        val flags = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        window.decorView.systemUiVisibility = flags
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        if (::gameView.isInitialized) {
            gameView.onHostResume()
            gameView.game.audio.resume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::gameView.isInitialized) {
            gameView.onHostPause()
            gameView.game.audio.suspend()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::gameView.isInitialized) gameView.game.audio.release()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::gameView.isInitialized && gameView.game.onBack()) return
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }
}
