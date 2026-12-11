package ai.calistir.feature.map

import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapRendererId
import android.content.Context
import android.view.ViewGroup

/**
 * The single switch point. Screens call the factory, the theme decides the
 * renderer; nothing else knows which class is live.
 */
fun createRenderer(context: Context, container: ViewGroup, kind: MapRendererId): MapRenderer =
    when (kind) {
        MapRendererId.ATLAS -> AtlasRenderer(context, container)
        else -> MapLibreRenderer(context, container)
    }

val AtlasNotice: String get() = "ATLAS uses Google Maps · needs network · no offline"
