package ai.calistir.feature.lock.surface

import ai.calistir.core.crypto.CryptoEngine
import java.io.File
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Throwaway encrypted file cache (thumbnails, tiles, media). Content is
 * written only on demand, sealed with the session key, and purged after 24 h
 * or on burn.
 */
class EncryptedCache(
    val root: File,
    private val engine: CryptoEngine,
    private val key: ByteArray,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    init {
        root.mkdirs()
    }

    fun read(namespace: String, logical: String): ByteArray? {
        val file = fileFor(namespace, logical)
        if (!file.exists()) return null
        if (isStale(file)) {
            file.delete()
            return null
        }
        return runCatching { engine.open(key, aad(namespace, logical), file.readBytes()) }.getOrNull()
    }

    fun write(namespace: String, logical: String, bytes: ByteArray) {
        val file = fileFor(namespace, logical)
        file.parentFile?.mkdirs()
        val sealed = engine.seal(key, aad(namespace, logical), bytes)
        file.writeBytes(sealed)
    }

    fun delete(namespace: String, logical: String): Boolean = fileFor(namespace, logical).delete()

    /** Removes stale entries; returns how many files went. */
    fun purge(now: Long = clock()): Int {
        var removed = 0
        root.walkTopDown().filter { it.isFile }.forEach { file ->
            if (now - file.lastModified() > TTL_MS) {
                if (file.delete()) removed++
            }
        }
        return removed
    }

    fun purgeAll(): Int {
        var removed = 0
        root.walkTopDown().filter { it.isFile }.forEach { if (it.delete()) removed++ }
        return removed
    }

    private fun isStale(file: File) = clock() - file.lastModified() > TTL_MS

    private fun aad(namespace: String, logical: String) = "$namespace:$logical".toByteArray(Charsets.UTF_8)

    /** Names are HMACs, extension-free; the directory listing leaks nothing. */
    private fun fileFor(namespace: String, logical: String): File {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        val digest = mac.doFinal(aad(namespace, logical))
        val name = digest.joinToString("") { "%02x".format(it) }
        val shard = name.take(2)
        File(File(root, namespace), shard).mkdirs()
        return File(File(root, namespace), "$shard/$name.bin")
    }

    companion object {
        const val TTL_MS = 24L * 60 * 60 * 1000
    }
}
