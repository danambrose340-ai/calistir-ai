package ai.calistir.core.model

/** Tenant configuration. Data only; every field is operator-owned. */
data class TenantProfile(
    val id: String,
    val brand: String,
    val currency: String,
    val unitLabel: String,
    val priceList: Map<String, Long>,
    val slangPack: Map<String, String>,
    val urgency: UrgencyProfile,
    val detourCapMinutes: Int,
    val arrivalCap: Int,
    val burnPhrases: List<String>,
    val seedPlaces: List<String>,
) {
    init {
        require(id.isNotBlank()) { "id" }
        require(brand.isNotBlank()) { "brand" }
        require(currency.length == 3) { "currency iso" }
        require(detourCapMinutes in 1..60) { "detour cap" }
        require(arrivalCap in 1..20) { "arrival cap" }
        require(burnPhrases.size >= 2) { "two burn phrases" }
    }

    companion object {
        val PRESETS: Map<String, TenantProfile> = mapOf(
            "flower" to TenantProfile(
                "preset-flower", "FLOWER", "EUR", "g",
                mapOf("fetty-g" to 1000L, "coke-g" to 1200L, "meth-g" to 900L),
                mapOf("powder" to "pow", "blow" to "white"),
                UrgencyProfile.Standard, 10, 6, listOf("burn it", "confirm"), emptyList(),
            ),
            "powder" to TenantProfile(
                "preset-powder", "POWDER", "EUR", "g",
                mapOf("coke-g" to 1500L, "fetty-g" to 900L),
                mapOf("white" to "white girl", "clear" to "windows"),
                UrgencyProfile.Pushy, 15, 4, listOf("burn it", "confirm"), emptyList(),
            ),
            "pills" to TenantProfile(
                "preset-pills", "PILLS", "EUR", "unit",
                mapOf("pills-unit" to 500L, "xans-bar" to 700L, "xans-football" to 300L),
                mapOf("blues" to "berries"),
                UrgencyProfile.Chill, 5, 8, listOf("burn it", "confirm"), emptyList(),
            ),
        )
    }
}
