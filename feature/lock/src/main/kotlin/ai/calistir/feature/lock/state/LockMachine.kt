package ai.calistir.feature.lock.state

import ai.calistir.feature.lock.credential.PinVerifier

/**
 * The unlock state machine. Pure: no Android types, no clock, no I/O. The
 * shell feeds events and performs the drained effects.
 *
 * Laws:
 * - screen-off always locks, from every state, including Backoff and Burn.
 * - background over the grace window locks; inside it the overlay stays
 *   redacted but the session lives.
 * - a biometric opens the last active volume; with step-up policy it only
 *   reaches StepUp and PIN must follow.
 * - duress burns on entry; the burn offer after N wrong PINs needs consent.
 */
class LockMachine(
    private val config: LockConfig = LockConfig.Default(),
    private val verifier: PinVerifier,
    private val lastVolume: () -> String?,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    var state: UnlockState = UnlockState.Locked
        private set

    private var attempts = 0
    private var backgroundedAt: Long? = null
    private var pendingVolume: String? = null
    var burnNotice: Boolean = false
        private set

    fun dispatch(event: UnlockEvent): List<LockEffect> {
        val effects = mutableListOf<LockEffect>()
        when (event) {
            UnlockEvent.ScreenOff -> {
                backgroundedAt = null
                lockNow(effects)
            }
            is UnlockEvent.Backgrounded -> {
                backgroundedAt = event.atMillis
                if (state.isUnlocked) effects += LockEffect.ShowOverlayRedacted
            }
            is UnlockEvent.Foregrounded -> {
                val since = backgroundedAt
                backgroundedAt = null
                if (state.isUnlocked && since != null && event.atMillis - since > config.graceMillis) {
                    lockNow(effects)
                }
            }
            UnlockEvent.ManualLock -> lockNow(effects)
            UnlockEvent.RequestUnlock -> requestUnlock(effects)
            UnlockEvent.BiometricSucceeded -> onBiometricSucceeded(effects)
            is UnlockEvent.BiometricFailed -> {
                if (state is UnlockState.BiometricPrompt) {
                    effects += LockEffect.DismissBiometricPrompt
                    state = UnlockState.PinPad(stepUp = pendingVolume != null || state is UnlockState.StepUp)
                }
            }
            is UnlockEvent.PinEntered -> onPin(event.pin, event.atMillis, effects)
            UnlockEvent.Dismiss -> {
                effects += LockEffect.DismissBiometricPrompt
                effects += LockEffect.ShowOverlayRedacted
                if (!state.isUnlocked) state = UnlockState.Locked
            }
            UnlockEvent.AcceptBurn -> {
                effects += LockEffect.BurnEverything
                effects += LockEffect.ClearClipboard
                burnNotice = true
                state = UnlockState.Locked
            }
            UnlockEvent.DeclineBurn -> if (state is UnlockState.Burn) state = UnlockState.PinPad()
            is UnlockEvent.BackoffElapsed -> {
                if (state is UnlockState.Backoff && event.atMillis >= (state as UnlockState.Backoff).untilMillis) {
                    state = UnlockState.PinPad()
                }
            }
        }
        return effects
    }

    /** Re-lock without losing the volume memory. */
    private fun lockNow(effects: MutableList<LockEffect>) {
        if (state.isUnlocked) {
            pendingVolume = null
            effects += LockEffect.BroadcastLocked
        }
        effects += LockEffect.ClearClipboard
        effects += LockEffect.ShowOverlayRedacted
        effects += LockEffect.DismissBiometricPrompt
        state = UnlockState.Locked
    }

    private fun requestUnlock(effects: MutableList<LockEffect>) {
        when (val current = state) {
            is UnlockState.Real, is UnlockState.Decoy, UnlockState.BiometricPrompt, is UnlockState.PinPad -> return
            is UnlockState.Backoff -> if (clock() < current.untilMillis) return
            else -> Unit
        }
        state = if (config.allowBiometric) {
            effects += LockEffect.ShowBiometricPrompt
            UnlockState.BiometricPrompt
        } else {
            UnlockState.PinPad()
        }
    }

    private fun onBiometricSucceeded(effects: MutableList<LockEffect>) {
        if (state !is UnlockState.BiometricPrompt) return
        val volume = lastVolume() ?: REAL
        if (config.requireBiometricAndPin) {
            pendingVolume = volume
            effects += LockEffect.DismissBiometricPrompt
            state = UnlockState.StepUp
        } else {
            open(volume, effects)
        }
    }

    private fun onPin(pin: String, atMillis: Long, effects: MutableList<LockEffect>) {
        val current = state
        // Still backing off: the press is swallowed, the state stays.
        if (current is UnlockState.Backoff && atMillis < current.untilMillis) return
        when (val verdict = verifier.verify(pin)) {
            is PinVerdict.Matched -> {
                effects += LockEffect.DismissBiometricPrompt
                if (verdict.role is PinRole.Duress) {
                    effects += LockEffect.BurnEverything
                    effects += LockEffect.ClearClipboard
                    state = UnlockState.Locked
                    burnNotice = true
                    return
                }
                val volume = pendingVolume ?: when (verdict.role) {
                    PinRole.Decoy -> DECOY
                    else -> REAL
                }
                pendingVolume = null
                open(volume, effects)
            }
            PinVerdict.Wrong -> wrongPin(atMillis, effects)
        }
    }

    private fun wrongPin(atMillis: Long, effects: MutableList<LockEffect>) {
        attempts++
        when {
            attempts >= config.burnAfterAttempts -> {
                state = UnlockState.Burn
                effects += LockEffect.ShowOverlayRedacted
            }
            attempts >= ATTEMPTS_BEFORE_BACKOFF -> {
                val exponent = (attempts - ATTEMPTS_BEFORE_BACKOFF).coerceAtMost(MAX_DOUBLING)
                val wait = config.backoffBaseMillis shl exponent
                state = UnlockState.Backoff(atMillis + wait, attempts)
                effects += LockEffect.ShowOverlayRedacted
            }
            else -> state = UnlockState.PinPad(stepUp = pendingVolume != null)
        }
    }

    private fun open(volume: String, effects: MutableList<LockEffect>) {
        val decoy = volume == DECOY
        if (decoy) {
            state = UnlockState.Decoy(volume)
            effects += LockEffect.OpenDecoyVolume
        } else {
            state = UnlockState.Real(volume)
            effects += LockEffect.OpenRealVolume
        }
        effects += LockEffect.HideOverlay
    }

    val attemptCount: Int get() = attempts

    companion object {
        const val ATTEMPTS_BEFORE_BACKOFF = 5
        private const val MAX_DOUBLING = 10
        const val REAL = "real"
        const val DECOY = "decoy"
    }
}
