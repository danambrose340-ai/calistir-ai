package ai.calistir.app

import ai.calistir.core.crypto.CryptoEngine
import ai.calistir.feature.lock.surface.EncryptedCache
import ai.calistir.core.storage.HashedPrefs
import ai.calistir.core.storage.SqlCipherStore
import ai.calistir.core.storage.VaultPaths
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.runner.RunWith

/**
 * Rooted-device sweep, in-process: put known plaintext through every writable
 * path, then walk the app's private dirs and prove no marker appears verbatim.
 */
@RunWith(AndroidJUnit4::class)
class ForensicSweepTest {

    private val ctx = ApplicationProvider.getApplicationContext<Context>()
    private val engine = CryptoEngine()
    private val dek = ByteArray(32) { 7 }

    private val markers = listOf(
        "MARKER-DB-2-BLUES",
        "MARKER-PREF-PLATE-34ABC123",
        "MARKER-CACHE-THUMB-9F9F",
    )

    @Test
    fun no_marker_survives_on_disk() {
        val root = File(ctx.filesDir, "sweep-${System.nanoTime()}")
        SqlCipherStore(ctx, VaultPaths(root), dek).use { vault ->
            vault.exec("CREATE TABLE t (v TEXT)")
            vault.execute("INSERT INTO t VALUES (?)", arrayOf(markers[0]))
        }

        val prefs = ctx.getSharedPreferences("sweep-${System.nanoTime()}", Context.MODE_PRIVATE)
        HashedPrefs(prefs, dek, engine).put("plate", markers[1])

        val cache = EncryptedCache(File(ctx.cacheDir, "sweep-${System.nanoTime()}"), engine, dek)
        cache.write("thumb", "c/1", markers[2].toByteArray())

        val hits = mutableListOf<String>()
        listOf(ctx.filesDir, ctx.cacheDir, File(ctx.applicationInfo.dataDir, "shared_prefs")).forEach { dir ->
            dir.walkTopDown().filter { it.isFile }.forEach { file ->
                val bytes = file.readBytes().toString(Charsets.ISO_8859_1)
                markers.forEach { marker ->
                    if (bytes.contains(marker)) hits += "${file.absolutePath}: $marker"
                }
            }
        }
        assertTrue(hits.isEmpty(), "plaintext found:\n" + hits.joinToString("\n"))
    }
}
