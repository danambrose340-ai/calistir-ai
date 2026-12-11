package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapGeometry
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapRendererId
import ai.calistir.core.model.MapStop
import ai.calistir.core.model.MapStyleId

/**
 * Phase-0 renderer stub. Records every call as a string so two implementations
 * can be diffed for parity; buffers calls made before [attach].
 */
open class RecordingMapRenderer(override val id: MapRendererId) : MapRenderer {
    val trace = mutableListOf<String>()
    private var attached = false
    private val pending = mutableListOf<String>()
    var host: MapRenderer.MapHost? = null
        private set

    private fun record(op: String) {
        if (attached) trace += op else pending += op
    }

    override fun attach(host: MapRenderer.MapHost) {
        if (attached) return
        this.host = host
        attached = true
        trace += "attach:${host.density}"
        trace += pending
        pending.clear()
        host.showAttribution("DRAW:${id.name}")
    }

    override fun setRoute(points: List<GeoPoint>) {
        MapGeometry.validateRoute(points)
        record("route:${points.size}:${points.joinToString(",") { "${it.lat}/${it.lon}" }}")
    }

    override fun setStops(stops: List<MapStop>) {
        record("stops:" + stops.sortedBy { it.seq }.joinToString("|") { "${it.seq}@${it.point.lat}/${it.point.lon}" })
    }

    override fun setCorridor(polygon: List<GeoPoint>, bufferMeters: Int) {
        MapGeometry.validateCorridor(polygon, bufferMeters)
        record("corridor:${polygon.size}:$bufferMeters")
    }

    override fun setFollowMode(mode: FollowMode) = record("follow:$mode")

    override fun style(style: MapStyleId) = record("style:$style")

    override fun detach() {
        if (!attached) return
        trace += "detach"
        attached = false
        host = null
    }
}

class StubWireRenderer : RecordingMapRenderer(MapRendererId.WIRE)

class StubAtlasRenderer : RecordingMapRenderer(MapRendererId.ATLAS)
