package com.codeprinz.screenguardchecker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDecorFitsSystemWindows(false)

        window.decorView.windowInsetsController?.setSystemBarsAppearance(
            android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
        )
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(checkText(R.string.app_name, 17f, Ink, bold = true))
            addView(checkText(R.string.home_title, 38f, Ink, bold = true).apply {
                isAccessibilityHeading = true
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(28) })
            addView(checkText(R.string.intro, 17f, MutedInk),
                LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
            addView(DisplayIllustration(this@MainActivity),
                LinearLayout.LayoutParams(-1, dp(164), 1f))
            addView(Button(this@MainActivity).apply {
                setText(R.string.start_test)
                styleAction(primary = true)
                setOnClickListener { startActivity(Intent(this@MainActivity, OutlineActivity::class.java)) }
            })
        }

        val page = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Paper)
            addView(content, FrameLayout.LayoutParams(checkContentWidth(), -2, Gravity.CENTER_HORIZONTAL))
        }

        // Keep introduction text clear of system bars, cutouts, and rounded corners.
        // The separate test screen intentionally draws into these edge regions.
        page.setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            val cornerMargin = (0..3).maxOf { insets.getRoundedCorner(it)?.radius ?: 0 }
            val margin = dp(24)
            val sideMargin = maxOf(margin, safe.left, safe.right)
            content.layoutParams = content.layoutParams.apply { width = checkContentWidth(sideMargin) }
            view.setPadding(
                0,
                maxOf(safe.top, cornerMargin) + margin,
                0,
                maxOf(safe.bottom, cornerMargin) + margin,
            )
            insets
        }
        setContentView(page)
        page.requestApplyInsets()
    }
}
