package com.hadia.safeher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CircleScoreView @JvmOverloads constructor(c: Context, a: AttributeSet? = null) : View(c, a) {
    var score = 0
        set(v) { field = v; invalidate() }

    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = 0x33FFFFFF }
    private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFFFFFFFF.toInt(); strokeCap = Paint.Cap.ROUND
    }
    private val big = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER; isFakeBoldText = true
    }
    private val small = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF3E5F5.toInt(); textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        val s = minOf(width, height).toFloat()
        val sw = s * 0.09f
        track.strokeWidth = sw; arc.strokeWidth = sw
        val r = RectF(sw, sw, s - sw, s - sw)
        canvas.drawArc(r, 0f, 360f, false, track)
        canvas.drawArc(r, -90f, 360f * score / 100f, false, arc)
        big.textSize = s * 0.30f
        small.textSize = s * 0.09f
        canvas.drawText("$score", s / 2, s / 2 + s * 0.06f, big)
        canvas.drawText("Safety Score", s / 2, s / 2 + s * 0.20f, small)
    }
}
