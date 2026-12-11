package ai.calistir.core.storage.db

import ai.calistir.core.storage.VaultStore

/** Applies pending migrations one version at a time, then records the level. */
class Migrator(private val store: VaultStore) {

    fun migrate(): Int {
        var version = store.long("PRAGMA user_version")
        if (version > Migrations.CURRENT) error("schema $version newer than app ${Migrations.CURRENT}")
        while (version < Migrations.CURRENT) {
            store.exec("BEGIN;")
            try {
                store.exec(Migrations.statements(version.toInt()).joinToString("\n"))
                version += 1
                store.exec("PRAGMA user_version = $version;")
                store.exec("COMMIT;")
            } catch (failure: Throwable) {
                store.exec("ROLLBACK;")
                throw failure
            }
        }
        return version.toInt()
    }
}
