package ai.calistir.feature.lock.security

import ai.calistir.feature.lock.state.PinRole

/** Stable TalkBack labels so the pad is usable without sight. */
object PinPadSemantics {
    fun digit(d: Int): String = "digit $d"
    const val BACKSPACE = "delete last digit"
    const val SUBMIT = "submit pin"
    const val LENGTH_HINT = "pin entered, %d of 4 to 12 digits"

    fun roleLabel(role: PinRole): String = when (role) {
        PinRole.Real -> "real volume pin"
        PinRole.Decoy -> "decoy volume pin"
        PinRole.Duress -> "duress pin, burns on entry"
    }

    fun announcement(state: Any): String = when (state) {
        is ai.calistir.feature.lock.state.UnlockState.Backoff -> "Too many attempts. Wait before trying again."
        else -> ""
    }
}
