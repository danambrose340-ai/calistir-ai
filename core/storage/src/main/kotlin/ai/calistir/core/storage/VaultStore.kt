package ai.calistir.core.storage

import java.io.Closeable
import java.io.File

/** What the vault needs from a database engine; SQLCipher is the real one. */
interface VaultStore : Closeable {
    val file: File
    fun exec(sql: String)
    fun execute(sql: String, args: Array<Any?> = emptyArray())
    fun long(sql: String, args: Array<Any?> = emptyArray()): Long
    fun string(sql: String, args: Array<Any?> = emptyArray()): String?
    fun <T> query(sql: String, args: Array<Any?> = emptyArray(), map: (android.database.Cursor) -> T): List<T>
    fun burn()
}
