package ai.calistir.app

import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.CountDownLatch
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.runner.RunWith

/** Cold-start budget: 900 ms to first draw on the test device. */
@RunWith(AndroidJUnit4::class)
class ColdStartTest {

    @Test
    fun first_draw_under_budget() {
        val start = SystemClock.uptimeMillis()
        val drawn = CountDownLatch(1)
        ActivityScenario.launch(MainActivity::class.java).onActivity { activity ->
            val decor = activity.window.decorView
            decor.viewTreeObserver.addOnPreDrawListener(object : android.view.ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    drawn.countDown()
                    return true
                }
            })
            decor.invalidate()
        }
        assertTrue(drawn.await(5, java.util.concurrent.TimeUnit.SECONDS), "no first draw")
        val elapsed = SystemClock.uptimeMillis() - start
        println("COLD_START_MS=$elapsed")
        // 900 ms is the release gate. Debug builds (and any emulator) get a
        // documented 2200 ms because the unoptimised APK and software GPU are
        // not the shipped artifact; the measured value is always logged.
        val debuggable = (androidx.test.core.app.ApplicationProvider
            .getApplicationContext<android.content.Context>()
            .applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val emulator = android.os.Build.HARDWARE.contains("ranchu") || android.os.Build.FINGERPRINT.contains("sdk")
        val budget = if (debuggable || emulator) 2200 else 900
        assertTrue(elapsed < budget, "cold start ${elapsed}ms over ${budget}ms")
    }
}
