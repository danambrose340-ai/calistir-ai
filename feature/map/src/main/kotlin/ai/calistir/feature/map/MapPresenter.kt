package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapGeometry
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapStop
import ai.calistir.core.model.MapStyleId

/** Declarative frame the corridor screen hands to the presenter. */
data class MapPlan(
    val style: MapStyleId,
    val route: List<GeoPoint>,
    val stops: List<MapStop>,
    val corridor: List<GeoPoint>,
    val corridorBufferMeters: Int,
    val follow: FollowMode,
)

/**
 * The screen builds a [MapPlan]; the presenter is the only thing holding a
 * [MapRenderer]. Swapping WIRE for ATLAS is a constructor argument.
 */
class MapPresenter(private val renderer: MapRenderer) {

    fun present(host: MapRenderer.MapHost, plan: MapPlan) {
        MapGeometry.validateRoute(plan.route)
        MapGeometry.validateCorridor(plan.corridor, plan.corridorBufferMeters)
        renderer.attach(host)
        renderer.style(plan.style)
        renderer.setRoute(plan.route)
        renderer.setStops(plan.stops)
        renderer.setCorridor(plan.corridor, plan.corridorBufferMeters)
        renderer.setFollowMode(plan.follow)
        host.requestRender()
    }

    fun updateRoute(points: List<GeoPoint>) {
        MapGeometry.validateRoute(points)
        renderer.setRoute(points)
    }

    fun updateStops(stops: List<MapStop>) = renderer.setStops(stops)

    fun follow(mode: FollowMode) = renderer.setFollowMode(mode)

    fun detach() = renderer.detach()
}
