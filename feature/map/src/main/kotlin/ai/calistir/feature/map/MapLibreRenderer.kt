package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapGeometry
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapRendererId
import ai.calistir.core.model.MapStop
import ai.calistir.core.model.MapStyleId
import ai.calistir.feature.map.wire.WireStyle
import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/**
 * WIRE: MapLibre over Protomaps PMTiles, fully offline. Owns its MapView in
 * the supplied container and a single overlay view above it. Any call before
 * the map is ready is buffered and replayed once the style loads.
 */
class MapLibreRenderer(
    private val context: Context,
    private val container: ViewGroup,
) : MapRenderer {

    override val id = MapRendererId.WIRE

    private var map: MapView? = null
    private val overlay = WireOverlayView(context)
    private var host: MapRenderer.MapHost? = null
    private var ready = false
    private val pending = mutableListOf<(MapView) -> Unit>()
    private var follow = FollowMode.NONE

    override fun attach(host: MapRenderer.MapHost) {
        if (this.host != null) return
        this.host = host
        val view = MapView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }
        container.addView(view)
        container.addView(overlay)
        map = view
        host.showAttribution(ATTRIBUTION)
        view.getMapAsync { mapbox ->
            mapbox.setStyle(Style.Builder().fromJson(WireStyle.json())) { style ->
                ready = true
                overlay.project = { point ->
                    mapbox.projection.toScreenLocation(LatLng(point.lat, point.lon)).let { it.x to it.y }
                }
                ProtomapsSource.build(style, WireStyle.SOURCE)
                pending.forEach { it(view) }
                pending.clear()
                overlay.refresh()
            }
        }
    }

    override fun setRoute(points: List<GeoPoint>) {
        MapGeometry.validateRoute(points)
        overlay.route = points
        overlay.invalidate()
        whenReady { it.getMapAsync { mapbox ->
            mapbox.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(points.first().lat, points.first().lon), ROUTE_ZOOM), 1)
        } }
    }

    override fun setStops(stops: List<MapStop>) {
        overlay.stops = stops.sortedBy { it.seq }
        overlay.invalidate()
    }

    override fun setCorridor(polygon: List<GeoPoint>, bufferMeters: Int) {
        MapGeometry.validateCorridor(polygon, bufferMeters)
        overlay.corridor = polygon
        overlay.invalidate()
    }

    override fun setFollowMode(mode: FollowMode) {
        follow = mode
        val mapbox = map ?: return
        whenReady { _, ->
            mapbox.getMapAsync {
                it.uiSettings.isRotateGesturesEnabled = mode == FollowMode.NONE
                if (mode == FollowMode.NORTH_UP) it.resetNorth()
            }
        }
    }

    override fun style(style: MapStyleId) {
        if (style == MapStyleId.ATLAS_MUTED) return
        overlay.invalidate()
    }

    override fun detach() {
        map?.onPause()
        map?.onStop()
        container.removeView(overlay)
        map?.let(container::removeView)
        map = null
        host = null
        ready = false
    }

    fun lifecycleOnStart() = map?.onStart()
    fun lifecycleOnResume() = map?.onResume()
    fun lifecycleOnPause() = map?.onPause()
    fun lifecycleOnStop() = map?.onStop()
    fun lifecycleOnDestroy() = map?.onDestroy()

    private fun whenReady(block: (MapView) -> Unit) {
        val view = map ?: return
        if (ready) block(view) else pending += block
    }

    private companion object {
        const val ATTRIBUTION = WireStyle.ATTRIBUTION
        const val ROUTE_ZOOM = 13.5
    }
}
