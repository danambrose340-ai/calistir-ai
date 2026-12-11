package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapGeometry
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapRendererId
import ai.calistir.core.model.MapStop
import ai.calistir.core.model.MapStyleId
import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions

/**
 * ATLAS: Google geography behind the same contract. Opt-in, needs a key and
 * network; the HUD fidelity is reduced to what Google exposes. Any call
 * before the map is ready is buffered.
 */
class AtlasRenderer(
    private val context: Context,
    private val container: ViewGroup,
) : MapRenderer {

    override val id = MapRendererId.ATLAS

    private var map: MapView? = null
    private var google: GoogleMap? = null
    private val overlay = WireOverlayView(context)
    private var host: MapRenderer.MapHost? = null
    private val pending = mutableListOf<(GoogleMap) -> Unit>()

    override fun attach(host: MapRenderer.MapHost) {
        if (this.host != null) return
        this.host = host
        val view = MapView(context)
        container.addView(view)
        container.addView(overlay)
        map = view
        host.showAttribution(GOOGLE_ATTRIBUTION)
        view.getMapAsync { map ->
            google = map
            val styleId = context.resources.getIdentifier("atlas_style", "raw", context.packageName)
            if (styleId != 0) {
                map.setMapStyle(MapStyleOptions.loadRawResourceStyle(context, styleId))
            }
            map.uiSettings.isMapToolbarEnabled = false
            map.uiSettings.isCompassEnabled = false
            overlay.project = { point ->
                map.projection.toScreenLocation(LatLng(point.lat, point.lon)).let { it.x.toFloat() to it.y.toFloat() }
            }
            pending.forEach { it(map) }
            pending.clear()
            overlay.invalidate()
        }
    }

    override fun setRoute(points: List<GeoPoint>) {
        MapGeometry.validateRoute(points)
        overlay.route = points
        overlay.invalidate()
        withMap { it.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(points.first().lat, points.first().lon), 13.5f)) }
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

    override fun setFollowMode(mode: FollowMode) = withMap { it.uiSettings.isRotateGesturesEnabled = mode == FollowMode.NONE }

    override fun style(style: MapStyleId) {
        if (style == MapStyleId.WIRE_DEFAULT) return
        overlay.invalidate()
    }

    override fun detach() {
        map?.onPause()
        map?.onStop()
        container.removeView(overlay)
        map?.let(container::removeView)
        map = null
        google = null
        host = null
    }

    fun lifecycleOnStart() = map?.onStart()
    fun lifecycleOnResume() = map?.onResume()
    fun lifecycleOnPause() = map?.onPause()
    fun lifecycleOnStop() = map?.onStop()
    fun lifecycleOnDestroy() = map?.onDestroy()

    private fun withMap(block: (GoogleMap) -> Unit) {
        google?.let(block) ?: pending.add(block)
    }

    private companion object {
        const val GOOGLE_ATTRIBUTION = "© Google · ATLAS (online only)"
    }
}
