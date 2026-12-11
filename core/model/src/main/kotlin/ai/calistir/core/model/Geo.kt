package ai.calistir.core.model

data class GeoPoint(val lat: Double, val lon: Double) {
    init {
        require(lat in -90.0..90.0) { "lat $lat out of range" }
        require(lon in -180.0..180.0) { "lon $lon out of range" }
    }
}

data class MapStop(
    val id: String,
    val seq: Int,
    val point: GeoPoint,
    val label: String,
    val kind: StopKind,
) {
    init {
        require(seq >= 0) { "seq" }
        require(label.length <= MAX_LABEL) { "label too long" }
    }

    companion object {
        const val MAX_LABEL = 24
    }
}

enum class StopKind { CUSTOMER, MEETING_POINT, WAYPOINT, CURRENT }

enum class FollowMode { NONE, FOLLOW_HEADING_UP, NORTH_UP }

enum class MapStyleId { WIRE_DEFAULT, ATLAS_MUTED }
