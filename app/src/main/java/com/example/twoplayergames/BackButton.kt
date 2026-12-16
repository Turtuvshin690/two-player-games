package com.example.twoplayergames

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.min

fun backButtonRect(w: Int, h: Int) = RectF(20f, 20f, 20f + w * 0.30f, 20f + h * 0.055f)

fun isBackTap(w: Int, h: Int, x: Float, y: Float) = backButtonRect(w, h).contains(x, y)

fun drawBackButton(canvas: Canvas, w: Int, h: Int) {
    val r = backButtonRect(w, h)
    val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#37474F") }
    canvas.drawRoundRect(r, 18f, 18f, bg)
    val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = min(w, h) * 0.045f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("< Menu", r.centerX(), r.centerY() + tp.textSize * 0.35f, tp)
}
