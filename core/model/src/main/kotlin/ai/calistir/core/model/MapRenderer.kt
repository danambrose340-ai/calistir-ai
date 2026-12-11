package ai.calistir.core.model

/**
 * The only map API any screen may touch. WIRE (MapLibre) and ATLAS (Google)
 * both satisfy it; swapping is a constructor change, never a code change on
 * the screen.
 *
 * Lifecycle: [attach] once, any number of state calls, [detach] once. Calls
 * after detach are ignored. Calls before attach are buffered by the
 * implementation and flushed on attach.
 */
interface MapRenderer {
    /** Diagnostic identity only; screens must not branch on it. */
    val id: MapRendererId

    fun attach(host: MapHost)
    fun setRoute(points: List<GeoPoint>)
    fun setStops(stops: List<MapStop>)
    fun setCorridor(polygon: List<GeoPoint>, bufferMeters: Int)
    fun setFollowMode(mode: FollowMode)
    fun style(style: MapStyleId)
    fun detach()

    /** Renderer-agnostic surface handed to the renderer. */
    interface MapHost {
        val density: Float
        fun requestRender()
        fun showAttribution(text: String)
    }
}

enum class MapRendererId { WIRE, ATLAS, FAKE }

/** Rejects invalid route geometry the same way for every implementation. */
object MapGeometry {
    const val MIN_ROUTE_POINTS = 2
    const val MIN_CORRIDOR_POINTS = 3

    fun validateRoute(points: List<GeoPoint>) {
        require(points.size >= MIN_ROUTE_POINTS) { "route needs >= $MIN_ROUTE_POINTS points" }
    }

    fun validateCorridor(polygon: List<GeoPoint>, bufferMeters: Int) {
        require(polygon.size >= MIN_CORRIDOR_POINTS) { "corridor needs >= $MIN_CORRIDOR_POINTS points" }
        require(bufferMeters in 1..MAX_BUFFER) { "buffer $bufferMeters outside 1..$MAX_BUFFER" }
    }

    const val MAX_BUFFER = 2_000
}
