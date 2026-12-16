package com.example.twoplayergames

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

fun backButtonRect(w: Int, h: Int) = RectF(20f, 20f, 20f + w * 0.26f, 20f + h * 0.060f)

fun isBackTap(w: Int, h: Int, x: Float, y: Float) = backButtonRect(w, h).contains(x, y)

fun drawBackButton(canvas: Canvas, w: Int, h: Int) {
    val r = backButtonRect(w, h)
    drawChunkyCard(canvas, r, r.height() / 2f, "#FFD54F", w * 0.006f)
    drawBoldText(canvas, "< MENU", r.centerX(), r.centerY() + r.height() * 0.16f, r.height() * 0.42f, "#1E293B")
}
