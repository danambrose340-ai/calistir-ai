package ai.calistir.core.storage

import java.io.File
import java.security.SecureRandom

/**
 * Randomised file names so a directory listing says nothing about content.
 * The mapping lives only in memory and rotates on every burn.
 */
class VaultPaths(private val root: File, private val random: SecureRandom = SecureRandom()) {

    var database: File = newDatabase()
        private set

    fun siblings(db: File = database): List<File> = listOf(
        File(db.path + "-wal"),
        File(db.path + "-shm"),
        File(db.path + "-journal"),
    )

    fun all(): List<File> = listOf(database) + siblings()

    /** New random name; call after the old files are gone. */
    fun rotate(): File {
        database = newDatabase()
        return database
    }

    fun ensureRoot() {
        root.mkdirs()
    }

    private fun newDatabase(): File {
        val name = ByteArray(NAME_BYTES).also(random::nextBytes).joinToString("") { "%02x".format(it) }
        return File(root, "$name.db")
    }

    companion object {
        const val NAME_BYTES = 16
    }
}
