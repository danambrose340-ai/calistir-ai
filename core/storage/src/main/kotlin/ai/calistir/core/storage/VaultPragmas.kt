package ai.calistir.core.storage

/**
 * Every pragma is law: secure_delete overwrites freelist pages, memory
 * security keeps key material out of swap where the build allows it, and the
 * journal stays encrypted under the same key.
 */
object VaultPragmas {
    val open: List<String> = listOf(
        "PRAGMA key = ?;",
        "PRAGMA cipher_memory_security = ON;",
        "PRAGMA secure_delete = ON;",
        "PRAGMA journal_mode = DELETE;",
        "PRAGMA synchronous = FULL;",
        "PRAGMA foreign_keys = ON;",
    )

    val burn: List<String> = listOf(
        "PRAGMA secure_delete = ON;",
        "VACUUM;",
        "PRAGMA wal_checkpoint(TRUNCATE);",
    )

    /** First statements after [open]; asserted by tests. */
    val schemaVersion: String = "PRAGMA user_version;"
}
