package com.example.twoplayergames

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class AirHockeyView(context: Context, private val onExit: () -> Unit) : View(context) {
    private val handler = Handler(Looper.getMainLooper())
    private var lastTime = 0L
    private var running = false
    private val loop = object : Runnable {
        override fun run() {
            val now = System.nanoTime()
            val dt = if (lastTime == 0L) 0f else ((now - lastTime) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastTime = now
            update(dt)
            invalidate()
            if (running) handler.postDelayed(this, 16)
        }
    }

    private var ballX = 0f; private var ballY = 0f; private var ballR = 16f
    private var velX = 0f; private var velY = 0f
    private var topX = 0f; private var bottomX = 0f
    private var p1Score = 0; private var p2Score = 0
    private var winner: String? = null
    private var started = false
    private var topPointerId = -1; private var bottomPointerId = -1

    private val bgPaint = Paint().apply { color = Color.parseColor("#101418") }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#546E7A"); strokeWidth = 5f }
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#546E7A"); style = Paint.Style.STROKE; strokeWidth = 4f }
    private val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF5252") }
    private val bottomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4FC3F7") }
    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD54F") }
    private val dimPaint = Paint().apply { color = Color.argb(185, 0, 0, 0) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B0BEC5"); textAlign = Paint.Align.CENTER
    }

    private fun paddleWidth() = width * 0.28f
    private fun paddleHeight() = max(16f, height * 0.016f)
    private fun topPaddleY() = height * 0.08f
    private fun bottomPaddleY() = height * 0.92f
    private fun serveSpeed() = min(width, height).toFloat() * 0.85f
    private fun clampPaddleX(x: Float): Float = if (width > 0) x.coerceIn(paddleWidth() / 2f, width - paddleWidth() / 2f) else x

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!running) { running = true; lastTime = 0L; handler.post(loop) }
    }
    override fun onDetachedFromWindow() {
        running = false; handler.removeCallbacks(loop)
        super.onDetachedFromWindow()
    }
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (!started && w > 0 && h > 0) { topX = w / 2f; bottomX = w / 2f; resetBall(true); started = true }
    }

    private fun resetBall(down: Boolean) {
        ballX = width / 2f; ballY = height / 2f
        ballR = max(12f, min(width, height) * 0.03f)
        val speed = serveSpeed()
        velY = if (down) speed * 0.92f else -speed * 0.92f
        val dir = if ((p1Score + p2Score) % 2 == 0) 1f else -1f
        velX = dir * speed * 0.39f
    }
    private fun restart() {
        p1Score = 0; p2Score = 0; winner = null
        topX = width / 2f; bottomX = width / 2f
        topPointerId = -1; bottomPointerId = -1
        resetBall(true)
    }
    private fun bounce(isTop: Boolean) {
        val speed = sqrt(velX * velX + velY * velY)
        if (speed == 0f) return
        val centerX = if (isTop) topX else bottomX
        velY = if (isTop) abs(velY) else -abs(velY)
        val offset = ((ballX - centerX) / (paddleWidth() / 2f)).coerceIn(-1f, 1f)
        velX += offset * speed * 0.35f
        val minVy = speed * 0.35f
        if (abs(velY) < minVy) {
            val vyDir = if (velY >= 0f) 1f else -1f
            val vxDir = if (velX >= 0f) 1f else -1f
            velY = vyDir * minVy
            velX = vxDir * sqrt(max(speed * speed - velY * velY, 0f))
        } else {
            val len = sqrt(velX * velX + velY * velY)
            velX = velX / len * speed; velY = velY / len * speed
        }
    }
    private fun update(dt: Float) {
        if (winner != null || width == 0 || height == 0 || dt == 0f) return
        ballX += velX * dt; ballY += velY * dt
        if (ballX - ballR < 0f) { ballX = ballR; velX = abs(velX) }
        if (ballX + ballR > width) { ballX = width - ballR; velX = -abs(velX) }
        val pw = paddleWidth(); val ph = paddleHeight()
        if (velY < 0f) {
            val py = topPaddleY()
            if (ballY - ballR <= py + ph / 2f && ballY - ballR >= py - ph / 2f - ballR * 2f && abs(ballX - topX) <= pw / 2f + ballR) bounce(true)
        }
        if (velY > 0f) {
            val py = bottomPaddleY()
            if (ballY + ballR >= py - ph / 2f && ballY + ballR <= py + ph / 2f + ballR * 2f && abs(ballX - bottomX) <= pw / 2f + ballR) bounce(false)
        }
        if (ballY < -ballR) {
            p1Score++
            if (p1Score >= 5) winner = "P1 wins!" else resetBall(false)
        } else if (ballY > height + ballR) {
            p2Score++
            if (p2Score >= 5) winner = "P2 wins!" else resetBall(true)
        }
    }

    private fun assignPointer(id: Int, x: Float, y: Float) {
        if (y < height / 2f) {
            if (topPointerId == -1) { topPointerId = id; topX = clampPaddleX(x) }
        } else {
            if (bottomPointerId == -1) { bottomPointerId = id; bottomX = clampPaddleX(x) }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                val x = event.getX(idx); val y = event.getY(idx)
                if (isBackTap(width, height, x, y)) { onExit(); return true }
                if (winner != null) restart()
                assignPointer(event.getPointerId(idx), x, y)
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    if (id == topPointerId) topX = clampPaddleX(event.getX(i))
                    else if (id == bottomPointerId) bottomX = clampPaddleX(event.getX(i))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val id = event.getPointerId(event.actionIndex)
                if (id == topPointerId) topPointerId = -1 else if (id == bottomPointerId) bottomPointerId = -1
            }
            MotionEvent.ACTION_CANCEL -> { topPointerId = -1; bottomPointerId = -1 }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bgPaint.color)
        canvas.drawLine(0f, height / 2f, width.toFloat(), height / 2f, linePaint)
        canvas.drawCircle(width / 2f, height / 2f, min(width, height) * 0.09f, circlePaint)
        val pw = paddleWidth(); val ph = paddleHeight()
        canvas.drawRoundRect(RectF(topX - pw / 2f, topPaddleY() - ph / 2f, topX + pw / 2f, topPaddleY() + ph / 2f), ph / 2f, ph / 2f, topPaint)
        canvas.drawRoundRect(RectF(bottomX - pw / 2f, bottomPaddleY() - ph / 2f, bottomX + pw / 2f, bottomPaddleY() + ph / 2f), ph / 2f, ph / 2f, bottomPaint)
        canvas.drawCircle(ballX, ballY, ballR, ballPaint)
        textPaint.textSize = width * 0.11f
        textPaint.color = Color.parseColor("#FF5252")
        canvas.drawText(p2Score.toString(), width / 2f, height * 0.19f, textPaint)
        textPaint.color = Color.parseColor("#4FC3F7")
        canvas.drawText(p1Score.toString(), width / 2f, height * 0.88f, textPaint)
        if (winner == null) {
            hintPaint.textSize = width * 0.04f
            canvas.drawText("Both players: drag your paddle - First to 5", width / 2f, height * 0.985f, hintPaint)
        } else {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimPaint)
            textPaint.color = Color.WHITE; textPaint.textSize = width * 0.1f
            canvas.drawText(winner!!, width / 2f, height * 0.48f, textPaint)
            hintPaint.textSize = width * 0.05f
            canvas.drawText("Tap to restart", width / 2f, height * 0.54f, hintPaint)
        }
        drawBackButton(canvas, width, height)
    }
}
