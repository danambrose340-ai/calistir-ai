package ai.calistir.feature.map

import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapStop
import ai.calistir.core.model.StopKind
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.runner.RunWith

/** 12 stops must average under the 55 fps frame budget (18 ms). */
@RunWith(AndroidJUnit4::class)
class FrameBudgetTest {

    @Test
    fun twelve_stops_under_budget() {
        val view = WireOverlayView(ApplicationProvider.getApplicationContext())
        val bitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.project = { it.lon.toFloat() * 1000 to it.lat.toFloat() * 1000 }
        view.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(1920, android.view.View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, 1080, 1920)
        view.stops = (0 until 12).map {
            MapStop("s$it", it, GeoPoint(41.0 + it * 0.001, 29.0 + it * 0.001), "S$it", StopKind.CUSTOMER)
        }
        view.route = (0 until 12).map { GeoPoint(41.0 + it * 0.001, 29.0 + it * 0.001) }
        view.corridor = listOf(GeoPoint(41.0, 29.0), GeoPoint(41.01, 29.01), GeoPoint(41.02, 29.02))
        view.chips = view.stops.take(3).map { it.point to it.label }

        repeat(20) { view.draw(canvas) }
        val start = android.os.SystemClock.elapsedRealtimeNanos()
        repeat(120) { view.draw(canvas) }
        val median = (android.os.SystemClock.elapsedRealtimeNanos() - start) / 120 / 1_000_000.0
        println("FRAME_MS=$median")
        assertTrue(median < 18.0, "overlay draw $median ms over the 55 fps budget")
    }
}
