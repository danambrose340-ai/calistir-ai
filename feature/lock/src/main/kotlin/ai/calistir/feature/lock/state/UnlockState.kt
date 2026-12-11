package ai.calistir.feature.lock.state

/** Operator-facing unlock state. Sealed: every transition site is total. */
sealed interface UnlockState {
    val isUnlocked: Boolean get() = false
    val isRedacted: Boolean get() = true

    data object Locked : UnlockState
    data object BiometricPrompt : UnlockState
    data class PinPad(val stepUp: Boolean = false) : UnlockState
    data class Backoff(val untilMillis: Long, val attempt: Int) : UnlockState
    data class Real(val volume: String) : UnlockState {
        override val isUnlocked = true
        override val isRedacted = false
    }
    data class Decoy(val volume: String) : UnlockState {
        override val isUnlocked = true
        override val isRedacted = false
    }
    data object StepUp : UnlockState
    data object Burn : UnlockState
}

sealed interface LockConfig {
    val graceMillis: Long
    val backoffBaseMillis: Long
    val burnAfterAttempts: Int
    val allowBiometric: Boolean
    val requireBiometricAndPin: Boolean

    data class Default(
        override val graceMillis: Long = 15_000,
        override val backoffBaseMillis: Long = 30_000,
        override val burnAfterAttempts: Int = 10,
        override val allowBiometric: Boolean = true,
        override val requireBiometricAndPin: Boolean = false,
    ) : LockConfig
}

/** Side effects the shell must perform; the machine never touches the OS. */
sealed interface LockEffect {
    data object ShowBiometricPrompt : LockEffect
    data object DismissBiometricPrompt : LockEffect
    data object HideOverlay : LockEffect
    data object ShowOverlayRedacted : LockEffect
    data object OpenRealVolume : LockEffect
    data object OpenDecoyVolume : LockEffect
    data object BurnEverything : LockEffect
    data object ClearClipboard : LockEffect
    data object BroadcastLocked : LockEffect
}

sealed interface PinRole {
    data object Real : PinRole
    data object Decoy : PinRole
    data object Duress : PinRole
}

sealed interface UnlockEvent {
    data object ScreenOff : UnlockEvent
    data class Backgrounded(val atMillis: Long) : UnlockEvent
    data class Foregrounded(val atMillis: Long) : UnlockEvent
    data object ManualLock : UnlockEvent
    data object RequestUnlock : UnlockEvent
    data object BiometricSucceeded : UnlockEvent
    data class BiometricFailed(val atMillis: Long) : UnlockEvent
    data class PinEntered(val pin: String, val atMillis: Long) : UnlockEvent
    data object Dismiss : UnlockEvent
    data object AcceptBurn : UnlockEvent
    data object DeclineBurn : UnlockEvent
    data class BackoffElapsed(val atMillis: Long) : UnlockEvent
}

sealed interface PinVerdict {
    data class Matched(val role: PinRole) : PinVerdict
    data object Wrong : PinVerdict
}
