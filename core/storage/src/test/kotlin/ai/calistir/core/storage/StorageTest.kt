package ai.calistir.core.storage

import ai.calistir.core.crypto.CryptoEngine
import ai.calistir.core.crypto.KdfParams
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

class VaultPathsTest {
    @Test
    fun `names are random, extension-fixed and rotate`() {
        val root = File(System.getProperty("java.io.tmpdir"), "vault-${System.nanoTime()}")
        val paths = VaultPaths(root)
        val first = paths.database
        val second = VaultPaths(root).database
        assertNotEquals(first.name, second.name)
        assertTrue(first.name.endsWith(".db"))
        assertEquals(32 + 3, first.name.length)
        paths.rotate()
        assertNotEquals(first.name, paths.database.name)
        assertEquals(4, paths.all().size) // db + wal + shm + journal
    }
}

class VaultPragmasTest {
    @Test
    fun `secure delete and memory security are always on`() {
        assertTrue(VaultPragmas.open.any { it.contains("secure_delete = ON") })
        assertTrue(VaultPragmas.open.any { it.contains("cipher_memory_security = ON") })
        assertTrue(VaultPragmas.burn.any { it == "VACUUM;" })
        assertFalse(VaultPragmas.open.any { it.contains("journal_mode = WAL") })
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class HashedPrefsTest {
    private val engine = CryptoEngine()

    private val prefsName = "vault-${System.nanoTime()}"

    private fun prefs() = ApplicationProvider.getApplicationContext<Context>()
        .getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    @Test
    fun `keys are hmacs and values are sealed`() {
        val key = ByteArray(32) { 5 }
        val store = HashedPrefs(prefs(), key, engine)
        store.put("theme", "wire")
        val rawKey = store.hashed("theme")
        assertEquals(64, rawKey.length)
        assertNotEquals("theme", rawKey)
        val rawValue = store.raw("theme")!!
        assertFalse(rawValue.contains("wire"))
        assertEquals("wire", store.get("theme"))
        store.remove("theme")
        assertEquals(null, store.get("theme"))
    }

    @Test
    fun `wrong hmac key cannot read values`() {
        val prefs = prefs()
        val store = HashedPrefs(prefs, ByteArray(32) { 1 }, engine)
        store.put("plate", "34ABC123")
        val other = HashedPrefs(prefs, ByteArray(32) { 2 }, engine)
        assertEquals(null, other.get("plate")) // different hmac key, different slot
    }

    @Test
    fun `logical key hashing is stable`() {
        val store = HashedPrefs(prefs(), ByteArray(32) { 1 }, engine)
        assertEquals(store.hashed("a"), store.hashed("a"))
        assertNotEquals(store.hashed("a"), store.hashed("b"))
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SqlCipherStoreTest {
    private val engine = CryptoEngine()

    private fun open(): SqlCipherStore {
        val root = File(ApplicationProvider.getApplicationContext<Context>().filesDir, "vault-test")
        root.deleteRecursively()
        return SqlCipherStore(
            ApplicationProvider.getApplicationContext(),
            VaultPaths(root),
            ByteArray(32) { 9 },
        )
    }

    @Test
    fun `database round-trips and file is not plaintext`() {
        assumeTrue("sqlcipher native not loadable under JVM", runCatching { System.loadLibrary("sqlcipher") }.isSuccess)
        open().use { store ->
            store.exec("CREATE TABLE t (v TEXT)")
            store.execute("INSERT INTO t VALUES (?)", arrayOf("2 blues"))
            assertEquals("2 blues", store.string("SELECT v FROM t"))
            assertTrue(store.file.exists())
            assertFalse(store.file.readBytes().toString(Charsets.ISO_8859_1).contains("2 blues"))
        }
    }

    @Test
    fun `burn vacuum then deletes and rotates the name`() {
        assumeTrue("sqlcipher native not loadable under JVM", runCatching { System.loadLibrary("sqlcipher") }.isSuccess)
        val store = open()
        val oldName = store.file.name
        store.exec("CREATE TABLE t (v TEXT)")
        store.burn()
        assertFalse(store.file.exists())
        assertNotEquals(oldName, store.file.name)
    }

    @Test
    fun `wrong key fails to open`() {
        assumeTrue("sqlcipher native not loadable under JVM", runCatching { System.loadLibrary("sqlcipher") }.isSuccess)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val root = File(ctx.filesDir, "vault-wrong")
        root.deleteRecursively()
        val paths = VaultPaths(root)
        SqlCipherStore(ctx, paths, ByteArray(32) { 1 }).use { it.exec("CREATE TABLE t (v TEXT)") }
        assertFailsWith<Exception> { SqlCipherStore(ctx, paths, ByteArray(32) { 2 }).use { it.long("SELECT count(*) FROM sqlite_schema") } }
    }
}
