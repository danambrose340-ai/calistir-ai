package ai.calistir.engine.arrival

import ai.calistir.core.model.ArrivalEstimate
import ai.calistir.core.model.ArrivalSignal
import ai.calistir.core.model.ArrivalTracker
import ai.calistir.core.model.BlindIndex
import ai.calistir.core.model.EtaEvidence
import ai.calistir.core.model.EtaRung

/**
 * Three-rung ETA ladder, strongest evidence wins. With no evidence the
 * estimate stays unknown; a countdown is never fabricated.
 */
class ArrivalEstimator : ArrivalTracker {

    private val estimates = mutableMapOf<BlindIndex, ArrivalEstimate>()

    override suspend fun ingest(signal: ArrivalSignal) {
        val rung = when (signal.evidence) {
            is EtaEvidence.Live -> EtaRung.LIVE_LOCATION
            is EtaEvidence.Stated -> EtaRung.STATED_ETA
            is EtaEvidence.Geofence -> (signal.evidence as EtaEvidence.Geofence).rung
        }
        val existingRung = estimates[signal.contactId]?.rung
        if (existingRung != null && existingRung.ordinal < rung.ordinal) {
            return // keep the stronger rung
        }
        val at = when (val evidence = signal.evidence) {
            is EtaEvidence.Live -> evidence.updatedAtMillis
            is EtaEvidence.Stated -> evidence.atMillis
            is EtaEvidence.Geofence -> evidence.atMillis
        }
        val eta = when (val evidence = signal.evidence) {
            is EtaEvidence.Stated -> at + evidence.etaMinutes * 60_000L
            is EtaEvidence.Geofence -> when ((evidence as EtaEvidence.Geofence).rung) {
                EtaRung.GEOFENCE_400 -> at + (400_000.0 / SPEED_M_PER_MIN).toLong()
                EtaRung.GEOFENCE_120 -> at + (120_000.0 / SPEED_M_PER_MIN).toLong()
                else -> null
            }
            is EtaEvidence.Live -> null
        }
        estimates[signal.contactId] = ArrivalEstimate(
            contactId = signal.contactId,
            rung = rung,
            etaMillis = eta,
            confidence = when (rung) {
                EtaRung.LIVE_LOCATION -> 0.9
                EtaRung.STATED_ETA -> 0.6
                EtaRung.GEOFENCE_400 -> 0.7
                EtaRung.GEOFENCE_120 -> 0.85
            },
            updatedAtMillis = at,
        )
    }

    override fun estimate(contactId: BlindIndex): ArrivalEstimate? = estimates[contactId]

    fun unknown(contactId: BlindIndex): ArrivalEstimate = ArrivalEstimate(contactId, null, null, 0.0, 0)

    override fun clear(contactId: BlindIndex) {
        estimates.remove(contactId)
    }

    private companion object {
        const val SPEED_M_PER_MIN = 250.0
    }
}
