package com.example.twoplayergames

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View

class TapRaceView(context: Context, private val onExit: () -> Unit) : View(context) {
    private var p1 = 0; private var p2 = 0; private var winner = 0
    private val target = 25

    private val topPaint = Paint().apply { color = Color.parseColor("#3E2723") }
    private val bottomPaint = Paint().apply { color = Color.parseColor("#263238") }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#78909C"); strokeWidth = 5f }
    private val dimPaint = Paint().apply { color = Color.argb(185, 0, 0, 0) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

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

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(RectF(0f, 0f, width.toFloat(), height / 2f), topPaint)
        canvas.drawRect(RectF(0f, height / 2f, width.toFloat(), height.toFloat()), bottomPaint)
        canvas.drawLine(0f, height / 2f, width.toFloat(), height / 2f, linePaint)

        textPaint.textSize = width * 0.06f
        textPaint.color = Color.parseColor("#FF5252")
        canvas.drawText("P2 - tap top half", width / 2f, height * 0.13f, textPaint)
        textPaint.textSize = width * 0.20f
        canvas.drawText(p2.toString(), width / 2f, height * 0.31f, textPaint)

        textPaint.textSize = width * 0.06f
        textPaint.color = Color.parseColor("#4FC3F7")
        canvas.drawText("P1 - tap bottom half", width / 2f, height * 0.89f, textPaint)
        textPaint.textSize = width * 0.20f
        canvas.drawText(p1.toString(), width / 2f, height * 0.71f, textPaint)

        textPaint.textSize = width * 0.045f
        textPaint.color = Color.parseColor("#B0BEC5")
        canvas.drawText("First to " + target + " taps wins", width / 2f, height * 0.52f, textPaint)

        if (winner != 0) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimPaint)
            textPaint.color = Color.WHITE; textPaint.textSize = width * 0.1f
            canvas.drawText(if (winner == 1) "P1 wins!" else "P2 wins!", width / 2f, height * 0.48f, textPaint)
            textPaint.textSize = width * 0.05f
            canvas.drawText("Tap to restart", width / 2f, height * 0.54f, textPaint)
        }
        drawBackButton(canvas, width, height)
    }
}
