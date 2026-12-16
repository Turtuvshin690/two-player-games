package com.example.twoplayergames

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class TicTacToeView(context: Context, private val onExit: () -> Unit) : View(context) {
    private var board = IntArray(9)
    private var current = 1
    private var starter = 1
    private var scores = intArrayOf(0, 0)
    private var roundWinner = 0

    private val bgPaint = Paint().apply { color = Color.parseColor("#101418") }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#78909C"); strokeWidth = 6f }
    private val xPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4FC3F7"); style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val oPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF5252"); style = Paint.Style.STROKE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val lines = listOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )

    private fun cellSize() = min(width.toFloat(), height * 0.72f) / 3f
    private fun boardLeft() = width / 2f - cellSize() * 3f / 2f
    private fun boardTop() = height * 0.20f

    private fun resetRound() {
        board.fill(0)
        starter = if (starter == 1) 2 else 1
        current = starter
        roundWinner = 0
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
            if (board[line[0]] == current && board[line[1]] == current && board[line[2]] == current) won = true
        }
        if (won) { roundWinner = current; scores[current - 1]++ }
        else if (board.all { it != 0 }) { roundWinner = 3 }
        else { current = if (current == 1) 2 else 1 }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bgPaint.color)
        drawBackButton(canvas, width, height)
        textPaint.textSize = width * 0.055f
        textPaint.color = Color.WHITE
        canvas.drawText("P1 (X): " + scores[0] + "    P2 (O): " + scores[1], width / 2f, height * 0.11f, textPaint)

        val cell = cellSize(); val left = boardLeft(); val top = boardTop(); val side = cell * 3f
        for (i in 1..2) {
            canvas.drawLine(left + cell * i, top, left + cell * i, top + side, linePaint)
            canvas.drawLine(left, top + cell * i, left + side, top + cell * i, linePaint)
        }
        xPaint.strokeWidth = cell * 0.09f
        oPaint.strokeWidth = cell * 0.09f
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
        textPaint.textSize = width * 0.06f
        val status = when (roundWinner) {
            1 -> "P1 wins! Tap board for next round"
            2 -> "P2 wins! Tap board for next round"
            3 -> "Draw! Tap board for next round"
            else -> if (current == 1) "P1's turn (X)" else "P2's turn (O)"
        }
        canvas.drawText(status, width / 2f, top + side + height * 0.07f, textPaint)
    }
}
