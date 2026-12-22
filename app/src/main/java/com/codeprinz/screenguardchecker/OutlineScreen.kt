package com.codeprinz.screenguardchecker

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

private val MutedOnBlack = 0xFFBEC0B7.toInt()

internal class OutlineScreen(
    context: Context,
    onAnswer: (visible: Boolean) -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit,
) : FrameLayout(context) {
    val outline = OutlineView(context).apply { visibility = View.INVISIBLE }
    private val illustration = DisplayIllustration(context)
    private val title = context.checkText(R.string.fullscreen_required, 34f, Color.WHITE, bold = true).apply {
        isAccessibilityHeading = true
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    private val detail = context.checkText(R.string.edge_guidance, 16f, Color.WHITE)
    private val visible = button(R.string.edges_visible, primary = true)
    private val missing = button(R.string.edges_missing)
    private val done = button(R.string.done, primary = true, onPaper = true)
    private val retry = button(R.string.check_again, onPaper = true)

    init {
        val space = View(context)
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(48), 0, dp(24))
            addView(illustration, LinearLayout.LayoutParams(-1, dp(156), 0.5f))
            addView(title)
            addView(detail, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
            addView(space, LinearLayout.LayoutParams(-1, dp(24), 1f))
            listOf(visible, missing, done, retry).forEach { child ->
                addView(child, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
            }
        }
        setBackgroundColor(Color.BLACK)
        addView(outline, FrameLayout.LayoutParams(-1, -1))
        val controls = ScrollView(context).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            addView(panel)
        }
        addView(controls, FrameLayout.LayoutParams(context.checkContentWidth(), -1, Gravity.CENTER).apply {
            setMargins(0, dp(16), 0, dp(16))
        })
        visible.setOnClickListener { onAnswer(true) }
        missing.setOnClickListener { onAnswer(false) }
        retry.setOnClickListener { onRetry() }
        done.setOnClickListener { onDone() }
    }

    fun render(edgesVisible: Boolean?, fullScreen: Boolean) {
        val showingResult = edgesVisible != null
        val showingOutline = !showingResult && fullScreen
        outline.visibility = if (showingOutline) View.VISIBLE else View.INVISIBLE
        visible.visibility = if (showingOutline) View.VISIBLE else View.GONE
        missing.visibility = visible.visibility
        setBackgroundColor(if (showingResult) Paper else Color.BLACK)
        illustration.visibility = if (showingResult) View.VISIBLE else View.GONE
        retry.visibility = illustration.visibility
        done.visibility = illustration.visibility
        title.setTextColor(if (showingResult) Ink else Color.WHITE)
        detail.setTextColor(if (showingResult) MutedInk else MutedOnBlack)
        title.setText(when {
            edgesVisible == true -> R.string.result_clear
            edgesVisible == false -> R.string.result_possible
            fullScreen -> R.string.outline_hint
            else -> R.string.fullscreen_required
        })
        detail.visibility = if (showingResult || showingOutline) View.VISIBLE else View.GONE
        detail.setText(when (edgesVisible) {
            true -> R.string.result_clear_detail
            false -> R.string.result_possible_detail
            null -> R.string.edge_guidance
        })
    }

    fun showResult(visible: Boolean, animate: Boolean) {
        illustration.showResult(visible, animate)
    }

    private fun dp(value: Int) = context.dp(value)

    private fun button(label: Int, primary: Boolean = false, onPaper: Boolean = false) =
        Button(context).apply {
            setText(label)
            styleAction(primary, onPaper)
        }
}
