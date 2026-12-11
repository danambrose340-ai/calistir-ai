package ai.calistir.feature.corridor.overlay

import ai.calistir.core.model.GeoPoint
import android.content.Intent
import android.net.Uri

/**
 * Navigation handoff. In-app follow mode is the primary path on WIRE; this
 * intent is only for "open in Google Maps", with waypoints appended in order.
 */
object Handoff {

    fun intent(destination: GeoPoint, waypoints: List<GeoPoint>, travelMode: String = "d"): Intent {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse(uri(destination, waypoints, travelMode))
        intent.setPackage(MAPS_PACKAGE)
        return intent
    }

    /** Pure URI string; the Intent wrapper is a thin shell over it. */
    fun uri(destination: GeoPoint, waypoints: List<GeoPoint>, travelMode: String = "d"): String =
        buildString {
            append("google.navigation:q=")
            append(destination.lat).append(',').append(destination.lon)
            append("&mode=").append(travelMode)
            if (waypoints.isNotEmpty()) {
                append("&waypoints=")
                append(waypoints.take(MAX_WAYPOINTS).joinToString("|") { "${it.lat},${it.lon}" })
            }
        }

    fun inAppFirst(): Boolean = true

    const val MAPS_PACKAGE = "com.google.android.apps.maps"
    private const val MAX_WAYPOINTS = 9
}
