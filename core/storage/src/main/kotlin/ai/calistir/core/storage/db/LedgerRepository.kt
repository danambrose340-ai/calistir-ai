package ai.calistir.core.storage.db

import ai.calistir.core.model.LedgerBucket
import ai.calistir.core.model.LedgerEntry
import ai.calistir.core.storage.VaultStore
import java.util.UUID

/** Append-only ledger. Balance is always recomputed, never stored. */
class LedgerRepository(private val store: VaultStore) {

    fun append(variantId: String, bucket: LedgerBucket, delta: Int, at: Long, reason: String): LedgerEntry {
        val entry = LedgerEntry(UUID.randomUUID().toString(), variantId, bucket, delta, at, reason)
        store.execute(
            "INSERT INTO ledger (id, variant_id, bucket, delta_units, at, reason) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf(entry.id, variantId, entry.bucket.id, entry.deltaUnits, entry.atMillis, entry.reason),
        )
        return entry
    }

    fun balance(variantId: String, bucket: LedgerBucket): Int =
        store.long(
            "SELECT COALESCE(SUM(delta_units), 0) FROM ledger WHERE variant_id = ? AND bucket = ?",
            arrayOf(variantId, bucket.id),
        ).toInt()

    fun free(variantId: String): Int = balance(variantId, LedgerBucket.OnHand) - balance(variantId, LedgerBucket.Reserved)

    fun entries(variantId: String): List<LedgerEntry> =
        store.query(
            "SELECT id, variant_id, bucket, delta_units, at, reason FROM ledger WHERE variant_id = ? ORDER BY at",
            arrayOf(variantId),
        ) { c ->
            LedgerEntry(
                c.getString(0), c.getString(1),
                LedgerBucket.all.first { it.id == c.getString(2) },
                c.getInt(3), c.getLong(4), c.getString(5),
            )
        }

    /** Revenue in cents from `sale:<cents>` reasons; costs are not tracked yet. */
    fun revenueCents(variantId: String): Long = entries(variantId)
        .filter { it.reason.startsWith("sale:") }
        .sumOf { it.reason.removePrefix("sale:").toLongOrNull() ?: 0L }

    fun pnlCents(variantId: String): Long = revenueCents(variantId)
}
