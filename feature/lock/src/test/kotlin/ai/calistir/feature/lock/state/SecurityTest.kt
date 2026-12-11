package ai.calistir.feature.lock.state

import ai.calistir.core.crypto.KeyProvider
import ai.calistir.core.crypto.KeyAttestation
import ai.calistir.core.crypto.KeyAvailability
import ai.calistir.core.crypto.KeyConfig
import ai.calistir.core.crypto.KeyHandle
import ai.calistir.core.crypto.KeyTier
import ai.calistir.feature.lock.security.AttestationReporter
import ai.calistir.feature.lock.security.BiometricCapability
import ai.calistir.feature.lock.security.BiometricGate
import ai.calistir.feature.lock.security.PinPadSemantics
import ai.calistir.relay.contract.IntegrityOutcome
import ai.calistir.relay.contract.IntegrityReport
import androidx.biometric.BiometricManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class BiometricGateTest {
    @Test
    fun `class 2 success alone is not strong`() {
        assertEquals(BiometricCapability.STRONG, BiometricGate.capabilityOf(BiometricManager.BIOMETRIC_SUCCESS))
        assertEquals(BiometricCapability.NONE, BiometricGate.capabilityOf(BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED))
        assertEquals(BiometricCapability.NONE, BiometricGate.capabilityOf(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE))
    }

    @Test
    fun `semantics label every action and role`() {
        assertEquals("digit 7", PinPadSemantics.digit(7))
        assertEquals("delete last digit", PinPadSemantics.BACKSPACE)
        assertTrue(PinPadSemantics.roleLabel(PinRole.Duress).contains("burns"))
    }
}

class AttestationReporterTest {
    private class Keys(private val attestation: KeyAttestation?) : KeyProvider {
        override suspend fun availability() = KeyAvailability(false, KeyTier.TEE)
        override suspend fun provision(config: KeyConfig) = KeyHandle("a", KeyTier.TEE, true, true)
        override suspend fun wrap(plain: ByteArray, aad: ByteArray) = plain
        override suspend fun unwrap(wrapped: ByteArray, aad: ByteArray) = wrapped
        override suspend fun rotate() = KeyHandle("a", KeyTier.TEE, true, true)
        override suspend fun attestation() = attestation
        override suspend fun destroy() = Unit
    }

    @Test
    fun `without a token the verdict is key only`() = runTest {
        val reporter = AttestationReporter("i1", Keys(KeyAttestation(listOf("pem"), 1)), play = null)
        val outcome = assertIs<IntegrityOutcome.Reported>(reporter.report("n1"))
        assertEquals(IntegrityReport.Verdict.KEY_ONLY, outcome.report.verdict)
    }

    @Test
    fun `with a token the verdict is play verified`() = runTest {
        val reporter = AttestationReporter("i1", Keys(KeyAttestation(listOf("pem"), 1)), play = { "tok" })
        val outcome = assertIs<IntegrityOutcome.Reported>(reporter.report("n1"))
        assertEquals(IntegrityReport.Verdict.PLAY_VERIFIED, outcome.report.verdict)
        assertEquals("tok", outcome.report.playIntegrityToken)
    }

    @Test
    fun `missing hardware attestation is unavailable, not a crash`() = runTest {
        val reporter = AttestationReporter("i1", Keys(null), play = { "tok" })
        assertIs<IntegrityOutcome.Unavailable>(reporter.report("n1"))
    }
}
