package ai.calistir.feature.settings.hardening

import java.security.MessageDigest

/**
 * SPKI pins for the relay. Pinning is off for WIRE navigation (no calls) and
 * on for relay/licence; a pin set lists current + next so rotation cannot
 * brick an install.
 */
class CertPins(private val pins: Map<String, Set<String>>) {

    fun pinned(host: String): Boolean = pins.containsKey(host)

    fun matches(host: String, encodedPublicKey: ByteArray): Boolean {
        val allowed = pins[host] ?: return true
        val digest = MessageDigest.getInstance("SHA-256").digest(encodedPublicKey)
        val base64 = java.util.Base64.getEncoder().encodeToString(digest)
        return allowed.any { pin -> MessageDigest.isEqual(pin.toByteArray(), base64.toByteArray()) }
    }
}
