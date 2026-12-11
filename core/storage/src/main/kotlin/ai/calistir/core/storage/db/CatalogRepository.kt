package ai.calistir.core.storage.db

import ai.calistir.core.model.ProductVariant
import ai.calistir.core.storage.VaultStore
import java.util.UUID

/** Products, variants and tenant-owned aliases. Defaults are seeding data. */
class CatalogRepository(private val store: VaultStore) {

    fun seedDefaults() {
        SEED.forEach { (productId, label, variants) ->
            store.execute("INSERT OR IGNORE INTO products (id, label) VALUES (?, ?)", arrayOf(productId, label))
            variants.forEach { (variantId, units, aliases) ->
                store.execute(
                    "INSERT OR IGNORE INTO variants (id, product_id, label, units_per_pack, floor_price) VALUES (?, ?, ?, ?, ?)",
                    arrayOf(variantId, productId, variantId, units, 0L),
                )
                aliases.forEach { alias ->
                    store.execute("INSERT OR IGNORE INTO aliases (alias, variant_id) VALUES (?, ?)", arrayOf(alias, variantId))
                }
            }
        }
    }

    fun variants(): List<ProductVariant> =
        store.query("SELECT id, product_id, label, units_per_pack, floor_price FROM variants WHERE active = 1") { c ->
            ProductVariant(
                id = c.getString(0),
                productId = c.getString(1),
                label = c.getString(2),
                unitsPerPack = c.getDouble(3),
                floorPrice = c.getLong(4),
                aliases = aliasesOf(c.getString(0)).map { it.first }.toSet(),
            )
        }

    /** Pairs of (alias, disabled): tenant can disable but not lose an alias. */
    fun aliasesOf(variantId: String): List<Pair<String, Boolean>> =
        store.query("SELECT alias, disabled FROM aliases WHERE variant_id = ?", arrayOf(variantId)) {
            it.getString(0) to (it.getInt(1) != 0)
        }

    fun reassign(alias: String, variantId: String) {
        store.execute("INSERT INTO aliases (alias, variant_id) VALUES (?, ?) ON CONFLICT(alias) DO UPDATE SET variant_id = excluded.variant_id", arrayOf(alias, variantId))
    }

    fun setAliasDisabled(alias: String, disabled: Boolean) {
        store.execute("UPDATE aliases SET disabled = ? WHERE alias = ?", arrayOf(if (disabled) 1 else 0, alias))
    }

    fun newId(): String = UUID.randomUUID().toString()

    companion object {
        /** Seed vocabulary from the brief; prices floors start at 0. */
        val SEED = listOf(
            Triple("fetty", "FETTY", listOf(Triple("fetty-g", 1.0, listOf("fet", "pow", "powder", "g")) )),
            Triple("pills", "PILLS", listOf(Triple("pills-unit", 1.0, listOf("blues", "berries", "pill")))),
            Triple(
                "xans",
                "XANS",
                listOf(
                    Triple("xans-football", 0.5, listOf("footballs", "football")),
                    Triple("xans-bar", 2.0, listOf("bars", "bar")),
                ),
            ),
            Triple("coke", "COKE", listOf(Triple("coke-g", 1.0, listOf("white girl", "blow", "coke")))),
            Triple("meth", "METH", listOf(Triple("meth-g", 1.0, listOf("clear", "windows", "dope")))),
        )
    }
}
