package ai.calistir.feature.leakreport

import java.security.MessageDigest

/**
 * Daily hash over six watched settings. A change means something touched the
 * device posture; the alert shows which key moved, not just "changed".
 */
class DriftMonitor(private val watched: List<String>, private val read: (String) -> String) {

    fun snapshot(): Map<String, String> = watched.associateWith(::keyDigest)

    fun digest(): String {
        val md = MessageDigest.getInstance("SHA-256")
        snapshot().toSortedMap().forEach { (key, value) -> md.update("$key=$value\n".toByteArray()) }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    /** Keys whose current digest differs from the baseline. */
    fun changed(baseline: Map<String, String>): List<String> =
        watched.filter { key -> baseline[key] != keyDigest(key) }

    fun keyDigest(key: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("$key=${read(key)}".toByteArray())
            .joinToString("") { "%02x".format(it) }

    companion object {
        val WATCHED = listOf(
            "adb.enabled",
            "developer.options",
            "usb.debugging",
            "animator.scale",
            "installer.package",
            "biometric.enrolled",
        )
    }
}
