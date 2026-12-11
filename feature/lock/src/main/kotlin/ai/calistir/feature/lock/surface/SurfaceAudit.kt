package ai.calistir.feature.lock.surface

import ai.calistir.core.model.Coverage
import ai.calistir.core.model.PlaintextAudit
import ai.calistir.core.model.SurfaceArea
import ai.calistir.core.model.SurfaceId
import ai.calistir.core.model.SurfaceRow

/**
 * The 23-row inventory with the control and the test that proves it. An
 * uncovered row is a phase failure; [Coverage.Exempt] needs a written reason.
 */
class SurfaceAudit : PlaintextAudit {

    override fun rows(): List<SurfaceRow> = entries

    private fun row(id: SurfaceId, area: SurfaceArea, requirement: String, evidence: String) =
        SurfaceRow(id, area, requirement, Coverage.Covered(evidence))

    private fun exempt(id: SurfaceId, area: SurfaceArea, requirement: String, reason: String) =
        SurfaceRow(id, area, requirement, Coverage.Exempt(reason))

    private val entries: List<SurfaceRow> = listOf(
        row(SurfaceId.LOCKSCREEN, SurfaceArea.OS, "no preview without unlock", "WindowSurface.secure / WindowSurfaceTest"),
        row(SurfaceId.APP_SWITCHER_THUMBNAIL, SurfaceArea.OS, "no live thumbnail", "setRecentsScreenshotEnabled(false) / WindowSurfaceTest"),
        row(SurfaceId.TASK_SNAPSHOT, SurfaceArea.OS, "snapshot blocked", "FLAG_SECURE / WindowSurfaceTest"),
        row(SurfaceId.CLIPBOARD, SurfaceArea.OS, "sensitive flag + 20 s clear", "ClipboardSurfaceTest"),
        row(SurfaceId.KEYBOARD_DICTIONARY, SurfaceArea.OS, "no learned words", "SensitiveInputTest"),
        exempt(SurfaceId.ASSISTANT_INDEX, SurfaceArea.OS, "no assistant index", "no AppSearch/ContentProvider registered; manifest has no searchable meta-data"),
        row(SurfaceId.LOGCAT, SurfaceArea.OS, "release logs carry lengths only", "LogsTest"),
        row(SurfaceId.CLOUD_BACKUP, SurfaceArea.OS, "no cloud backup", "manifest allowBackup=false / SurfaceManifestTest"),
        row(SurfaceId.ADB_BACKUP, SurfaceArea.OS, "no adb backup", "allowBackup=false / SurfaceManifestTest"),
        row(SurfaceId.DATA_EXTRACTION, SurfaceArea.OS, "transfer rules exclude vault", "data_extraction_rules.xml / SurfaceManifestTest"),
        row(SurfaceId.AUTOFILL, SurfaceArea.OS, "autofill off", "importantForAutofill=no / SurfaceManifestTest"),
        exempt(SurfaceId.HOME_WIDGET, SurfaceArea.OS, "no widget", "no AppWidgetProvider in the tree; row reopens if a widget ships"),
        row(SurfaceId.NOTIFICATION_BODY, SurfaceArea.OS, "body redacted per setting", "NotificationsTest"),
        exempt(SurfaceId.SPLASH_SCREEN, SurfaceArea.OS, "static splash, no content", "windowBackground is a flat colour; API 31 splash shows the icon only"),
        row(SurfaceId.SCREENSHOT_BUFFER, SurfaceArea.OS, "capture blocked", "FLAG_SECURE / WindowSurfaceTest"),
        row(SurfaceId.SQLITE_MAIN, SurfaceArea.STORAGE, "encrypted pages", "SqlCipherStoreTest"),
        row(SurfaceId.SQLITE_JOURNAL, SurfaceArea.STORAGE, "journal encrypted", "journal_mode DELETE under SQLCipher / SqlCipherStoreTest"),
        row(SurfaceId.SQLITE_WAL, SurfaceArea.STORAGE, "no plaintext WAL", "journal_mode DELETE (no WAL) / SqlCipherStoreTest"),
        row(SurfaceId.SHARED_PREFS, SurfaceArea.STORAGE, "hashed keys, sealed values", "HashedPrefsTest"),
        row(SurfaceId.APP_FILES, SurfaceArea.STORAGE, "no plaintext files", "VaultPolicyTest"),
        row(SurfaceId.THUMBNAIL_CACHE, SurfaceArea.CACHE, "encrypted, 24 h purge", "EncryptedCacheTest"),
        row(SurfaceId.TILE_CACHE, SurfaceArea.CACHE, "encrypted, 24 h purge", "EncryptedCacheTest"),
        row(SurfaceId.MEDIA_CACHE, SurfaceArea.CACHE, "encrypted, 24 h purge", "EncryptedCacheTest"),
    )

    init {
        val ids = entries.map { it.id }
        check(ids.size == SurfaceId.entries.size) { "surface rows ${ids.size} != ${SurfaceId.entries.size}" }
        check(ids.toSet().size == ids.size) { "duplicate surface row" }
    }
}
