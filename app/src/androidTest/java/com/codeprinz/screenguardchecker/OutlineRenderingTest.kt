package com.codeprinz.screenguardchecker

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OutlineRenderingTest {
    @Test
    fun fourLinesOccupyOnlyTheOutermostPixelRowsAndColumns() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888)
        try {
            bitmap.eraseColor(Color.BLACK)
            instrumentation.runOnMainSync {
                OutlineView(instrumentation.targetContext).apply {
                    layout(0, 0, bitmap.width, bitmap.height)
                    draw(Canvas(bitmap))
                }
            }
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    val edge = x == 0 || y == 0 || x == bitmap.width - 1 || y == bitmap.height - 1
                    assertEquals(
                        "Pixel ($x, $y)",
                        if (edge) Color.WHITE else Color.BLACK,
                        bitmap.getPixel(x, y),
                    )
                }
            }
        } finally {
            bitmap.recycle()
        }
    }
}
