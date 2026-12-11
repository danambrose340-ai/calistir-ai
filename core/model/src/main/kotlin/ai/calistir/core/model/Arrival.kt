package ai.calistir.core.model

/** Ladder rungs, strongest first. Never invent an rung below the evidence. */
enum class EtaRung { LIVE_LOCATION, STATED_ETA, GEOFENCE_400, GEOFENCE_120 }

sealed interface EtaEvidence {
    data class Live(val updatedAtMillis: Long) : EtaEvidence
    data class Stated(val atMillis: Long, val etaMinutes: Int) : EtaEvidence
    data class Geofence(val atMillis: Long, val rung: EtaRung) : EtaEvidence
}

/** [etaMillis] is null when the evidence does not justify a countdown. */
data class ArrivalEstimate(
    val contactId: BlindIndex,
    val rung: EtaRung?,
    val etaMillis: Long?,
    val confidence: Double,
    val updatedAtMillis: Long,
) {
    val isUnknown: Boolean get() = rung == null && etaMillis == null
}

data class ArrivalSignal(
    val contactId: BlindIndex,
    val evidence: EtaEvidence,
    val distanceMeters: Double? = null,
)

interface ArrivalTracker {
    suspend fun ingest(signal: ArrivalSignal)
    fun estimate(contactId: BlindIndex): ArrivalEstimate?
    fun clear(contactId: BlindIndex)
}
