package ai.calistir.core.storage.db

import ai.calistir.core.storage.VaultStore
import java.io.File

/** Records SQL; enough to test migration ordering and repository statements. */
class FakeVaultStore : VaultStore {
    val executed = mutableListOf<String>()
    val args = mutableListOf<Array<Any?>>()
    var version = 0L
    var failOn: String? = null
    var longAnswer = 0L
    val rows = mutableListOf<List<Any?>>()

    override val file: File = File("fake.db")

    override fun exec(sql: String) {
        if (failOn != null && sql.contains(failOn!!)) error("boom")
        executed += sql
    }

    override fun execute(sql: String, args: Array<Any?>) {
        this.args += args
        exec(sql)
        sql.substringAfter("user_version = ", "").substringBefore(";").toLongOrNull()?.let { version = it }
    }

    override fun long(sql: String, args: Array<Any?>): Long =
        if (sql.contains("user_version")) version else longAnswer

    override fun string(sql: String, args: Array<Any?>): String? = rows.firstOrNull()?.firstOrNull() as? String

    @Suppress("UNCHECKED_CAST")
    override fun <T> query(sql: String, args: Array<Any?>, map: (android.database.Cursor) -> T): List<T> = emptyList()

    override fun burn() = Unit

    override fun close() = Unit
}
