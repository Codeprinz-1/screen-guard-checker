package com.codeprinz.screenguardchecker

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDecorFitsSystemWindows(false)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            addView(label(R.string.app_name, 30f))
            addView(label(R.string.intro, 20f))
            addView(label(R.string.how_it_works, 18f))
            addView(label(R.string.coming_next, 16f))
        }

        val page = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.rgb(16, 20, 23))
            addView(content)
        }

        // Keep introduction text clear of system bars, cutouts, and rounded corners.
        // The future test surface will intentionally draw into these edge regions.
        page.setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            var left = safe.left
            var top = safe.top
            var right = safe.right
            var bottom = safe.bottom
            for (position in 0..3) {
                insets.getRoundedCorner(position)?.let { corner ->
                    left = maxOf(left, corner.radius)
                    top = maxOf(top, corner.radius)
                    right = maxOf(right, corner.radius)
                    bottom = maxOf(bottom, corner.radius)
                }
            }
            val margin = (24 * resources.displayMetrics.density).toInt()
            view.setPadding(left + margin, top + margin, right + margin, bottom + margin)
            insets
        }
        setContentView(page)
        page.requestApplyInsets()
    }

    private fun label(text: Int, size: Float) = TextView(this).apply {
        setText(text)
        textSize = size
        setTextColor(Color.WHITE)
        val spacing = (12 * resources.displayMetrics.density).toInt()
        setPadding(0, spacing, 0, spacing)
    }
}
