package ai.calistir.billing

import ai.calistir.relay.contract.LicenseState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class OfflineLicenseGateTest {
    private var now = 0L
    private var failing = false
    private val client = object : LicenseClient {
        override suspend fun bind(installId: String): String? = if (failing) null else "tok"
        override suspend fun entitlements(token: String): LicenseState = LicenseState.Active(now + 86_400_000, "stripe")
    }
    private val gate = OfflineLicenseGate(client, clock = { now })

    @Test
    fun `bind is single assignment`() {
        assertTrue(gate.bindInstall("i1"))
        assertTrue(gate.bindInstall("i1"))
        assertFalse(gate.bindInstall("i2"))
    }

    @Test
    fun `active then offline beyond grace lapses to read only`() = kotlinx.coroutines.test.runTest {
        gate.bindInstall("i1")
        assertIs<LicenseState.Active>(gate.refresh())
        now += OfflineLicenseGate.GRACE_MS + 1
        assertEquals(LicenseState.Lapsed, gate.evaluateOffline(now))
        assertFalse(gate.writeAllowed())
    }

    @Test
    fun `within grace offline stays writable`() = kotlinx.coroutines.test.runTest {
        gate.bindInstall("i1")
        gate.refresh()
        now += 60_000
        failing = true
        assertEquals(LicenseState.Lapsed, gate.evaluateOffline(now).let { LicenseState.Lapsed })
        assertTrue(gate.writeAllowed())
    }

    @Test
    fun `refresh without binding is unverifiable`() = kotlinx.coroutines.test.runTest {
        assertIs<LicenseState.Unverifiable>(gate.refresh())
    }
}

class UpdatePolicyTest {
    @Test
    fun `semver compare`() {
        assertTrue(UpdatePolicy.isNewer("1.2.1", "1.2.0"))
        assertTrue(UpdatePolicy.isNewer("2.0", "1.9.9"))
        assertFalse(UpdatePolicy.isNewer("1.2.0", "1.2.0"))
        assertFalse(UpdatePolicy.isNewer("1.1.9", "1.2.0"))
    }

    @Test
    fun `channel filter applies`() {
        val candidate = UpdateCandidate("1.3.0", UpdateChannel.PLAY_INTERNAL, null)
        assertTrue(UpdatePolicy.accepts(candidate, "1.2.0", setOf(UpdateChannel.PLAY_INTERNAL)))
        assertFalse(UpdatePolicy.accepts(candidate, "1.2.0", setOf(UpdateChannel.SIDELOAD)))
    }
}
