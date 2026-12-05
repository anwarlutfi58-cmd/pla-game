package com.pla.game.sudokumini

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Sudoku Mini sendiri, terpisah dari layar permainan. */
class SudokuMiniHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sudokumini_help_activity)
        findViewById<TextView>(R.id.sudokuminiHelpTitle).text = SudokuMiniHelp.TITLE
        val txt = findViewById<TextView>(R.id.sudokuminiHelpText)
        txt.text = SudokuMiniHelp.TEXT
        txt.contentDescription = SudokuMiniHelp.TEXT
        findViewById<Button>(R.id.sudokuminiHelpBack).setOnClickListener { finish() }
    }
}
