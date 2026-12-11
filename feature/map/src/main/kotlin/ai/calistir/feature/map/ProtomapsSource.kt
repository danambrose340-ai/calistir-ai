package ai.calistir.feature.map

import org.maplibre.android.style.sources.VectorSource

/**
 * The PMTiles asset is a vector source; MapLibre resolves the `pmtiles://`
 * scheme natively. City extracts are swapped per city at onboarding.
 */
object ProtomapsSource {
    const val ASSET = "asset://city.pmtiles"

    fun build(style: org.maplibre.android.maps.Style, name: String): VectorSource {
        val existing = style.getSourceAs<VectorSource>(name)
        if (existing != null) return existing
        return VectorSource(name, "pmtiles://$ASSET").also(style::addSource)
    }
}
