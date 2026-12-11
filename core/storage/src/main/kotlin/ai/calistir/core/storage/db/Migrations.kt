package ai.calistir.core.storage.db

/**
 * Forward-only migrations. Version lives in `PRAGMA user_version`; every step
 * runs inside the vault's encryption, so a migration never writes plaintext.
 */
object Migrations {

    const val CURRENT = 1

    fun statements(from: Int): List<String> = when (from) {
        0 -> listOf(V1)
        CURRENT -> emptyList()
        else -> error("unknown schema version $from")
    }

    private val V1 = listOf(
        """CREATE TABLE products (
            id TEXT PRIMARY KEY,
            label TEXT NOT NULL,
            active INTEGER NOT NULL DEFAULT 1
        );""",
        """CREATE TABLE variants (
            id TEXT PRIMARY KEY,
            product_id TEXT NOT NULL REFERENCES products(id),
            label TEXT NOT NULL,
            units_per_pack REAL NOT NULL,
            floor_price INTEGER NOT NULL,
            active INTEGER NOT NULL DEFAULT 1
        );""",
        """CREATE TABLE aliases (
            alias TEXT PRIMARY KEY,
            variant_id TEXT NOT NULL REFERENCES variants(id),
            disabled INTEGER NOT NULL DEFAULT 0
        );""",
        """CREATE TABLE contacts (
            blind_index TEXT PRIMARY KEY,
            name TEXT,
            tier TEXT NOT NULL DEFAULT 'unknown',
            created_at INTEGER NOT NULL
        );""",
        """CREATE TABLE threads (
            id TEXT PRIMARY KEY,
            blind_index TEXT NOT NULL REFERENCES contacts(blind_index),
            channel TEXT NOT NULL,
            last_at INTEGER NOT NULL
        );""",
        """CREATE INDEX threads_by_contact ON threads(blind_index);""",
        """CREATE TABLE messages (
            id TEXT PRIMARY KEY,
            thread_id TEXT NOT NULL REFERENCES threads(id),
            channel TEXT NOT NULL,
            external_id TEXT NOT NULL,
            received_at INTEGER NOT NULL,
            body TEXT NOT NULL,
            outgoing INTEGER NOT NULL DEFAULT 0
        );""",
        """CREATE INDEX messages_by_thread ON messages(thread_id, received_at);""",
        """CREATE TABLE ledger (
            id TEXT PRIMARY KEY,
            variant_id TEXT NOT NULL REFERENCES variants(id),
            bucket TEXT NOT NULL,
            delta_units INTEGER NOT NULL,
            at INTEGER NOT NULL,
            reason TEXT NOT NULL
        );""",
        """CREATE INDEX ledger_by_variant ON ledger(variant_id, at);""",
        """CREATE TABLE offers (
            id TEXT PRIMARY KEY,
            thread_id TEXT NOT NULL REFERENCES threads(id),
            variant_id TEXT NOT NULL REFERENCES variants(id),
            quantity REAL NOT NULL,
            state TEXT NOT NULL,
            at INTEGER NOT NULL
        );""",
        """CREATE TABLE tenant_settings (
            key TEXT PRIMARY KEY,
            value TEXT NOT NULL
        );""",
    ).joinToString("\n")
}
