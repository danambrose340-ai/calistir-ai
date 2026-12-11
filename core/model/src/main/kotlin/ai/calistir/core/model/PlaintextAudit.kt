package ai.calistir.core.model

/**
 * The plaintext-surface inventory. Phase 1 fills evidence; the contract exists
 * now so a surface cannot be "handled" without a row and a test.
 */
enum class SurfaceId {
    LOCKSCREEN,
    APP_SWITCHER_THUMBNAIL,
    TASK_SNAPSHOT,
    CLIPBOARD,
    KEYBOARD_DICTIONARY,
    ASSISTANT_INDEX,
    LOGCAT,
    CLOUD_BACKUP,
    ADB_BACKUP,
    DATA_EXTRACTION,
    AUTOFILL,
    HOME_WIDGET,
    NOTIFICATION_BODY,
    SPLASH_SCREEN,
    SCREENSHOT_BUFFER,
    SQLITE_MAIN,
    SQLITE_JOURNAL,
    SQLITE_WAL,
    SHARED_PREFS,
    APP_FILES,
    THUMBNAIL_CACHE,
    TILE_CACHE,
    MEDIA_CACHE,
}

enum class SurfaceArea { OS, STORAGE, CACHE, TRANSPORT }

sealed interface Coverage {
    data class Covered(val evidence: String) : Coverage
    data object Uncovered : Coverage
    data class Exempt(val reason: String) : Coverage
}

data class SurfaceRow(
    val id: SurfaceId,
    val area: SurfaceArea,
    val requirement: String,
    val coverage: Coverage,
)

data class AuditSummary(
    val total: Int,
    val covered: Int,
    val uncovered: Int,
    val exempt: Int,
) {
    val passes: Boolean get() = uncovered == 0 && total == SurfaceId.entries.size
}

interface PlaintextAudit {
    fun rows(): List<SurfaceRow>
    fun summary(): AuditSummary = rows().let { list ->
        AuditSummary(
            total = list.size,
            covered = list.count { it.coverage is Coverage.Covered },
            uncovered = list.count { it.coverage is Coverage.Uncovered },
            exempt = list.count { it.coverage is Coverage.Exempt },
        )
    }
}

/** Phase-0 fake: every row present and open. */
class OpenPlaintextAudit : PlaintextAudit {
    override fun rows(): List<SurfaceRow> = SurfaceId.entries.map { id ->
        SurfaceRow(id, SurfaceArea.OS, requirement = "closed in phase 1", coverage = Coverage.Uncovered)
    }
}
