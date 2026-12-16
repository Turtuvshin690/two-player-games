package com.example.twoplayergames

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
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

    private fun courtLeft() = width * 0.06f
    private fun courtRight() = width * 0.94f
    private fun courtTop() = height * 0.15f
    private fun courtBottom() = height * 0.93f
    private fun courtWidth() = courtRight() - courtLeft()
    private fun courtHeight() = courtBottom() - courtTop()
    private fun paddleWidth() = courtWidth() * 0.30f
    private fun paddleHeight() = max(20f, courtHeight() * 0.026f)
    private fun topPaddleY() = courtTop() + courtHeight() * 0.12f
    private fun bottomPaddleY() = courtBottom() - courtHeight() * 0.12f
    private fun serveSpeed() = min(courtWidth(), courtHeight()) * 0.85f
    private fun clampPaddleX(x: Float): Float =
        if (width > 0) x.coerceIn(courtLeft() + paddleWidth() / 2f, courtRight() - paddleWidth() / 2f) else x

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
        if (!started && w > 0 && h > 0) { topX = (courtLeft() + courtRight()) / 2f; bottomX = topX; resetBall(true); started = true }
    }

    private fun resetBall(down: Boolean) {
        ballX = (courtLeft() + courtRight()) / 2f; ballY = (courtTop() + courtBottom()) / 2f
        ballR = max(12f, min(courtWidth(), courtHeight()) * 0.032f)
        val speed = serveSpeed()
        velY = if (down) speed * 0.92f else -speed * 0.92f
        val dir = if ((p1Score + p2Score) % 2 == 0) 1f else -1f
        velX = dir * speed * 0.39f
    }
    private fun restart() {
        p1Score = 0; p2Score = 0; winner = null
        topX = (courtLeft() + courtRight()) / 2f; bottomX = topX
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
        if (ballX - ballR < courtLeft()) { ballX = courtLeft() + ballR; velX = abs(velX) }
        if (ballX + ballR > courtRight()) { ballX = courtRight() - ballR; velX = -abs(velX) }
        val pw = paddleWidth(); val ph = paddleHeight()
        if (velY < 0f) {
            val py = topPaddleY()
            if (ballY - ballR <= py + ph / 2f && ballY - ballR >= py - ph / 2f - ballR * 2f && abs(ballX - topX) <= pw / 2f + ballR) bounce(true)
 gas        }
        if (velY > 0f) {
            val py = bottomPaddleY()
            if (ballY + ballR >= py - ph / 2f && ballY + ballR <= py + ph / 2f + ballR * 2f && abs(ballX - bottomX) <= pw / 2f + ballR) bounce(false)
        }
        if (ballY < courtTop() - ballR) {
            p1Score++
            if (p1Score >= 5) winner = "P1 WINS!" else resetBall(false)
        } else if (ballY > courtBottom() + ballR) {
            p2Score++
            if (p2Score >= 5) winner = "P2 WINS!" else resetBall(true)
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

    private fun drawPaddle(canvas: Canvas, cx: Float, cy: Float, colorHex: String, darkHex: String) {
        val pw = paddleWidth(); val ph = paddleHeight()
        val body = RectF(cx - pw / 2f, cy - ph / 2f, cx + pw / 2f, cy + ph / 2f)
        val shadow = RectF(body.left + 6f, body.top + 8f, body.right + 6f, body.bottom + 8f)
        canvas.drawRoundRect(shadow, ph / 2f, ph / 2f, alphaPaint(70, 15, 23, 42))
        canvas.drawRoundRect(body, ph / 2f, ph / 2f, fillPaint(colorHex))
        canvas.drawRoundRect(body, ph / 2f, ph / 2f, strokePaint("#1E293B", max(4f, min(width, height) * 0.008f)))
        val shine = RectF(body.left + pw * 0.10f, body.top + ph * 0.12f, body.right - pw * 0.10f, body.top + ph * 0.42f)
        canvas.drawRoundRect(shine, ph * 0.15f, ph * 0.15f, alphaPaint(90, 255, 255, 255))
        canvas.drawCircle(cx, cy, ph * 0.48f, fillPaint(darkHex))
        canvas.drawCircle(cx, cy, ph * 0.48f, strokePaint("#1E293B", max(3f, min(width, height) * 0.005f)))
        canvas.drawCircle(cx - ph * 0.14f, cy - ph * 0.14f, ph * 0.13f, alphaPaint(220, 255, 255, 255))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height.toFloat(), intArrayOf(Color.parseColor("#2563EB"), Color.parseColor("#0EA5E9")), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        val court = RectF(courtLeft(), courtTop(), courtRight(), courtBottom())
        val cr = min(width, height) * 0.035f
        val outlineW = max(5f, min(width, height) * 0.011f)
        val shadowR = RectF(court.left + 10f, court.top + 12f, court.right + 10f, court.bottom + 12f)
        canvas.drawRoundRect(shadowR, cr, cr, alphaPaint(70, 15, 23, 42))
        canvas.drawRoundRect(court, cr, cr, fillPaint("#F8FAFC"))

        canvas.save()
        val clipPath = Path().apply { addRoundRect(court, cr, cr, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        val midY = (court.top + court.bottom) / 2f
        canvas.drawRect(court.left, court.top, court.right, midY, alphaPaint(80, 254, 202, 202))
        canvas.drawRect(court.left, midY, court.right, court.bottom, alphaPaint(80, 191, 219, 254))
        canvas.drawCircle((court.left + court.right) / 2f, midY, courtHeight() * 0.34f, alphaPaint(40, 255, 255, 255))
        canvas.drawLine(court.left, midY, court.right, midY, strokePaint("#1E293B", outlineW * 0.8f))
        canvas.drawCircle((court.left + court.right) / 2f, midY, courtHeight() * 0.09f, strokePaint("#3B82F6", outlineW * 0.8f))
        canvas.restore()
        canvas.drawRoundRect(court, cr, cr, strokePaint("#1E293B", outlineW))

        drawPaddle(canvas, topX, topPaddleY(), "#EF4444", "#B91C1C")
        drawPaddle(canvas, bottomX, bottomPaddleY(), "#3B82F6", "#1D4ED8")

        val speed = sqrt(velX * velX + velY * velY)
        if (speed > 0f && winner == null) {
            val ux = velX / speed; val uy = velY / speed
            for (i in 3 downTo 1) {
                val tx = ballX - ux * ballR * 0.9f * i; val ty = ballY - uy * ballR * 0.9f * i
                canvas.drawCircle(tx, ty, ballR * (1f - i * 0.16f), alphaPaint(100 - i * 22, 255, 183, 3))
            }
        }
        canvas.drawCircle(ballX, ballY, ballR, fillPaint("#FFC107"))
        canvas.drawCircle(ballX, ballY, ballR, strokePaint("#1E293B", outlineW * 0.6f))
        canvas.drawCircle(ballX - ballR * 0.35f, ballY - ballR * 0.38f, ballR * 0.22f, alphaPaint(230, 255, 255, 255))

        val pill = RectF(width * 0.29f, height * 0.035f, width * 0.92f, height * 0.095f)
        drawChunkyCard(canvas, pill, pill.height() / 2f, "#1E293B", outlineW * 0.5f)
        val scoreSize = pill.height() * 0.52f
        val scoreY = pill.centerY() + scoreSize * 0.35f
        drawChunkyText(canvas, "P2  " + p2Score, pill.centerX() - width * 0.14f, scoreY, scoreSize, "#FF6B6B")
        drawChunkyText(canvas, "P1  " + p1Score, pill.centerX() + width * 0.14f, scoreY, scoreSize, "#4FC3F7")
        canvas.drawCircle(pill.centerX(), pill.centerY(), pill.height() * 0.09f, fillPaint("#FFFFFF"))

        drawChunkyText(canvas, "Drag your paddle - first to 5 wins", width / 2f, height * 0.978f, width * 0.038f, "#FFFFFF")

        if (winner != null) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), alphaPaint(160, 15, 23, 42))
            drawChunkyText(canvas, winner!!, width / 2f, height * 0.47f, width * 0.11f, "#FFD54F")
            drawChunkyText(canvas, "Tap anywhere to restart", width / 2f, height * 0.535f, width * 0.045f, "#FFFFFF")
        }
        drawBackButton(canvas, width, height)
    }
}
