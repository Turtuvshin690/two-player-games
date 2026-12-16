package com.example.twoplayergames

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MenuView(context: Context, private val onSelected: (Int) -> Unit) : View(context) {
    private val cardColors = listOf("#F97316", "#EC4899", "#22C55E")
    private val titles = listOf("AIR HOCKEY", "TIC TAC TOE", "TAP RACE")
    private val subtitles = listOf("2 players - drag your paddle", "X vs O - pass and play", "First to 25 taps wins")

    private fun cardRect(i: Int): RectF {
        val top = height * (0.27f + i * 0.215f)
        return RectF(width * 0.09f, top, width * 0.91f, top + height * 0.175f)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            for (i in 0..2) {
                if (cardRect(i).contains(event.x, event.y)) { onSelected(i); return true }
            }
        }
        return true
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, s: Float) {
        val p = alphaPaint(235, 255, 255, 255)
        canvas.drawOval(RectF(cx - s, cy - s * 0.35f, cx + s, cy + s * 0.35f), p)
        canvas.drawCircle(cx - s * 0.45f, cy - s * 0.15f, s * 0.38f, p)
        canvas.drawCircle(cx + s * 0.40f, cy - s * 0.20f, s * 0.32f, p)
    }

    private fun drawCardIcon(canvas: Canvas, index: Int, cx: Float, cy: Float) {
        val sw = width * 0.008f
        when (index) {
            0 -> {
                val court = RectF(cx - width * 0.10f, cy - height * 0.052f, cx + width * 0.10f, cy + height * 0.052f)
                canvas.drawRoundRect(court, height * 0.02f, height * 0.02f, fillPaint("#F8FAFC"))
                canvas.drawRoundRect(court, height * 0.02f, height * 0.02f, strokePaint("#1E293B", sw))
                canvas.drawLine(cx, court.top, cx, court.bottom, strokePaint("#94A3B8", sw * 0.7f))
                canvas.drawCircle(cx, cy, height * 0.016f, fillPaint("#EAB308"))
                canvas.drawCircle(cx, cy, height * 0.016f, strokePaint("#1E293B", sw * 0.6f))
                val p1 = RectF(cx - width * 0.075f, cy - height * 0.028f, cx - width * 0.045f, cy + height * 0.028f)
                val p2 = RectF(cx + width * 0.045f, cy - height * 0.028f, cx + width * 0.075f, cy + height * 0.028f)
                canvas.drawRoundRect(p1, height * 0.014f, height * 0.014f, fillPaint("#EF4444"))
                canvas.drawRoundRect(p2, height * 0.014f, height * 0.014f, fillPaint("#3B82F6"))
            }
            1 -> {
                val s = minOf(width * 0.20f, height * 0.13f)
                val left = cx - s / 2; val top = cy - s / 2; val cell = s / 3f
                val lp = strokePaint("#FFFFFF", sw * 0.8f)
                canvas.drawLine(left + cell, top, left + cell, top + s, lp)
                canvas.drawLine(left + 2 * cell, top, left + 2 * cell, top + s, lp)
                canvas.drawLine(left, top + cell, left + s, top + cell, lp)
                canvas.drawLine(left, top + 2 * cell, left + s, top + 2 * cell, lp)
                val xp = strokePaint("#2563EB", cell * 0.22f)
                val inset = cell * 0.22f
                canvas.drawLine(left + inset, top + inset, left + cell - inset, top + cell - inset, xp)
                canvas.drawLine(left + cell - inset, top + inset, left + inset, top + cell - inset, xp)
                canvas.drawCircle(left + cell * 1.5f, top + cell * 1.5f, cell * 0.28f, strokePaint("#EF4444", cell * 0.22f))
            }
            else -> {
                val s = minOf(width * 0.18f, height * 0.12f)
                val bolt = Path().apply {
                    moveTo(cx + s * 0.10f, cy - s * 0.52f)
                    lineTo(cx - s * 0.20f, cy + s * 0.06f)
                    lineTo(cx + s * 0.02f, cy + s * 0.06f)
                    lineTo(cx - s * 0.10f, cy + s * 0.52f)
                    lineTo(cx + s * 0.24f, cy - s * 0.08f)
                    lineTo(cx + s * 0.02f, cy - s * 0.08f)
                    close()
                }
                canvas.drawPath(bolt, fillPaint("#FFD54F"))
                canvas.drawPath(bolt, strokePaint("#1E293B", sw))
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height.toFloat(), intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#0284C7")), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        val sunX = width * 0.86f; val sunY = height * 0.07f; val sunR = width * 0.05f
        val rayPaint = strokePaint("#FDE047", width * 0.010f)
        for (i in 0..7) {
            val a = i * PI / 4.0
            canvas.drawLine((sunX + cos(a) * sunR * 1.3).toFloat(), (sunY + sin(a) * sunR * 1.3).toFloat(), (sunX + cos(a) * sunR * 1.75).toFloat(), (sunY + sin(a) * sunR * 1.75).toFloat(), rayPaint)
        }
        canvas.drawCircle(sunX, sunY, sunR, fillPaint("#FDE047"))
        canvas.drawCircle(sunX, sunY, sunR, strokePaint("#1E293B", width * 0.007f))

        drawCloud(canvas, width * 0.16f, height * 0.06f, width * 0.075f)
        drawCloud(canvas, width * 0.68f, height * 0.17f, width * 0.055f)

        val confetti = listOf(0.05f to 0.24f, 0.93f to 0.26f, 0.12f to 0.13f, 0.55f to 0.05f, 0.88f to 0.88f, 0.07f to 0.72f, 0.35f to 0.92f, 0.65f to 0.95f)
        val confettiColors = listOf("#EF4444", "#FACC15", "#FFFFFF", "#F472B6")
        for (i in confetti.indices) {
            val (fx, fy) = confetti[i]
            canvas.drawCircle(width * fx, height * fy, width * 0.009f, fillPaint(confettiColors[i % confettiColors.size]))
        }

        canvas.drawOval(RectF(-width * 0.35f, height * 0.88f, width * 0.75f, height * 1.12f), fillPaint("#16A34A"))
        canvas.drawOval(RectF(width * 0.35f, height * 0.90f, width * 1.35f, height * 1.14f), fillPaint("#22C55E"))

        canvas.save()
        canvas.rotate(-2f, width / 2f, height * 0.14f)
        drawChunkyText(canvas, "2 PLAYER", width / 2f, height * 0.135f, width * 0.115f, "#FFD54F")
        drawChunkyText(canvas, "GAMES", width / 2f, height * 0.205f, width * 0.115f, "#FFFFFF")
        canvas.restore()

        for (i in 0..2) {
            val rect = cardRect(i)
            drawChunkyCard(canvas, rect, height * 0.028f, cardColors[i], width * 0.008f)
            drawChunkyText(canvas, titles[i], rect.left + width * 0.045f, rect.centerY() - height * 0.004f, width * 0.058f, "#FFFFFF", Paint.Align.LEFT)
            drawBoldText(canvas, subtitles[i], rect.left + width * 0.045f, rect.centerY() + height * 0.034f, width * 0.034f, "#FFFFFF", Paint.Align.LEFT)
            drawCardIcon(canvas, i, width * 0.78f, rect.centerY())
        }
    }
}
