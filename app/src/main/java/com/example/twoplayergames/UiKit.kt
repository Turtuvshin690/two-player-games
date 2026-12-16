package com.example.twoplayergames

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface

fun fillPaint(hex: String): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor(hex); style = Paint.Style.FILL
}

fun alphaPaint(a: Int, r: Int, g: Int, b: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.argb(a, r, g, b); style = Paint.Style.FILL
}

fun strokePaint(hex: String, width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor(hex); style = Paint.Style.STROKE
    strokeWidth = width; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
}

fun boldTextPaint(size: Float, hex: String, align: Paint.Align = Paint.Align.CENTER): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor(hex); style = Paint.Style.FILL
        textSize = size; textAlign = align
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

fun drawBoldText(canvas: Canvas, text: String, x: Float, y: Float, size: Float, hex: String, align: Paint.Align = Paint.Align.CENTER) {
    canvas.drawText(text, x, y, boldTextPaint(size, hex, align))
}

fun drawChunkyText(canvas: Canvas, text: String, x: Float, y: Float, size: Float, fillHex: String, align: Paint.Align = Paint.Align.CENTER) {
    val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B"); style = Paint.Style.STROKE
        strokeWidth = size * 0.18f; strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
        textSize = size; textAlign = align
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(text, x, y, outline)
    canvas.drawText(text, x, y, boldTextPaint(size, fillHex, align))
}

fun drawChunkyCard(canvas: Canvas, rect: RectF, radius: Float, fillHex: String, strokeWidth: Float) {
    val shadowRect = RectF(rect.left + 10f, rect.top + 12f, rect.right + 10f, rect.bottom + 12f)
    canvas.drawRoundRect(shadowRect, radius, radius, alphaPaint(70, 15, 23, 42))
    canvas.drawRoundRect(rect, radius, radius, fillPaint(fillHex))
    canvas.drawRoundRect(rect, radius, radius, strokePaint("#1E293B", strokeWidth))
}
