package ai.calistir.core.storage.ledger

/**
 * In-memory invariant keeper for the three buckets. Free is derived:
 * on-hand − reserved, and can never go negative. Every mutation reports
 * whether it happened; nothing silently clamps.
 */
class LedgerBook {

    private val onHand = mutableMapOf<String, Int>()
    private val reserved = mutableMapOf<String, Int>()

    fun addStock(variantId: String, units: Int): Boolean {
        if (units <= 0) return false
        onHand.merge(variantId, units, Int::plus)
        return true
    }

    fun onHand(variantId: String): Int = onHand[variantId] ?: 0

    fun reserved(variantId: String): Int = reserved[variantId] ?: 0

    fun free(variantId: String): Int = onHand(variantId) - reserved(variantId)

    /** Reserve never overdraws free. */
    fun reserve(variantId: String, units: Int): Boolean {
        if (units <= 0 || free(variantId) < units) return false
        reserved.merge(variantId, units, Int::plus)
        return true
    }

    /** Release returns a reservation; cannot release more than is reserved. */
    fun release(variantId: String, units: Int): Boolean {
        if (units <= 0 || reserved(variantId) < units) return false
        reserved.merge(variantId, -units, Int::plus)
        return true
    }

    /** Sale consumes stock and the matching reservation together. */
    fun commitSale(variantId: String, units: Int): Boolean {
        if (units <= 0) return false
        if (reserved(variantId) < units || onHand(variantId) < units) return false
        reserved.merge(variantId, -units, Int::plus)
        onHand.merge(variantId, -units, Int::plus)
        return true
    }

    /** Direct sale without a prior reservation, when free covers it. */
    fun sellFromFree(variantId: String, units: Int): Boolean {
        if (units <= 0 || free(variantId) < units) return false
        onHand.merge(variantId, -units, Int::plus)
        return true
    }

    fun totalOnHand(): Int = onHand.values.sum()

    fun variantIds(): Set<String> = onHand.keys + reserved.keys
}
