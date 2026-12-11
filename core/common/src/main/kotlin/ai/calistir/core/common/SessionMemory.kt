package ai.calistir.core.common

/**
 * Decrypt-on-unlock RAM cache. Values are owned by the session; [wipe] zeroes
 * them on lock. Nothing here survives process death by design.
 *
 * zram caveat: a compressed swap page can retain old bytes until the page is
 * reused. We zero the heap copy, which bounds the exposure window to the
 * allocator, and never rely on swap being off.
 */
class SessionMemory {
    private val entries = LinkedHashMap<String, ByteArray>()

    fun put(key: String, value: ByteArray) {
        entries.remove(key)?.zeroize()
        entries[key] = value
    }

    fun get(key: String): ByteArray? = entries[key]

    fun contains(key: String): Boolean = entries.containsKey(key)

    fun wipe(key: String) {
        entries.remove(key)?.zeroize()
    }

    /** Wipe every value; the map itself stays usable. */
    fun wipeAll() {
        entries.values.forEach { it.zeroize() }
        entries.clear()
    }

    val size: Int get() = entries.size
}
