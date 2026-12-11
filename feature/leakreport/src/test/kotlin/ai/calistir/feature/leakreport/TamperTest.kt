package ai.calistir.feature.leakreport

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TamperTest {
    private val clean = TamperSignals(false, false, false, false)

    @Test
    fun `clean device has no reasons`() {
        assertIs<TamperVerdict.Clean>(TamperDetector.classify(clean, signatureOk = true))
    }

    @Test
    fun `root and frida are suspicious but runnable`() {
        val verdict = assertIs<TamperVerdict.Suspicious>(TamperDetector.classify(clean.copy(rooted = true, frida = true), true))
        assertEquals(listOf("root", "frida"), verdict.reasons)
        assertFalse(TamperDetector.refusesToRun(verdict))
    }

    @Test
    fun `signature mismatch refuses to run`() {
        val verdict = assertIs<TamperVerdict.Suspicious>(TamperDetector.classify(clean, signatureOk = false))
        assertTrue(TamperDetector.refusesToRun(verdict))
    }

    @Test
    fun `digest pin compares constant time`() {
        val body = "apk-bytes".toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(body)
        val hex = digest.joinToString("") { "%02x".format(it) }
        assertTrue(TamperDetector.signatureMatches(body, hex))
        assertFalse(TamperDetector.signatureMatches(body, hex.dropLast(1) + "0"))
    }
}
