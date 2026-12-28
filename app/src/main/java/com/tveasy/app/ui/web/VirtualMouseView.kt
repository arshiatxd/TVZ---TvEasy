package com.tveasy.app.ui.web

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

class VirtualMouseView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var cursorX: Float = 0f
        private set
    var cursorY: Float = 0f
        private set

    private var initialized = false

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00D4AA")
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeJoin = Paint.Join.ROUND
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5500D4AA")
        style = Paint.Style.FILL
    }
    private val arrowPath = Path()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (!initialized && w > 0 && h > 0) {
            cursorX = w / 2f
            cursorY = h / 2f
            initialized = true
        }
    }

    /**
     * Moves cursor by (dx, dy). Returns suggested WebView vertical scroll delta when hitting screen edges.
     */
    fun moveBy(dx: Float, dy: Float): Int {
        if (width <= 0 || height <= 0) return 0
        val edgeMargin = 48f
        var scrollY = 0

        cursorX = (cursorX + dx).coerceIn(4f, (width - 8).toFloat())
        val targetY = cursorY + dy
        if (targetY < edgeMargin && dy < 0f) {
            scrollY = dy.toInt() * 3
        } else if (targetY > height - edgeMargin && dy > 0f) {
            scrollY = dy.toInt() * 3
        }
        cursorY = targetY.coerceIn(4f, (height - 8).toFloat())
        invalidate()
        return scrollY
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        // Soft glow ring around tip
        canvas.drawCircle(cursorX, cursorY, 12f, ringPaint)

        // Crisp arrow pointer
        arrowPath.reset()
        arrowPath.moveTo(cursorX, cursorY)
        arrowPath.lineTo(cursorX, cursorY + 30f)
        arrowPath.lineTo(cursorX + 9f, cursorY + 23f)
        arrowPath.lineTo(cursorX + 16f, cursorY + 34f)
        arrowPath.lineTo(cursorX + 21f, cursorY + 31f)
        arrowPath.lineTo(cursorX + 14f, cursorY + 20f)
        arrowPath.lineTo(cursorX + 24f, cursorY + 19f)
        arrowPath.close()

        canvas.drawPath(arrowPath, fillPaint)
        canvas.drawPath(arrowPath, strokePaint)
    }
}
