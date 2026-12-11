package ai.calistir.relay.contract

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Entitlement state. Lapse never destroys data, only write access. */
sealed interface LicenseState {
    data class Active(val expiresAtMillis: Long, val source: String) : LicenseState
    data class Grace(val untilMillis: Long) : LicenseState
    data object Lapsed : LicenseState
    data class Unverifiable(val reason: String) : LicenseState
}

/**
 * Install-bound, offline-tolerant gate. [writeAllowed] is false for
 * [LicenseState.Lapsed] so the ledger turns read-only rather than bricking a
 * live shift.
 */
interface LicenseGate {
    val state: StateFlow<LicenseState>
    fun writeAllowed(): Boolean
    fun isBound(): Boolean
    suspend fun refresh(): LicenseState
    fun bindInstall(installId: String): Boolean
}

class InMemoryLicenseGate(initial: LicenseState = LicenseState.Lapsed) : LicenseGate {
    private val flow = MutableStateFlow(initial)
    private var installId: String? = null
    override val state: StateFlow<LicenseState> = flow.asStateFlow()

    override fun writeAllowed(): Boolean = flow.value !is LicenseState.Lapsed

    override fun isBound(): Boolean = installId != null

    override suspend fun refresh(): LicenseState = flow.value

    override fun bindInstall(installId: String): Boolean {
        if (installId.isBlank()) return false
        val firstBind = this.installId == null
        if (!firstBind && this.installId != installId) return false
        this.installId = installId
        return true
    }

    fun force(state: LicenseState) {
        flow.value = state
    }
}
