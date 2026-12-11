package ai.calistir.core.model

data class Place(
    val id: String,
    val point: GeoPoint,
    val label: String,
    val tags: Set<PlaceTag> = emptySet(),
    val expectsClosure: Boolean = false,
) {
    init {
        require(id.isNotBlank()) { "id" }
        require(label.isNotBlank()) { "label" }
    }
}

enum class PlaceTag { QUIET, NO_POLICE, LIT, PAST_SUCCESS, RESIDENTIAL, COMMERCIAL, BUSY, SHELTERED }

/** Operator-specific, decaying memory about a place. */
data class PlaceMemory(
    val placeId: String,
    val tag: PlaceTag,
    val weight: Double,
    val lastSeenMillis: Long,
)

data class ScoreContext(
    val nowMillis: Long,
    val tier: Tier,
    val origin: GeoPoint,
    val destination: GeoPoint,
    val memories: List<PlaceMemory> = emptyList(),
    val detourCapMinutes: Int = 5,
)

data class ScoredPlace(
    val place: Place,
    val score: Double,
    val hardGateFailures: List<HardGate> = emptyList(),
) {
    val eligible: Boolean get() = hardGateFailures.isEmpty()
}

/** Hard gates always beat weights. */
enum class HardGate { CLOSED, DETOUR_OVER_CAP, WRONG_SIDE_OF_ROUTE }


interface PlaceScorer {
    fun score(candidates: List<Place>, context: ScoreContext): List<ScoredPlace>
}
