package com.example.myapplication.ui.health

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.example.myapplication.data.entity.WeightRecord

class TrendChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var records: List<WeightRecord> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 5f
        color = Color.parseColor("#6b5cff")
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 30f
        color = Color.GRAY
    }

    fun setData(data: List<WeightRecord>) {
        this.records = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (records.isEmpty()) return

        val weights = records.map { it.weight.toFloat() }
        val max = weights.maxOrNull() ?: 100f
        val min = weights.minOrNull() ?: 0f
        val range = max - min + 1 // Add padding

        val width = width.toFloat()
        val height = height.toFloat()
        val padding = 50f
        
        val stepX = (width - 2 * padding) / (records.size - 1).coerceAtLeast(1)

        val points = records.mapIndexed { index, record ->
            val x = padding + index * stepX
            // Normalize y: higher weight -> smaller y (top of screen is 0)
            val normalizedVal = (record.weight.toFloat() - min) / range
            val y = height - padding - (normalizedVal * (height - 2 * padding))
            Pair(x, y)
        }

        // Draw lines
        for (i in 0 until points.size - 1) {
            val p1 = points[i]
            val p2 = points[i + 1]
            canvas.drawLine(p1.first, p1.second, p2.first, p2.second, paint)
        }
        
        // Draw dots
        paint.style = Paint.Style.FILL
        for (p in points) {
            canvas.drawCircle(p.first, p.second, 8f, paint)
        }
        paint.style = Paint.Style.STROKE

        // Draw Text (Min/Max)
        canvas.drawText("Min: $min", 20f, height - 20f, textPaint)
        canvas.drawText("Max: $max", 20f, 40f, textPaint)
    }
}
