package app.roamling.ui.map

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import app.roamling.data.Waypoint
import app.roamling.ui.theme.C
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay

/** A past walk on the map (#55), as in Fogwalk: the streets under its line. Still in the walk's page, moved and zoomed when [live]. */
@Composable
fun RouteMap(pts: List<Waypoint>, live: Boolean, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val density = LocalDensity.current.density
    val dark = C.dark
    val map = remember(pts) {
        MapView(ctx).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(live)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            minZoomLevel = 4.0; maxZoomLevel = 19.0
            if (!live) setOnTouchListener { _, _ -> false }
            overlays.add(Line(pts, density))
            val box = BoundingBox.fromGeoPoints(pts.map { GeoPoint(it.lat, it.lon) })
            addOnFirstLayoutListener { _, _, _, _, _ ->
                zoomToBoundingBox(box, false, (28 * density).toInt(), 17.5, 0L)
                invalidate()
            }
        }
    }
    map.overlayManager.tilesOverlay.setColorFilter(if (dark) nightTiles() else null)
    DisposableEffect(map) { map.onResume(); onDispose { map.onPause(); map.onDetach() } }
    Box(modifier.clipToBounds()) { AndroidView({ map }, Modifier.fillMaxSize()) }
}

private class Line(private val pts: List<Waypoint>, private val d: Float) : Overlay() {
    private val path = Path()
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val p = Point()

    override fun draw(c: Canvas, map: MapView, shadow: Boolean) {
        if (shadow || pts.isEmpty()) return
        path.reset()
        var first = 0f to 0f; var last = 0f to 0f
        pts.forEachIndexed { i, w ->
            map.projection.toPixels(GeoPoint(w.lat, w.lon), p)
            val at = p.x.toFloat() to p.y.toFloat()
            if (i == 0) { path.moveTo(at.first, at.second); first = at } else path.lineTo(at.first, at.second)
            last = at
        }
        stroke.color = 0xFFFFFFFF.toInt(); stroke.strokeWidth = 7 * d; c.drawPath(path, stroke)
        stroke.color = 0xFFC4632A.toInt(); stroke.strokeWidth = 4 * d; c.drawPath(path, stroke)
        for ((at, col) in listOf(first to 0xFF4F8A5B, last to 0xFFC4533A)) {
            fill.color = 0xFFFFFFFF.toInt(); c.drawCircle(at.first, at.second, 8 * d, fill)
            fill.color = col.toInt(); c.drawCircle(at.first, at.second, 6 * d, fill)
        }
    }

}
