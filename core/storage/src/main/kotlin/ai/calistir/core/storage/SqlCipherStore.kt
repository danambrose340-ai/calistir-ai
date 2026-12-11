package ai.calistir.core.storage

import android.content.Context
import net.zetetic.database.sqlcipher.SQLiteDatabase
import java.io.File

/**
 * SQLCipher-backed vault. Password is the DEK rendered as hex; the DEK itself
 * never touches disk raw.
 */
class SqlCipherStore(
    context: Context,
    private val paths: VaultPaths,
    dek: ByteArray,
) : VaultStore {

    private val passphrase = dek.joinToString("") { "%02x".format(it) }
    private val db: SQLiteDatabase

    init {
        System.loadLibrary("sqlcipher")
        paths.ensureRoot()
        db = SQLiteDatabase.openOrCreateDatabase(paths.database, passphrase, null, null, null)
        // openOrCreateDatabase already applied the key; only row-returning
        // pragmas remain, which need rawQuery.
        VaultPragmas.open.drop(1).forEach(::pragma)
        context.cacheDir.mkdirs()
        ai.calistir.core.storage.db.Migrator(this).migrate()
    }

    override val file: File get() = paths.database

    override fun exec(sql: String) = db.execSQL(sql)

    override fun execute(sql: String, args: Array<Any?>) = db.execSQL(sql, args)

    override fun long(sql: String, args: Array<Any?>): Long =
        db.rawQuery(sql, args.map { it?.toString() }.toTypedArray()).use { cursor -> cursor.moveToFirst(); cursor.getLong(0) }

    override fun string(sql: String, args: Array<Any?>): String? =
        db.rawQuery(sql, args.map { it?.toString() }.toTypedArray()).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }

    /** PRAGMA statements return rows; rawQuery is the only safe executor. */
    private fun pragma(statement: String) {
        db.rawQuery(statement, null).use { it.moveToFirst() }
    }

    override fun <T> query(sql: String, args: Array<Any?>, map: (android.database.Cursor) -> T): List<T> =
        db.rawQuery(sql, args.map { it?.toString() }.toTypedArray()).use { cursor ->
            buildList { while (cursor.moveToNext()) add(map(cursor)) }
        }

    override fun burn() {
        VaultPragmas.burn.forEach { statement ->
            if (statement.startsWith("PRAGMA")) pragma(statement) else db.execSQL(statement)
        }
        db.close()
        paths.all().forEach { it.delete() }
        paths.rotate()
    }

    override fun close() = db.close()
}
