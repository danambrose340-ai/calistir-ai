package ai.calistir.feature.map

import ai.calistir.core.model.FollowMode
import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapRenderer
import ai.calistir.core.model.MapStyleId
import android.content.Context
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * The only screen-side map plumbing. It knows [MapRenderer], not WIRE or
 * ATLAS; the factory decides. Attribution comes back through the host.
 */
@Composable
fun MapHostScreen(
    create: (Context, FrameLayout) -> MapRenderer,
    route: List<GeoPoint>,
    style: MapStyleId = MapStyleId.WIRE_DEFAULT,
    modifier: Modifier = Modifier,
    onAttribution: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val holder = remember { FrameLayout(context) }
    val renderer = remember(holder) { create(context, holder) }
    DisposableEffect(renderer) {
        onDispose { renderer.detach() }
    }
    Box(modifier.fillMaxSize()) {
        AndroidView(factory = { holder }, modifier = Modifier.fillMaxSize())
    }
    androidx.compose.runtime.LaunchedEffect(route, style) {
        val host = object : MapRenderer.MapHost {
            override val density = context.resources.displayMetrics.density
            override fun requestRender() = Unit
            override fun showAttribution(text: String) = onAttribution(text)
        }
        renderer.attach(host)
        renderer.style(style)
        if (route.size >= 2) renderer.setRoute(route)
        renderer.setFollowMode(FollowMode.FOLLOW_HEADING_UP)
    }
}
