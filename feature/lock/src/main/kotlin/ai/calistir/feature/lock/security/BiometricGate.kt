package ai.calistir.feature.lock.security

import androidx.biometric.BiometricManager

/** What the device can actually satisfy for this app. */
enum class BiometricCapability { STRONG, NONE }

object BiometricGate {

    /** Class 2 never unlocks on its own; it falls through to PIN. */
    fun capabilityOf(canAuthenticate: Int): BiometricCapability = when (canAuthenticate) {
        BiometricManager.BIOMETRIC_SUCCESS -> BiometricCapability.STRONG
        else -> BiometricCapability.NONE
    }

    fun canUseStrong(manager: BiometricManager): Boolean =
        manager.canAuthenticate(STRONG) == BiometricManager.BIOMETRIC_SUCCESS

    const val STRONG = BiometricManager.Authenticators.BIOMETRIC_STRONG
    const val STRONG_OR_DEVICE = BiometricManager.Authenticators.BIOMETRIC_STRONG or
        BiometricManager.Authenticators.DEVICE_CREDENTIAL
}
