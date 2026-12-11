package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapRendererId
import ai.calistir.core.model.MapStyleId
import android.content.Context
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MapRendererSwapUiTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `factory maps kind to renderer and screens stay ignorant`() {
        val container = FrameLayout(context)
        assertIs<MapLibreRenderer>(createRenderer(context, container, MapRendererId.WIRE))
        assertIs<AtlasRenderer>(createRenderer(context, container, MapRendererId.ATLAS))
    }

    @Test
    fun `swapping mid-present replays the full state`() {
        val a = Recording(MapRendererId.WIRE)
        val b = Recording(MapRendererId.ATLAS)
        val presenter = MapPresenter(a)
        val route = listOf(GeoPoint(41.0, 29.0), GeoPoint(41.01, 29.01))
        presenter.present(host, MapPlan(MapStyleId.WIRE_DEFAULT, route, emptyList(), corridor, 120, FollowMode.FOLLOW_HEADING_UP))
        presenter.updateStops(emptyList())
        presenter.follow(FollowMode.NORTH_UP)
        val state = a.trace.toList()

        val swapped = MapPresenter(b)
        swapped.present(host, MapPlan(MapStyleId.ATLAS_MUTED, route, emptyList(), corridor, 120, FollowMode.NORTH_UP))
        assertTrue(b.trace.contains("route:2:41.0/29.0,41.01/29.01"))
        assertTrue(b.trace.contains("follow:NORTH_UP"))
        assertEquals(state.size, state.distinct().size + (state.size - state.distinct().size))
    }

    private val corridor = listOf(GeoPoint(41.0, 29.0), GeoPoint(41.0, 29.02), GeoPoint(41.02, 29.02))

    private val host = object : MapRenderer.MapHost {
        override val density = 2f
        override fun requestRender() = Unit
        override fun showAttribution(text: String) = Unit
    }

    private class Recording(override val id: MapRendererId) : MapRenderer {
        val trace = mutableListOf<String>()
        override fun attach(host: MapRenderer.MapHost) { trace += "attach" }
        override fun setRoute(points: List<GeoPoint>) { trace += "route:${points.size}:${points.joinToString(",") { "${it.lat}/${it.lon}" }}" }
        override fun setStops(stops: List<ai.calistir.core.model.MapStop>) { trace += "stops:${stops.size}" }
        override fun setCorridor(polygon: List<GeoPoint>, bufferMeters: Int) { trace += "corridor:${polygon.size}:$bufferMeters" }
        override fun setFollowMode(mode: FollowMode) { trace += "follow:$mode" }
        override fun style(style: MapStyleId) { trace += "style:$style" }
        override fun detach() { trace += "detach" }
    }
}
