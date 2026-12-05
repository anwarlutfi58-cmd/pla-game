package com.pla.game.tictactoe

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Tic-Tac-Toe sendiri, terpisah dari layar permainan. */
class TicTacToeHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tictactoe_help_activity)
        findViewById<TextView>(R.id.tictactoeHelpTitle).text = TicTacToeHelp.TITLE
        val txt = findViewById<TextView>(R.id.tictactoeHelpText)
        txt.text = TicTacToeHelp.TEXT
        txt.contentDescription = TicTacToeHelp.TEXT
        findViewById<Button>(R.id.tictactoeHelpBack).setOnClickListener { finish() }
    }
}
