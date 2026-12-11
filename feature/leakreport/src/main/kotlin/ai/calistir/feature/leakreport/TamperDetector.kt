package ai.calistir.feature.leakreport

import java.security.MessageDigest

/** What the environment probe found; all data, no policy here. */
data class TamperSignals(
    val rooted: Boolean,
    val frida: Boolean,
    val emulator: Boolean,
    val debugger: Boolean,
)

sealed interface TamperVerdict {
    data class Clean(val signals: TamperSignals) : TamperVerdict
    data class Suspicious(val signals: TamperSignals, val reasons: List<String>) : TamperVerdict
}

/**
 * Classifies signals. Only a signature mismatch refuses to run: a rooted
 * device is normal and must not brick a live shift.
 */
object TamperDetector {

    fun classify(signals: TamperSignals, signatureOk: Boolean): TamperVerdict {
        val reasons = buildList {
            if (signals.rooted) add("root")
            if (signals.frida) add("frida")
            if (signals.emulator) add("emulator")
            if (signals.debugger) add("debugger")
            if (!signatureOk) add("signature mismatch")
        }
        return if (reasons.isEmpty()) TamperVerdict.Clean(signals) else TamperVerdict.Suspicious(signals, reasons)
    }

    fun refusesToRun(verdict: TamperVerdict): Boolean =
        verdict is TamperVerdict.Suspicious && verdict.reasons.contains("signature mismatch")

    /** Pinned APK digest check; both sides are SHA-256 hex. */
    fun signatureMatches(actual: ByteArray, pinnedHex: String): Boolean {
        val hex = MessageDigest.getInstance("SHA-256").digest(actual).joinToString("") { "%02x".format(it) }
        return MessageDigest.isEqual(hex.toByteArray(), pinnedHex.lowercase().toByteArray())
    }
}
