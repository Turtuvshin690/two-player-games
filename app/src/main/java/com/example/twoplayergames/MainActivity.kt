package com.example.twoplayergames

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var menu: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        menu = buildMenu()
        setContentView(menu)
    }

    private fun showMenu() { setContentView(menu) }

    private fun buildMenu(): LinearLayout {
        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#101418"))
            setPadding(pad, pad, pad, pad)
        }
        val title = TextView(this).apply {
            text = "2 Player Games"
            textSize = 36f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Offline - same phone, pass and play"
            textSize = 16f
            setTextColor(Color.parseColor("#B0BEC5"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, pad * 2)
        }
        val logo = android.widget.ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher)
            val logoSize = (170 * resources.displayMetrics.density).toInt()
            layoutParams = LinearLayout.LayoutParams(logoSize, logoSize)
            setPadding(0, 0, 0, pad)
        }
        layout.addView(logo)
        layout.addView(title)
        layout.addView(subtitle)

        fun menuButton(label: String, action: () -> Unit): Button {
            val b = Button(this).apply {
                text = label
                textSize = 22f
                setOnClickListener { action() }
            }
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, pad / 2, 0, pad / 2)
            b.layoutParams = params
            return b
        }

        layout.addView(menuButton("Air Hockey 2P") { setContentView(AirHockeyView(this) { showMenu() }) })
        layout.addView(menuButton("Tic Tac Toe") { setContentView(TicTacToeView(this) { showMenu() }) })
        layout.addView(menuButton("Tap Race") { setContentView(TapRaceView(this) { showMenu() }) })
        return layout
    }
}
