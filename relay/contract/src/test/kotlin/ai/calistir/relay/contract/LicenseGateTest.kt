package ai.calistir.relay.contract

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LicenseGateContractTest {
    @Test
    fun `lapse is read-only but never unbinds`() = runTest {
        val gate = InMemoryLicenseGate(LicenseState.Active(expiresAtMillis = 100, source = "stripe"))
        assertTrue(gate.bindInstall("install-1"))
        assertTrue(gate.writeAllowed())
        gate.force(LicenseState.Lapsed)
        assertFalse(gate.writeAllowed())
        assertTrue(gate.isBound(), "lapse must not unbind the install")
        gate.force(LicenseState.Grace(untilMillis = 200))
        assertTrue(gate.writeAllowed())
    }

    @Test
    fun `install id is single-assignment`() {
        val gate = InMemoryLicenseGate()
        assertTrue(gate.bindInstall("install-1"))
        assertTrue(gate.bindInstall("install-1"))
        assertFalse(gate.bindInstall("install-2"))
        assertFalse(gate.bindInstall(" "))
    }
}
