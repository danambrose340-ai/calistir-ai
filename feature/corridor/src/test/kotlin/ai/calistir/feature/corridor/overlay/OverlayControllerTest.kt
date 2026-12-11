package ai.calistir.feature.corridor.overlay

import ai.calistir.core.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OverlayControllerTest {
    private val stop = OverlayStop("AYSE", "400", "CORNER", "GREY VAN", "34ABC123", "23:40")
    private val controller = OverlayController(1080, 1920)

    @Test
    fun `redacted by default and hides identity fields`() {
        controller.update(stop, "6 min")
        assertTrue(controller.state.redacted)
        assertEquals("••• · 6 min", controller.collapsedText())
        val lines = controller.expandedLines().toMap()
        assertEquals("•••", lines["CONTACT"])
        assertEquals("•••", lines["PLATE"])
        assertEquals("CORNER", lines["PLACE"])
    }

    @Test
    fun `unredacted shows the deal`() {
        controller.update(stop, "6 min")
        controller.toggleRedacted()
        assertEquals("CORNER · 6 min", controller.collapsedText())
        assertEquals("AYSE", controller.expandedLines().toMap()["CONTACT"])
    }

    @Test
    fun `drag clamps inside the screen`() {
        controller.dragBy(-5000, -5000)
        assertEquals(0, controller.x)
        assertEquals(0, controller.y)
        controller.dragBy(5000, 5000)
        assertEquals(1080 - OverlayController.PILL_W, controller.x)
        assertEquals(1920 - OverlayController.PILL_H, controller.y)
    }

    @Test
    fun `expand and collapse`() {
        controller.expand()
        assertTrue(controller.state.expanded)
        controller.collapse()
        assertFalse(controller.state.expanded)
    }
}

class HandoffTest {
    @Test
    fun `intent carries destination and ordered waypoints`() {
        val intent = Handoff.intent(
            GeoPoint(41.05, 29.05),
            listOf(GeoPoint(41.01, 29.01), GeoPoint(41.02, 29.02)),
        )
        val uri = Handoff.uri(
            GeoPoint(41.05, 29.05),
            listOf(GeoPoint(41.01, 29.01), GeoPoint(41.02, 29.02)),
        )
        assertTrue(uri.startsWith("google.navigation:q=41.05,29.05"))
        assertTrue(uri.contains("waypoints=41.01,29.01|41.02,29.02"))
        assertEquals("com.google.android.apps.maps", Handoff.MAPS_PACKAGE)
        assertTrue(Handoff.inAppFirst())
    }

    @Test
    fun `waypoints cap at nine`() {
        val many = (0 until 20).map { GeoPoint(41.0 + it * 0.001, 29.0) }
        val uri = Handoff.uri(GeoPoint(41.0, 29.0), many)
        assertEquals(9, uri.substringAfter("waypoints=").split("|").size)
    }
}
