package ai.calistir.feature.lock.security

import ai.calistir.core.crypto.KeyProvider
import ai.calistir.relay.contract.IntegrityOutcome
import ai.calistir.relay.contract.IntegrityReport
import ai.calistir.relay.contract.IntegrityReporter

/** Token source injected so Play services can be faked in tests. */
fun interface PlayTokenSource {
    suspend fun token(nonce: String): String?
}

/**
 * Combines the hardware chain with a Play Integrity token. Missing Play
 * services degrade to KEY_ONLY; the unlock path never waits on it.
 */
class AttestationReporter(
    private val installId: String,
    private val keys: KeyProvider,
    private val play: PlayTokenSource?,
    private val clock: () -> Long = System::currentTimeMillis,
) : IntegrityReporter {

    override suspend fun report(nonce: String): IntegrityOutcome {
        val attestation = keys.attestation()
            ?: return IntegrityOutcome.Unavailable("no hardware attestation")
        val token = runCatching { play?.token(nonce) }.getOrNull()
        return IntegrityOutcome.Reported(
            IntegrityReport(
                installId = installId,
                keyAttestationPem = attestation.chainPem,
                playIntegrityToken = token,
                verdict = if (token != null) IntegrityReport.Verdict.PLAY_VERIFIED else IntegrityReport.Verdict.KEY_ONLY,
                atMillis = clock(),
            ),
        )
    }
}
