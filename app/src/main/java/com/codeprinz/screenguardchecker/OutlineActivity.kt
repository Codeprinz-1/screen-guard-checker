package com.codeprinz.screenguardchecker

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager

/** Separate activity keeps immersive mode scoped to the test, not the introduction. */
class OutlineActivity : Activity() {
    private lateinit var screen: OutlineScreen
    private var fullScreen = false
    private var edgesVisible: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.setDecorFitsSystemWindows(false)
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        }
        edgesVisible = savedInstanceState?.getString("result")?.let { it == "visible" }
        screen = OutlineScreen(this, ::showAnswer, ::retry, ::finish)
        edgesVisible?.let { screen.showResult(it, animate = false) }
        render()
        screen.setOnApplyWindowInsetsListener { _, insets ->
            fullScreen = !isInMultiWindowMode &&
                !insets.isVisible(WindowInsets.Type.statusBars()) &&
                !insets.isVisible(WindowInsets.Type.navigationBars())
            render()
            insets
        }
        setContentView(screen)
        screen.requestApplyInsets()
    }

    private fun showAnswer(visible: Boolean) {
        edgesVisible = visible
        render()
        screen.showResult(visible, animate = true)
    }

    private fun retry() {
        edgesVisible = null
        render()
    }

    private fun render() = screen.render(edgesVisible, fullScreen)

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("result", edgesVisible?.let { if (it) "visible" else "missing" })
        super.onSaveInstanceState(outState)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.insetsController?.apply {
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(WindowInsets.Type.systemBars())
            }
            window.decorView.requestApplyInsets()
        }
    }
}

/** Canvas coordinates are rendering pixels, not density-independent UI units. */
internal class OutlineView(context: Context) : View(context) {
    private val paint = Paint().apply { color = Color.WHITE }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val right = width.toFloat()
        val bottom = height.toFloat()
        // Filled pixel rows and columns keep each line exactly one rendering pixel wide.
        canvas.drawRect(0f, 0f, right, 1f, paint)
        canvas.drawRect(0f, bottom - 1f, right, bottom, paint)
        canvas.drawRect(0f, 0f, 1f, bottom, paint)
        canvas.drawRect(right - 1f, 0f, right, bottom, paint)
    }
}
