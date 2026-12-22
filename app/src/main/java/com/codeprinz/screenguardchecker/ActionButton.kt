package com.codeprinz.screenguardchecker

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.widget.Button

private val DarkSurfaceBorder = 0xFF9C9D94.toInt()
private const val RippleOnLight = 0x26000000
private const val RippleOnDark = 0x33FFFFFF

internal fun Button.styleAction(primary: Boolean, onPaper: Boolean = false) {
    val density = resources.displayMetrics.density
    val foreground = if (primary || onPaper) Ink else Color.WHITE
    val surface = GradientDrawable().apply {
        cornerRadius = 12f * density
        setColor(if (primary) Lime else Color.TRANSPARENT)
        if (!primary && !onPaper) setStroke(context.dp(1).coerceAtLeast(1), DarkSurfaceBorder)
    }
    background = RippleDrawable(
        ColorStateList.valueOf(if (primary || onPaper) RippleOnLight else RippleOnDark),
        surface,
        GradientDrawable().apply {
            cornerRadius = 12f * density
            setColor(Color.WHITE)
        },
    )

    elevation = 0f
    stateListAnimator = null
    setTypeface(typeface, android.graphics.Typeface.BOLD)
    textSize = 16f
    isAllCaps = false
    minHeight = (48 * density).toInt()
    val horizontalPadding = (16 * density).toInt()
    val verticalPadding = (10 * density).toInt()
    setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding)
    setTextColor(foreground)
}
