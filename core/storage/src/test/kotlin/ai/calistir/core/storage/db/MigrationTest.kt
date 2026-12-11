package ai.calistir.core.storage.db

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MigrationTest {

    @Test
    fun `fresh database reaches current version inside a transaction`() {
        val store = FakeVaultStore()
        val version = Migrator(store).migrate()
        assertEquals(Migrations.CURRENT, version)
        assertEquals("BEGIN;", store.executed.first())
        assertEquals("COMMIT;", store.executed.last())
        assertTrue(store.executed.any { it.contains("CREATE TABLE ledger") })
        assertTrue(store.executed.any { it.contains("PRAGMA user_version = 1") })
    }

    @Test
    fun `already current runs nothing`() {
        val store = FakeVaultStore()
        store.version = Migrations.CURRENT.toLong()
        assertEquals(Migrations.CURRENT, Migrator(store).migrate())
        assertTrue(store.executed.isEmpty())
    }

    @Test
    fun `newer schema than app refuses`() {
        val store = FakeVaultStore()
        store.version = 99
        assertFailsWith<IllegalStateException> { Migrator(store).migrate() }
    }

    @Test
    fun `failure rolls back`() {
        val store = FakeVaultStore()
        store.failOn = "CREATE INDEX"
        assertFailsWith<IllegalStateException> { Migrator(store).migrate() }
        assertEquals("ROLLBACK;", store.executed.last())
    }

    @Test
    fun `schema never stores a raw number`() {
        val schema = Migrations.statements(0).joinToString("\n")
        assertTrue(schema.contains("blind_index"))
        assertTrue(!schema.contains("phone_number"))
    }

    @Test
    fun `seed covers every product and both xans variants`() {
        val variantIds = CatalogRepository.SEED.flatMap { it.third }.map { it.first }.toSet()
        assertEquals(
            setOf("fetty-g", "pills-unit", "xans-football", "xans-bar", "coke-g", "meth-g"),
            variantIds,
        )
        val aliases = CatalogRepository.SEED.flatMap { it.third }.flatMap { it.third }
        assertEquals(aliases.size, aliases.toSet().size, "seed alias duplicated")
        assertEquals(2.0, CatalogRepository.SEED.flatMap { it.third }.first { it.first == "xans-bar" }.second)
    }
}
