package ai.calistir.feature.leakreport

import ai.calistir.core.crypto.CryptoEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiagnosticsTest {
    @Test
    fun `bundle round-trips encrypted`() {
        val diagnostics = Diagnostics(CryptoEngine())
        val bundle = diagnostics.export(listOf(DiagnosticSection("build", "version=1")))
        assertFalse(bundle.ciphertextBase64.contains("version=1"))
        assertEquals(64, bundle.keyPhrase.length)
        assertTrue(diagnostics.open(bundle).contains("version=1"))
    }
}
