package com.example.twoplayergames

import android.app.Activity
import android.os.Bundle
import android.view.View

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMenu()
    }

    private fun showMenu() {
        setContentView(MenuView(this) { index -> setContentView(gameView(index)) })
    }

    private fun gameView(index: Int): View = when (index) {
        0 -> AirHockeyView(this) { showMenu() }
        1 -> TicTacToeView(this) { showMenu() }
        else -> TapRaceView(this) { showMenu() }
    }
}
