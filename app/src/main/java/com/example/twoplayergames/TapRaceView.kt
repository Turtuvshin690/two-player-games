package com.example.twoplayergames

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View

class TapRaceView(context: Context, private val onExit: () -> Unit) : View(context) {
    private var p1 = 0; private var p2 = 0; private var winner = 0
    private val target = 25

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            val idx = event.actionIndex
            val x = event.getX(idx); val y = event.getY(idx)
            if (isBackTap(width, height, x, y)) { onExit(); return true }
            if (winner != 0) { p1 = 0; p2 = 0; winner = 0; invalidate(); return true }
            if (y < height / 2f) p2++ else p1++
            if (p1 >= target) winner = 1 else if (p2 >= target) winner = 2
            invalidate()
        }
        return true
    }

    private fun drawStripes(canvas: Canvas, topY: Float, bottomY: Float, flip: Boolean) {
        canvas.save()
        canvas.clipRect(RectF(0f, topY, width.toFloat(), bottomY))
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(28, 255, 255, 255); style = Paint.Style.STROKE; strokeWidth = height * 0.018f
        }
        for (i in 0..10) {
            val x0 = -width * 0.25f + i * width * 0.13f
            if (flip) canvas.drawLine(x0, topY, x0 + width * 0.25f, bottomY, p)
            else canvas.drawLine(x0, bottomY, x0 + width * 0.25f, topY, p)
        }
        canvas.restore()
    }

    private fun drawTarget(canvas: Canvas, cy: Float, count: Int) {
        val cx = width / 2f
        val r = minOf(width, height) * 0.155f
        canvas.drawCircle(cx, cy, r * 1.18f, alphaPaint(45, 255, 255, 255))
        canvas.drawCircle(cx, cy, r, fillPaint("#FFFFFF"))
        canvas.drawCircle(cx, cy, r, strokePaint("#1E293B", r * 0.06f))
        val arcRect = RectF(cx - r * 1.18f, cy - r * 1.18f, cx + r * 1.18f, cy + r * 1.18f)
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFD54F"); style = Paint.Style.STROKE
            strokeWidth = r * 0.14f; strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(arcRect, -90f, 360f * count / target, false, arcPaint)
        val numSize = r * 0.95f
        drawChunkyText(canvas, count.toString(), cx, cy + numSize * 0.35f, numSize, "#1E293B")
    }

    private fun drawLabelPill(canvas: Canvas, text: String, cy: Float, textHex: String) {
        val wdt = width * 0.52f
        val rect = RectF(width / 2f - wdt / 2f, cy - height * 0.025f, width / 2f + wdt / 2f, cy + height * 0.025f)
        drawChunkyCard(canvas, rect, rect.height() / 2f, "#FFFFFF", width * 0.007f)
        val size = width * 0.040f
        drawBoldText(canvas, text, rect.centerX(), rect.centerY() + size * 0.35f, size, textHex)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val topBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height / 2f, intArrayOf(Color.parseColor("#FB923C"), Color.parseColor("#EF4444")), null, Shader.TileMode.CLAMP)
        }
        val bottomBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, height / 2f, 0f, height.toFloat(), intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#2563EB")), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height / 2f, topBg)
        canvas.drawRect(0f, height / 2f, width.toFloat(), height.toFloat(), bottomBg)
        drawStripes(canvas, 0f, height / 2f, false)
        drawStripes(canvas, height / 2f, height.toFloat(), true)

        drawLabelPill(canvas, "P2 - TAP TOP HALF", height * 0.125f, "#DC2626")
        drawTarget(canvas, height * 0.305f, p2)
        drawLabelPill(canvas, "P1 - TAP BOTTOM HALF", height * 0.875f, "#2563EB")
        drawTarget(canvas, height * 0.695f, p1)

        val vsR = width * 0.075f
        canvas.drawCircle(width / 2f, height / 2f, vsR, fillPaint("#FFD54F"))
        canvas.drawCircle(width / 2f, height / 2f, vsR, strokePaint("#1E293B", width * 0.009f))
        val vsSize = vsR * 0.9f
        drawBoldText(canvas, "VS", width / 2f, height / 2f + vsSize * 0.35f, vsSize, "#1E293B")

        if (winner != 0) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), alphaPaint(160, 15, 23, 42))
            drawChunkyText(canvas, if (winner == 1) "P1 WINS!" else "P2 WINS!", width / 2f, height * 0.47f, width * 0.11f, "#FFD54F")
            drawChunkyText(canvas, "Tap anywhere to restart", width / 2f, height * 0.535f, width * 0.045f, "#FFFFFF")
        }
        drawBackButton(canvas, width, height)
    }
}
