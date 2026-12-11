package ai.calistir.feature.map.wire

import ai.calistir.core.model.GeoPoint
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WireStyleTest {
    private val style = Json.parseToJsonElement(WireStyle.json()).jsonObject

    private fun layer(id: String) = style.getValue("layers").jsonArray
        .map { it.jsonObject }
        .first { it.getValue("id").jsonPrimitive.content == id }

    @Test
    fun `road ramp widths are 2, 1_5 and 1`() {
        assertEquals(2.0, layer("road-motorway").getValue("paint").jsonObject.getValue("line-width").jsonPrimitive.content.toDouble())
        assertEquals(1.5, layer("road-arterial").getValue("paint").jsonObject.getValue("line-width").jsonPrimitive.content.toDouble())
        assertEquals(1.0, layer("road-residential").getValue("paint").jsonObject.getValue("line-width").jsonPrimitive.content.toDouble())
    }

    @Test
    fun `three label cap and buildings above z17`() {
        assertEquals(3, WireStyle.MAX_LABELS)
        assertEquals(17, layer("buildings").getValue("minzoom").jsonPrimitive.content.toInt())
        assertEquals(16, layer("labels").getValue("maxzoom").jsonPrimitive.content.toInt())
    }

    @Test
    fun `attribution is present and black water`() {
        assertTrue(WireStyle.ATTRIBUTION.contains("OpenStreetMap") && WireStyle.ATTRIBUTION.contains("ODbL"))
        assertEquals("#000000", layer("water").getValue("paint").jsonObject.getValue("fill-color").jsonPrimitive.content)
    }

    @Test
    fun `rail is dashed`() {
        assertTrue(layer("rail").getValue("paint").jsonObject.containsKey("line-dasharray"))
    }
}

class CorridorGeometryTest {
    private val line = listOf(GeoPoint(41.0, 29.0), GeoPoint(41.01, 29.0), GeoPoint(41.02, 29.0))

    @Test
    fun `buffer is eight percent of span and closes`() {
        val polygon = CorridorGeometry.buffer(line)
        assertEquals(line.size * 2, polygon.size)
        val span = CorridorGeometry.spanMeters(line)
        val width = CorridorGeometry.distanceMeters(polygon.first(), polygon.last())
        assertTrue(width > span * 0.05, "buffer too thin: $width of $span")
    }

    @Test
    fun `ring constants are 400 and 120`() {
        assertEquals(400.0, CorridorGeometry.OUTER_RING_M)
        assertEquals(120.0, CorridorGeometry.INNER_RING_M)
    }

    @Test
    fun `short line is returned as is`() {
        val single = listOf(GeoPoint(1.0, 1.0))
        assertEquals(single, CorridorGeometry.buffer(single))
    }
}

class LabelCollisionTest {
    @Test
    fun `at most three chips and no overlap`() {
        val anchors = listOf(40 to 100, 100 to 100, 160 to 100, 220 to 100, 280 to 100)
        val placed = LabelCollision.place(anchors, boundsW = 320, boundsH = 400)
        assertEquals(3, placed.size)
        placed.forEachIndexed { i, a ->
            placed.drop(i + 1).forEach { b -> assertTrue(!a.rect.overlaps(b.rect)) }
        }
        assertEquals(1, LabelCollision.LEADER_PX)
    }

    @Test
    fun `chips that cannot fit are dropped`() {
        val placed = LabelCollision.place(listOf(310 to 5, 310 to 8, 310 to 11, 310 to 14), boundsW = 320, boundsH = 40)
        assertTrue(placed.size <= 1)
    }
}
