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
            activity.window.decorView.viewTreeObserver.addOnDrawListener { drawn.countDown() }
        }
        assertTrue(drawn.await(5, java.util.concurrent.TimeUnit.SECONDS), "no first draw")
        val elapsed = SystemClock.uptimeMillis() - start
        println("COLD_START_MS=$elapsed")
        assertTrue(elapsed < 900, "cold start ${elapsed}ms over 900ms")
    }
}
