package com.example.amoeba


import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min

class ShapePreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var points: List<GridPoint> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var lineColor: Int = Color.BLUE
        set(value) {
            field = value
            linePaint.color = value
            dotPaint.color = value
            invalidate()
        }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
        style = Paint.Style.FILL
    }

    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BDBDBD")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val rect = RectF(2f, 2f, width - 2f, height - 2f)
        canvas.drawRoundRect(rect, 14f, 14f, framePaint)

        if (points.isEmpty()) {
            return
        }

        val normalized = normalize(points)
        val maxX = normalized.maxOfOrNull { it.x } ?: 0
        val maxY = normalized.maxOfOrNull { it.y } ?: 0

        val padding = 14f
        val drawW = width - (padding * 2)
        val drawH = height - (padding * 2)

        val spanX = max(maxX, 1)
        val spanY = max(maxY, 1)

        val scale = min(drawW / spanX.toFloat(), drawH / spanY.toFloat())

        val contentW = spanX * scale
        val contentH = spanY * scale

        val startX = (width - contentW) / 2f
        val startY = (height - contentH) / 2f

        val screenPts = normalized.map {
            PointF(
                startX + (it.x * scale),
                startY + (it.y * scale)
            )
        }

        if (screenPts.size >= 2) {
            for (i in 0 until screenPts.size - 1) {
                canvas.drawLine(
                    screenPts[i].x,
                    screenPts[i].y,
                    screenPts[i + 1].x,
                    screenPts[i + 1].y,
                    linePaint
                )
            }
        }

        for (p in screenPts) {
            canvas.drawCircle(p.x, p.y, 7f, dotPaint)
        }
    }

    private fun normalize(input: List<GridPoint>): List<GridPoint> {
        val minX = input.minOfOrNull { it.x } ?: 0
        val minY = input.minOfOrNull { it.y } ?: 0
        return input.map { GridPoint(it.x - minX, it.y - minY) }
    }
}