package com.codeprinz.screenguardchecker

import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OutlineNavigationTest {
    @Test
    fun checkCanBeOpenedAnsweredRetriedAndReopened() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val answers = listOf(
                R.string.edges_visible to R.string.result_clear,
                R.string.edges_missing to R.string.result_possible,
            )
            for ((answer, result) in answers) {
                val monitor = instrumentation.addMonitor(OutlineActivity::class.java.name, null, false)
                try {
                    scenario.onActivity { it.window.decorView.clickLabel(R.string.start_test) }
                    val outline = checkNotNull(instrumentation.waitForMonitorWithTimeout(monitor, 5_000)) {
                        "Start edge check did not open the preview"
                    }
                    val root = outline.window.decorView
                    // The answer buttons appear after Android delivers the fullscreen insets.
                    val deadline = SystemClock.uptimeMillis() + 5_000
                    var ready = false
                    while (!ready && SystemClock.uptimeMillis() < deadline) {
                        instrumentation.runOnMainSync { ready = root.findLabel(R.string.edges_visible) != null }
                        if (!ready) SystemClock.sleep(50)
                    }
                    assertTrue("The edge check should enter fullscreen", ready)

                    instrumentation.runOnMainSync {
                        root.clickLabel(answer)
                        assertTrue("The answer should show its result", root.findLabel(result) != null)
                        root.clickLabel(R.string.check_again)
                        assertTrue("Retry should reopen the check", root.findLabel(R.string.outline_hint) != null)
                        root.clickLabel(answer)
                        root.clickLabel(R.string.done)
                        assertTrue("Done should close the check", outline.isFinishing)
                    }
                    instrumentation.waitForIdleSync()
                } finally {
                    instrumentation.removeMonitor(monitor)
                }
            }
        }
    }

    private fun View.clickLabel(label: Int) {
        assertTrue("Could not click '${context.getString(label)}'", findLabel(label)?.performClick() == true)
    }

    private fun View.findLabel(label: Int): TextView? {
        if (visibility != View.VISIBLE) return null
        if (this is TextView && text.toString() == context.getString(label)) return this
        if (this is ViewGroup) {
            for (index in 0 until childCount) {
                getChildAt(index).findLabel(label)?.let { return it }
            }
        }
        return null
    }
}
