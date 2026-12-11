package ai.calistir.feature.leakreport

import ai.calistir.core.crypto.CryptoEngine
import java.util.Base64

data class DiagnosticSection(val name: String, val body: String)

data class DiagnosticsBundle(val ciphertextBase64: String, val keyPhrase: String, val sections: Int)

/**
 * Encrypted diagnostics export. Sections are compiled on device, sealed under
 * a one-time key, and only the ciphertext + phrase leave. No plaintext bundle
 * is ever written to disk.
 */
class Diagnostics(private val engine: CryptoEngine) {

    fun export(sections: List<DiagnosticSection>): DiagnosticsBundle {
        val key = engine.salt().copyOf(32)
        val plain = sections.joinToString("\n\n") { "## ${it.name}\n${it.body}" }.toByteArray()
        val sealed = engine.seal(key, AAD, plain)
        java.util.Arrays.fill(plain, 0)
        return DiagnosticsBundle(
            ciphertextBase64 = Base64.getEncoder().encodeToString(sealed),
            keyPhrase = key.joinToString("") { "%02x".format(it) },
            sections = sections.size,
        )
    }

    fun open(bundle: DiagnosticsBundle): String {
        val key = bundle.keyPhrase.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        return String(engine.open(key, AAD, Base64.getDecoder().decode(bundle.ciphertextBase64)))
    }

    private companion object {
        val AAD = "calistir.diagnostics.v1".toByteArray()
    }
}
