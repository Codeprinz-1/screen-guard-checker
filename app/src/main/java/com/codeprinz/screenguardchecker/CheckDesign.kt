package com.codeprinz.screenguardchecker

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.TextView
import kotlin.math.min

internal val Paper = 0xFFF8F5EE.toInt()
internal val Ink = 0xFF171815.toInt()
internal val Lime = 0xFFD0F500.toInt()
internal val MutedInk = 0xFF53564A.toInt()

private val EdgeAccent = 0xFF9BBE00.toInt()
private val SuccessMark = 0xFF779700.toInt()
private val CoverageMark = 0xFFB96700.toInt()

internal fun Context.dp(value: Int) = (value * resources.displayMetrics.density).toInt()

internal fun Context.checkContentWidth(sideMargin: Int = dp(24)) =
    minOf(dp(360), (dp(resources.configuration.screenWidthDp) - 2 * sideMargin).coerceAtLeast(1))

internal fun Context.checkText(label: Int, size: Float, color: Int, bold: Boolean = false) =
    TextView(this).apply {
        setText(label)
        textSize = size
        setTextColor(color)
        typeface = Typeface.create(Typeface.DEFAULT, if (bold) 850 else 400, false)
        if (bold) letterSpacing = -0.035f
    }

private const val OUTLINE_MS = 850
private const val REVEAL_START_MS = OUTLINE_MS - 60
private const val REVEAL_MS = 520

internal class DisplayIllustration(context: Context) : View(context) {
    private val outline = Path()
    private val segment = Path()
    private val symbol = Path()
    private val measure = PathMeasure()
    private val traceEasing = PathInterpolator(0.42f, 0f, 0.24f, 1f)
    private val symbolSpring = OvershootInterpolator(2.5f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private var elapsedMs = REVEAL_START_MS + REVEAL_MS
    private var clear: Boolean? = null
    private var animation: ValueAnimator? = null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun showResult(visible: Boolean, animate: Boolean) {
        animation?.cancel()
        clear = visible
        elapsedMs = if (animate) 0 else REVEAL_START_MS + REVEAL_MS
        invalidate()
        if (animate) {
            animation = ValueAnimator.ofInt(0, REVEAL_START_MS + REVEAL_MS).apply {
                duration = (REVEAL_START_MS + REVEAL_MS).toLong()
                interpolator = LinearInterpolator()
                addUpdateListener {
                    elapsedMs = it.animatedValue as Int
                    invalidate()
                }
                start()
            }
        }
    }

    override fun onDetachedFromWindow() {
        animation?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val height = min(height * 0.8f, width * 0.88f)
        val width = height * 0.57f
        val x = this.width / 2f
        val y = this.height / 2f
        val frame = RectF(x - width / 2, y - height / 2, x + width / 2, y + height / 2)
        val result = clear
        paint.strokeWidth = 4.5f * resources.displayMetrics.density
        paint.color = Ink
        paint.alpha = 255
        outline.rewind()
        outline.addRoundRect(frame, width / 7, width / 7, Path.Direction.CW)
        val trace = (elapsedMs.toFloat() / OUTLINE_MS).coerceIn(0f, 1f)
        drawTrace(canvas, outline, traceEasing.getInterpolation(trace))

        when (result) {
            null -> {
                paint.color = EdgeAccent
                paint.strokeWidth = context.dp(6).toFloat()
                canvas.drawLine(x - width / 4, frame.top, x + width / 4, frame.top, paint)
                canvas.drawLine(x - width / 4, frame.bottom, x + width / 4, frame.bottom, paint)
                canvas.drawLine(frame.left, y - height / 6, frame.left, y + height / 6, paint)
                canvas.drawLine(frame.right, y - height / 6, frame.right, y + height / 6, paint)
            }
            else -> {
                paint.color = if (result) SuccessMark else CoverageMark
                paint.strokeWidth = context.dp(6).toFloat()
                val reveal = ((elapsedMs - REVEAL_START_MS).toFloat() / REVEAL_MS).coerceIn(0f, 1f)
                val scale = 0.45f + 0.55f * symbolSpring.getInterpolation(reveal)
                val checkpoint = canvas.save()
                canvas.scale(scale, scale, x, y)
                symbol.rewind()
                if (result) {
                    symbol.moveTo(x - width * 0.2f, y)
                    symbol.lineTo(x - width * 0.05f, y + width * 0.15f)
                    symbol.lineTo(x + width * 0.22f, y - width * 0.16f)
                    drawTrace(canvas, symbol, reveal / 0.6f)
                } else {
                    symbol.moveTo(x, y - width * 0.21f)
                    symbol.lineTo(x, y + width * 0.05f)
                    drawTrace(canvas, symbol, reveal / 0.45f)
                    paint.alpha = (((reveal - 0.35f) / 0.3f) * 255).toInt().coerceIn(0, 255)
                    canvas.drawPoint(x, y + width * 0.2f, paint)
                }
                canvas.restoreToCount(checkpoint)
            }
        }
    }

    private fun drawTrace(canvas: Canvas, path: Path, fraction: Float) {
        if (fraction <= 0f) return
        if (fraction >= 1f) {
            canvas.drawPath(path, paint)
            return
        }
        measure.setPath(path, false)
        segment.rewind()
        measure.getSegment(0f, measure.length * fraction, segment, true)
        canvas.drawPath(segment, paint)
    }
}
