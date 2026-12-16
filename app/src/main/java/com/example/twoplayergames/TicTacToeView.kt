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

class TicTacToeView(context: Context, private val onExit: () -> Unit) : View(context) {
    private var board = IntArray(9)
    private var current = 1
    private var starter = 1
    private var scores = intArrayOf(0, 0)
    private var roundWinner = 0
    private var winLine: IntArray? = null

    private val lines = listOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )

    private fun boardSide() = minOf(width * 0.84f, height * 0.50f)
    private fun cellSize() = boardSide() / 3f
    private fun boardLeft() = (width - boardSide()) / 2f
    private fun boardTop() = height * 0.23f

    private fun resetRound() {
        board.fill(0)
        starter = if (starter == 1) 2 else 1
        current = starter
        roundWinner = 0
        winLine = null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return true
        val x = event.x; val y = event.y
        if (isBackTap(width, height, x, y)) { onExit(); return true }
        if (roundWinner != 0) { resetRound(); invalidate(); return true }
        val cell = cellSize(); val left = boardLeft(); val top = boardTop(); val side = cell * 3f
        if (x < left || x >= left + side || y < top || y >= top + side) return true
        val col = ((x - left) / cell).toInt(); val row = ((y - top) / cell).toInt()
        val idx = row * 3 + col
        if (board[idx] != 0) return true
        board[idx] = current
        var won = false
        for (line in lines) {
            if (board[line[0]] == current && board[line[1]] == current && board[line[2]] == current) { won = true; winLine = line }
        }
        if (won) { roundWinner = current; scores[current - 1]++ }
        else if (board.all { it != 0 }) { roundWinner = 3 }
        else { current = if (current == 1) 2 else 1 }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height.toFloat(), intArrayOf(Color.parseColor("#FFEDD5"), Color.parseColor("#FDBA74")), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)
        val dotPaint = alphaPaint(70, 255, 255, 255)
        for (r in 0..7) {
            for (c in 0..5) {
                canvas.drawCircle(width * (0.08f + c * 0.17f), height * (0.06f + r * 0.125f), width * 0.012f, dotPaint)
            }
        }

        val pill = RectF(width * 0.29f, height * 0.035f, width * 0.92f, height * 0.095f)
        drawChunkyCard(canvas, pill, pill.height() / 2f, "#1E293B", width * 0.007f)
        val scoreSize = pill.height() * 0.50f
        val scoreY = pill.centerY() + scoreSize * 0.35f
        drawChunkyText(canvas, "P2: " + scores[1], pill.centerX() - width * 0.14f, scoreY, scoreSize, "#FF6B6B")
        drawChunkyText(canvas, "P1: " + scores[0], pill.centerX() + width * 0.14f, scoreY, scoreSize, "#4FC3F7")

        val side = boardSide(); val left = boardLeft(); val top = boardTop(); val cell = side / 3f
        val boardRect = RectF(left, top, left + side, top + side)
        val radius = side * 0.05f
        drawChunkyCard(canvas, boardRect, radius, "#FFFFFF", side * 0.018f)

        canvas.save()
        val clipPath = Path().apply { addRoundRect(boardRect, radius, radius, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        for (r in 0..2) {
            for (c in 0..2) {
                if ((r + c) % 2 == 0) {
                    canvas.drawRect(RectF(left + c * cell, top + r * cell, left + (c + 1) * cell, top + (r + 1) * cell), alphaPaint(16, 59, 130, 246))
                }
            }
        }
        canvas.restore()

        val gridPaint = strokePaint("#1E293B", side * 0.018f)
        for (i in 1..2) {
            canvas.drawLine(left + cell * i, top + side * 0.04f, left + cell * i, top + side * 0.96f, gridPaint)
            canvas.drawLine(left + side * 0.04f, top + cell * i, left + side * 0.96f, top + cell * i, gridPaint)
        }

        val xPaint = strokePaint("#2563EB", cell * 0.13f)
        val oPaint = strokePaint("#EF4444", cell * 0.13f)
        for (i in 0..8) {
            val cx = left + (i % 3) * cell + cell / 2f
            val cy = top + (i / 3) * cell + cell / 2f
            val inset = cell * 0.20f
            if (board[i] == 1) {
                canvas.drawLine(cx - inset, cy - inset, cx + inset, cy + inset, xPaint)
                canvas.drawLine(cx + inset, cy - inset, cx - inset, cy + inset, xPaint)
            } else if (board[i] == 2) {
                canvas.drawCircle(cx, cy, cell * 0.28f, oPaint)
            }
        }

        val wl = winLine
        if (wl != null && roundWinner != 0 && roundWinner != 3) {
            fun cellCenter(index: Int): Pair<Float, Float> {
                return Pair(left + (index % 3) * cell + cell / 2f, top + (index / 3) * cell + cell / 2f)
            }
            val (x1, y1) = cellCenter(wl[0])
            val (x2, y2) = cellCenter(wl[2])
            val hlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(190, 250, 204, 21); style = Paint.Style.STROKE
                strokeWidth = cell * 0.20f; strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(x1, y1, x2, y2, hlPaint)
        }

        val statusTop = top + side + height * 0.055f
        val statusRect = RectF(width * 0.09f, statusTop, width * 0.91f, statusTop + height * 0.062f)
        val statusFill = when (roundWinner) {
            1 -> "#DBEAFE"
            2 -> "#FEE2E2"
            3 -> "#FEF3C7"
            else -> "#FFFFFF"
        }
        drawChunkyCard(canvas, statusRect, statusRect.height() / 2f, statusFill, width * 0.007f)
        val statusText = when (roundWinner) {
            1 -> "P1 wins! Tap for next round"
            2 -> "P2 wins! Tap for next round"
            3 -> "Draw! Tap for next round"
            else -> if (current == 1) "P1 turn (X)" else "P2 turn (O)"
        }
        val statusColor = when (roundWinner) {
            1 -> "#1D4ED8"
            2 -> "#B91C1C"
            3 -> "#92400E"
            else -> if (current == 1) "#2563EB" else "#DC2626"
        }
        val statusSize = width * 0.050f
        drawBoldText(canvas, statusText, statusRect.centerX(), statusRect.centerY() + statusSize * 0.35f, statusSize, statusColor)

        drawBackButton(canvas, width, height)
    }
}
