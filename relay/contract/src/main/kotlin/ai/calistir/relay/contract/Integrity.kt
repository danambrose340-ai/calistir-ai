package ai.calistir.relay.contract

/** What the relay learns about a device. Values are not secrets. */
data class IntegrityReport(
    val installId: String,
    val keyAttestationPem: List<String>,
    val playIntegrityToken: String?,
    val verdict: Verdict,
    val atMillis: Long,
) {
    enum class Verdict { UNVERIFIED, KEY_ONLY, PLAY_VERIFIED }
}

sealed interface IntegrityOutcome {
    data class Reported(val report: IntegrityReport) : IntegrityOutcome
    data class Unavailable(val reason: String) : IntegrityOutcome
}

/**
 * Reports attestation to the relay. Never blocks unlock: the caller gets
 * UNVERIFIED and continues when Play services are missing.
 */
interface IntegrityReporter {
    suspend fun report(nonce: String): IntegrityOutcome
}
