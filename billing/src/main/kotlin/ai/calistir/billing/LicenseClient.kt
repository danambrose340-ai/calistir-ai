package ai.calistir.billing

import ai.calistir.relay.contract.LicenseGate
import ai.calistir.relay.contract.LicenseState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Billing transport. Stripe lives behind this; the gate never sees HTTP.
 * Install binding is one-assignment; the client reports, it does not decide.
 */
interface LicenseClient {
    suspend fun bind(installId: String): String?
    suspend fun entitlements(token: String): LicenseState
}

/**
 * Offline-tolerant gate: an active entitlement is cached; beyond [graceMillis]
 * without a refresh the state lapses to read-only, never to data loss.
 */
class OfflineLicenseGate(
    private val client: LicenseClient,
    private val clock: () -> Long = System::currentTimeMillis,
    private val graceMillis: Long = GRACE_MS,
) : LicenseGate {

    private val flow = MutableStateFlow<LicenseState>(LicenseState.Lapsed)
    override val state: StateFlow<LicenseState> = flow.asStateFlow()
    private var installId: String? = null
    private var checkedAt = 0L

    override fun writeAllowed(): Boolean = flow.value !is LicenseState.Lapsed

    override fun isBound(): Boolean = installId != null

    override fun bindInstall(installId: String): Boolean {
        if (installId.isBlank()) return false
        if (this.installId != null) return this.installId == installId
        this.installId = installId
        return true
    }

    override suspend fun refresh(): LicenseState {
        val install = installId ?: return LicenseState.Unverifiable("no install binding")
        val now = clock()
        if (checkedAt != 0L && now - checkedAt < MIN_REFRESH_MS) return flow.value
        val token = client.bind(install) ?: return lapse(now, "bind failed")
        flow.value = client.entitlements(token)
        checkedAt = now
        return flow.value
    }

    /** Launch path: offline beyond grace becomes read-only. */
    fun evaluateOffline(now: Long): LicenseState {
        if (flow.value is LicenseState.Active && now - checkedAt > graceMillis) {
            flow.value = LicenseState.Lapsed
        }
        return flow.value
    }

    private fun lapse(now: Long, reason: String): LicenseState {
        flow.value = if (checkedAt != 0L && now - checkedAt <= graceMillis) {
            LicenseState.Grace(checkedAt + graceMillis)
        } else {
            LicenseState.Unverifiable(reason)
        }
        return flow.value
    }

    companion object {
        const val GRACE_MS = 14L * 24 * 60 * 60 * 1000
        const val MIN_REFRESH_MS = 6L * 60 * 60 * 1000
    }
}
