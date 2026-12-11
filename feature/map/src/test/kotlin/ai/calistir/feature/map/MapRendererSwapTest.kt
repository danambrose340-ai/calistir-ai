package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapRendererId
import ai.calistir.core.model.MapStop
import ai.calistir.core.model.MapStyleId
import ai.calistir.core.model.StopKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MapRendererSwapTest {

    private class Host : MapRenderer.MapHost {
        val attributions = mutableListOf<String>()
        var renders = 0
        override val density: Float = 3f
        override fun requestRender() {
            renders++
        }
        override fun showAttribution(text: String) {
            attributions += text
        }
    }

    private val route = listOf(GeoPoint(41.0, 29.0), GeoPoint(41.01, 29.01), GeoPoint(41.02, 29.02))
    private val corridor = listOf(GeoPoint(41.0, 29.0), GeoPoint(41.0, 29.02), GeoPoint(41.02, 29.02))
    private val stops = listOf(
        MapStop("a", 0, GeoPoint(41.0, 29.0), "ALFA", StopKind.CURRENT),
        MapStop("b", 1, GeoPoint(41.02, 29.02), "BRAVO", StopKind.CUSTOMER),
    )

    private fun drive(renderer: RecordingMapRenderer): List<String> {
        val presenter = MapPresenter(renderer)
        val host = Host()
        presenter.present(
            host,
            MapPlan(
                style = MapStyleId.WIRE_DEFAULT,
                route = route,
                stops = stops,
                corridor = corridor,
                corridorBufferMeters = 120,
                follow = FollowMode.FOLLOW_HEADING_UP,
            ),
        )
        presenter.updateStops(stops.reversed())
        presenter.follow(FollowMode.NORTH_UP)
        presenter.updateRoute(route + GeoPoint(41.03, 29.03))
        presenter.detach()
        return renderer.trace.toList()
    }

    @Test
    fun `wire and atlas stubs are interchangeable`() {
        val wire = drive(StubWireRenderer())
        val atlas = drive(StubAtlasRenderer())
        assertEquals(wire, atlas, "renderers diverged")
        assertEquals(MapRendererId.WIRE, StubWireRenderer().id)
        assertEquals(MapRendererId.ATLAS, StubAtlasRenderer().id)
        assertTrue(wire.any { it.startsWith("route:") })
        assertTrue(wire.any { it.startsWith("corridor:") })
        assertTrue(wire.any { it.startsWith("follow:") })
        assertEquals("detach", wire.last())
    }

    @Test
    fun `calls before attach are buffered and replayed in order`() {
        val renderer = StubWireRenderer()
        renderer.style(MapStyleId.WIRE_DEFAULT)
        renderer.setFollowMode(FollowMode.NONE)
        assertEquals(emptyList(), renderer.trace)
        renderer.attach(Host())
        assertEquals(
            listOf("attach:3.0", "style:WIRE_DEFAULT", "follow:NONE"),
            renderer.trace,
        )
    }

    @Test
    fun `calls after detach are ignored`() {
        val renderer = StubWireRenderer()
        renderer.attach(Host())
        renderer.detach()
        val size = renderer.trace.size
        renderer.setFollowMode(FollowMode.FOLLOW_HEADING_UP)
        assertEquals(size, renderer.trace.size)
    }

    @Test
    fun `both stubs reject the same bad geometry`() {
        listOf(StubWireRenderer(), StubAtlasRenderer()).forEach { renderer: RecordingMapRenderer ->
            assertFailsWith<IllegalArgumentException> { renderer.setRoute(listOf(GeoPoint(1.0, 1.0))) }
            assertFailsWith<IllegalArgumentException> { renderer.setCorridor(corridor, 0) }
        }
    }
}
