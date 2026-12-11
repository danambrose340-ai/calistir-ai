package ai.calistir.core.storage

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith

/** Real SQLCipher on a device: encryption, burn and wrong-key behaviour. */
@RunWith(AndroidJUnit4::class)
class SqlCipherInstrumentedTest {

    private val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun store(name: String, keyByte: Byte = 9): SqlCipherStore {
        val root = File(ctx.filesDir, "it-$name-${System.nanoTime()}")
        return SqlCipherStore(ctx, VaultPaths(root), ByteArray(32) { keyByte })
    }

    @Test
    fun pages_are_ciphertext() {
        val marker = "2 blues and a g of clear"
        store("plain").use { vault ->
            vault.exec("CREATE TABLE t (v TEXT)")
            vault.execute("INSERT INTO t VALUES (?)", arrayOf(marker))
            vault.close()
            val bytes = vault.file.readBytes().toString(Charsets.ISO_8859_1)
            assertFalse(bytes.contains(marker), "marker found in encrypted pages")
            assertTrue(vault.file.length() > 0)
        }
    }

    @Test
    fun burn_vacuums_then_deletes_and_renames() {
        val vault = store("burn")
        vault.exec("CREATE TABLE t (v TEXT)")
        vault.execute("INSERT INTO t VALUES (?)", arrayOf("secret"))
        val oldName = vault.file.name
        vault.burn()
        assertFalse(vault.file.exists())
        assertNotEquals(oldName, vault.file.name)
    }

    @Test
    fun wrong_key_does_not_open() {
        val root = File(ctx.filesDir, "it-wrong-${System.nanoTime()}")
        val paths = VaultPaths(root)
        SqlCipherStore(ctx, paths, ByteArray(32) { 1 }).use { it.exec("CREATE TABLE t (v TEXT)") }
        var failed = false
        runCatching { SqlCipherStore(ctx, paths, ByteArray(32) { 2 }).use { it.long("SELECT count(*) FROM sqlite_schema") } }
            .onFailure { failed = true }
        assertTrue(failed)
    }

    @Test
    fun secure_delete_and_memory_security_are_effective_pragmas() {
        store("pragma").use { vault ->
            assertEquals(1L, vault.long("PRAGMA secure_delete"))
            assertEquals(1L, vault.long("PRAGMA cipher_memory_security"))
            assertEquals("delete", vault.string("PRAGMA journal_mode")?.lowercase())
        }
    }
}
