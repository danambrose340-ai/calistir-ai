package ai.calistir.app.security

import ai.calistir.core.crypto.CryptoEngine
import ai.calistir.core.crypto.KdfParams
import ai.calistir.feature.lock.credential.PinCredentialStore
import ai.calistir.feature.lock.state.LockMachine
import ai.calistir.feature.lock.state.PinRole
import androidx.compose.runtime.mutableStateOf

/**
 * Credentials are provisioned off the main thread at process start; the first
 * frame only waits for layout, never for a KDF. [ready] flips on the main
 * thread when the machine exists.
 */
object SecurityCore {

    private var engine: CryptoEngine? = null
    private var machine: LockMachine? = null
    var store: PinCredentialStore? = null
        private set

    val ready = mutableStateOf(false)

    fun provision(onMain: (() -> Unit) -> Unit) {
        if (machine != null) return
        Thread {
            val crypto = CryptoEngine()
            val pins = PinCredentialStore(crypto, KdfParams.Test).apply {
                set(PinRole.Real, "1111")
                set(PinRole.Decoy, "2222")
                set(PinRole.Duress, "9999")
            }
            engine = crypto
            store = pins
            val built = LockMachine(verifier = pins.verifier(), lastVolume = { "real" })
            machine = built
            onMain { ready.value = true }
        }.start()
    }

    fun machine(): LockMachine = checkNotNull(machine) { "security core not ready" }
}
