package ai.calistir.feature.map

import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.MapStop
import ai.calistir.design.tokens.TokenMetricsDefaults
import ai.calistir.feature.map.wire.CorridorGeometry
import ai.calistir.feature.map.wire.LabelCollision
import ai.calistir.feature.map.wire.WireStyle
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.view.View

/**
 * One custom view for every overlay: corridor, buffer, rings, hatch,
 * candidates, brackets, chips with leaders. Not markers: a marker per stop
 * costs allocations and cannot draw a leader in the same pass.
 */
class WireOverlayView(context: Context) : View(context) {

    private fun paint(colour: Int, width: Float, dash: FloatArray? = null) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = width * TokenMetricsDefaults.Default.grid / 8f
        this.color = colour
        strokeCap = Paint.Cap.BUTT
        if (dash != null) pathEffect = DashPathEffect(dash, 0f)
    }

    private val routePaint = paint(Color.parseColor(WireStyle.GREY_3), CorridorGeometry.ROUTE_PX.toFloat())
    private val corridorPaint = paint(Color.parseColor(WireStyle.GREY_2), CorridorGeometry.CORRIDOR_PX.toFloat())
    private val ringPaint = paint(Color.parseColor(WireStyle.GREY_2), 1f)
    private val hatchPaint = paint(Color.parseColor(WireStyle.GREY_1), 1f, floatArrayOf(3f, 3f))
    private val candidatePaint = paint(Color.parseColor(WireStyle.LABEL), 1.5f)
    private val bracketPaint = paint(Color.parseColor(WireStyle.LABEL), 2f)
    private val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor(WireStyle.INK)
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor(WireStyle.LABEL)
        textSize = 10f * resources.displayMetrics.scaledDensity
    }

    /** Screen projection supplied by the live map; null until ready. */
    var project: ((GeoPoint) -> Pair<Float, Float>)? = null

    var route: List<GeoPoint> = emptyList()
    var stops: List<MapStop> = emptyList()
    var corridor: List<GeoPoint> = emptyList()
    var candidates: List<GeoPoint> = emptyList()
    var quietZones: List<GeoPoint> = emptyList()
    var chips: List<Pair<GeoPoint, String>> = emptyList()
    var pulseAt: Long = 0L

    override fun onDraw(canvas: Canvas) {
        val project = project ?: return
        val path = Path()
        fun line(points: List<GeoPoint>) {
            path.reset()
            points.forEachIndexed { i, p ->
                val (x, y) = project(p)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, corridorPaint)
        }
        if (corridor.size >= 2) line(corridor)
        if (route.size >= 2) {
            path.reset()
            route.forEachIndexed { i, p ->
                val (x, y) = project(p)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, routePaint)
        }
        stops.firstOrNull()?.let { current ->
            val (x, y) = project(current.point)
            canvas.drawCircle(x, y, RING_120, ringPaint)
            canvas.drawCircle(x, y, RING_400, ringPaint)
        }
        quietZones.take(3).forEach { zone ->
            val (x, y) = project(zone)
            canvas.drawCircle(x, y, QUIET_R, hatchPaint)
        }
        candidates.forEach { point ->
            val (x, y) = project(point)
            canvas.drawRect(x - CANDIDATE, y - CANDIDATE, x + CANDIDATE, y + CANDIDATE, candidatePaint)
        }
        stops.getOrNull(1)?.let { next ->
            val (x, y) = project(next.point)
            drawBrackets(canvas, x, y)
        }
        placeChips(canvas, project)
    }

    private fun drawBrackets(canvas: Canvas, x: Float, y: Float) {
        val arm = BRACKET_ARM
        canvas.drawLine(x - arm, y - arm, x - arm, y - arm + 6f, bracketPaint)
        canvas.drawLine(x - arm, y - arm, x - arm + 6f, y - arm, bracketPaint)
        canvas.drawLine(x + arm, y + arm, x + arm, y + arm - 6f, bracketPaint)
        canvas.drawLine(x + arm, y + arm, x + arm - 6f, y + arm, bracketPaint)
    }

    private fun placeChips(canvas: Canvas, project: (GeoPoint) -> Pair<Float, Float>) {
        val anchors = chips.take(LabelCollision.MAX_LABELS).map { (point, label) ->
            val (x, y) = project(point)
            Triple(x.toInt(), y.toInt(), label)
        }
        val placed = LabelCollision.place(anchors.map { it.first to it.second }, width, height)
        placed.forEachIndexed { index, chip ->
            val (anchorX, anchorY, label) = anchors[index]
            canvas.drawRect(chip.rect.x.toFloat(), chip.rect.y.toFloat(), (chip.rect.x + chip.rect.w).toFloat(), (chip.rect.y + chip.rect.h).toFloat(), chipPaint)
            canvas.drawLine(anchorX.toFloat(), anchorY.toFloat(), anchorX + LabelCollision.LEADER_PX.toFloat(), chip.leaderY.toFloat(), ringPaint)
            canvas.drawText(label, chip.rect.x + 3f, chip.rect.y + chip.rect.h - 5f, textPaint)
        }
    }

    fun refresh() = invalidate()

    private companion object {
        const val RING_120 = 30f
        const val RING_400 = 100f
        const val QUIET_R = 22f
        const val CANDIDATE = 5f
        const val BRACKET_ARM = 9f
    }
}
