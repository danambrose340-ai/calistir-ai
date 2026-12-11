package ai.calistir.feature.map.wire

import ai.calistir.core.model.GeoPoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot

/**
 * Pure overlay geometry. Kept off the Android canvas so every constant is
 * testable: buffer is 8% of the corridor span, rings are 400 m and 120 m.
 */
object CorridorGeometry {

    const val BUFFER_RATIO = 0.08
    const val OUTER_RING_M = 400.0
    const val INNER_RING_M = 120.0
    const val ROUTE_PX = 3
    const val CORRIDOR_PX = 2

    /** Proportional buffer polygon around the corridor line. */
    fun buffer(polyline: List<GeoPoint>): List<GeoPoint> {
        if (polyline.size < 2) return polyline
        val span = spanMeters(polyline) * BUFFER_RATIO
        val polygon = mutableListOf<GeoPoint>()
        polygon += side(polyline, span, sign = 1.0)
        polygon += side(polyline, span, sign = -1.0).asReversed()
        return polygon
    }

    private fun side(points: List<GeoPoint>, span: Double, sign: Double): List<GeoPoint> =
        points.mapIndexed { i, point ->
            val ahead = points.getOrNull(i + 1)
            val behind = points.getOrNull(i - 1)
            val dx: Double
            val dy: Double
            if (ahead != null) {
                dx = ahead.lon - point.lon
                dy = ahead.lat - point.lat
            } else if (behind != null) {
                dx = point.lon - behind.lon
                dy = point.lat - behind.lat
            } else {
                dx = 0.0
                dy = 0.0
            }
            val len = hypot(dx, dy).takeIf { it > 0 } ?: 1.0
            val offsetLat = span / METERS_PER_DEG_LAT
            val offsetLon = span / (METERS_PER_DEG_LAT * cos(point.lat * PI / 180).coerceAtLeast(0.2))
            GeoPoint(
                (point.lat + sign * offsetLat * (dx / len)).coerceIn(-90.0, 90.0),
                (point.lon - sign * offsetLon * (dy / len)).coerceIn(-180.0, 180.0),
            )
        }

    fun spanMeters(polyline: List<GeoPoint>): Double =
        polyline.zipWithNext().sumOf { (a, b) -> distanceMeters(a, b) }

    fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val dLat = (b.lat - a.lat) * METERS_PER_DEG_LAT
        val dLon = (b.lon - a.lon) * METERS_PER_DEG_LAT * cos((a.lat + b.lat) / 2 * PI / 180)
        return hypot(dLat, dLon)
    }

    private const val METERS_PER_DEG_LAT = 111_320.0
}
