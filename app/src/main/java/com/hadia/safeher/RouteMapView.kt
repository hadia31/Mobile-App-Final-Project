package com.hadia.safeher

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

/** Offline stylised map: no tiles, no API key, no 403 errors. */
class RouteMapView @JvmOverloads constructor(c: Context, a: AttributeSet? = null) : View(c, a) {
    var seed = 0
        set(v) { field = v; invalidate() }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER; isFakeBoldText = true
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val d = resources.displayMetrics.density
        c.drawColor(0xFFEEF3EA.toInt())

        fill.color = 0xFFCDE6C6.toInt()
        c.drawRoundRect(RectF(w * .05f, h * .06f, w * .34f, h * .34f), 18f, 18f, fill)
        c.drawRoundRect(RectF(w * .62f, h * .62f, w * .95f, h * .94f), 18f, 18f, fill)

        line.color = 0xFFBBDDF2.toInt(); line.strokeWidth = 16 * d; line.pathEffect = null
        val river = Path().apply { moveTo(0f, h * .55f); cubicTo(w * .3f, h * .45f, w * .6f, h * .7f, w, h * .5f) }
        c.drawPath(river, line)

        line.color = 0xFFFFFFFF.toInt(); line.strokeWidth = 8 * d
        for (i in 1..4) {
            c.drawLine(0f, h * i / 5, w, h * i / 5, line)
            c.drawLine(w * i / 5, 0f, w * i / 5, h, line)
        }

        val k = (seed % 5) * 0.03f
        val sx = w * .12f; val sy = h * .82f; val ex = w * .88f; val ey = h * .18f

        // risky route (orange, dashed)
        line.color = 0xFFFB8C00.toInt(); line.strokeWidth = 4 * d
        line.pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
        val risky = Path().apply { moveTo(sx, sy); cubicTo(w * .45f, h * (.95f - k), w * .9f, h * .6f, ex, ey) }
        c.drawPath(risky, line)

        // safe route (green)
        line.pathEffect = null; line.color = 0xFF00C853.toInt(); line.strokeWidth = 6 * d
        val safe = Path().apply { moveTo(sx, sy); cubicTo(w * .12f, h * .4f, w * (.3f + k), h * .18f, ex, ey) }
        c.drawPath(safe, line)

        fill.color = 0xFF1E88E5.toInt(); c.drawCircle(sx, sy, 15 * d, fill)
        fill.color = 0xFFE53935.toInt(); c.drawCircle(ex, ey, 15 * d, fill)
        txt.textSize = 14 * d
        c.drawText("A", sx, sy + 5 * d, txt)
        c.drawText("B", ex, ey + 5 * d, txt)

        fill.color = 0xFFFFFFFF.toInt(); c.drawRoundRect(RectF(10 * d, h - 34 * d, 190 * d, h - 10 * d), 12 * d, 12 * d, fill)
        txt.color = 0xFF2E7D32.toInt(); txt.textSize = 11 * d
        c.drawText("━ Safest   ┅ Risky", 100 * d, h - 17 * d, txt)
        txt.color = 0xFFFFFFFF.toInt()
    }
}
