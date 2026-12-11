package ai.calistir.feature.map.wire

/**
 * WIRE style as data. Ink ground, black water, three-grey road ramp, dashed
 * rail, buildings only above z17, three-label cap, mono uppercase labels,
 * ODbL attribution locked in.
 */
object WireStyle {

    const val NAME = "CALISTIR WIRE"
    const val ATTRIBUTION = "© OpenStreetMap contributors · ODbL · Protomaps"
    const val SOURCE = "protomaps"
    const val BUILDING_MIN_ZOOM = 17
    const val MAX_LABELS = 3

    const val INK = "#07090A"
    const val WATER = "#000000"
    const val GREY_1 = "#1B2124"
    const val GREY_2 = "#2A3235"
    const val GREY_3 = "#3C4649"
    const val LABEL = "#9AA5A8"

    fun roadWidth(classValue: String): Double = when (classValue) {
        "motorway" -> 2.0
        "arterial", "trunk", "primary", "secondary" -> 1.5
        "residential", "street", "service" -> 1.0
        else -> 1.0
    }

    fun roadColour(classValue: String): String = when (classValue) {
        "motorway" -> GREY_3
        "arterial", "trunk", "primary", "secondary" -> GREY_2
        else -> GREY_1
    }

    /** Full style document; layer order is the z-order. */
    fun json(): String {
        val layers = listOf(
            """{"id":"ground","type":"background","paint":{"background-color":"$INK"}}""",
            """{"id":"water","type":"fill","source":"$SOURCE","source-layer":"water","paint":{"fill-color":"$WATER"}}""",
            roads(),
            """{"id":"rail","type":"line","source":"$SOURCE","source-layer":"roads","filter":["==",["get","kind"],"rail"],"paint":{"line-color":"$GREY_2","line-width":1,"line-dasharray":[4,4]}}""",
            """{"id":"buildings","type":"fill","source":"$SOURCE","source-layer":"buildings","minzoom":$BUILDING_MIN_ZOOM,"paint":{"fill-color":"$GREY_1","fill-opacity":0.7}}""",
            """{"id":"labels","type":"symbol","source":"$SOURCE","source-layer":"places","maxzoom":16,"layout":{"symbol-sort-key":["get","rank"],"text-field":["upcase",["get","name"]],"text-font":["mono"],"text-size":10,"text-letter-spacing":0.12},"paint":{"text-color":"$LABEL"}}""",
        ).joinToString(",")
        return """{"version":8,"name":"$NAME","sources":{"$SOURCE":{"type":"vector","url":"pmtiles://asset://city.pmtiles"}},"glyphs":"asset://fonts/{fontstack}/{range}.pbf","layers":[$layers]}"""
    }

    private fun roads(): String = listOf("motorway", "arterial", "residential").joinToString(",") { classValue ->
        """{"id":"road-$classValue","type":"line","source":"$SOURCE","source-layer":"roads",""" +
            """"filter":["all",["==",["geometry-type"],"LineString"],["==",["get","class"],"$classValue"]],""" +
            """"paint":{"line-color":"${roadColour(classValue)}","line-width":${roadWidth(classValue)}}}"""
    }
}
