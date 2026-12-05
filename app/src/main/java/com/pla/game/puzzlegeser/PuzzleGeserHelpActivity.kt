package com.pla.game.puzzlegeser

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Puzzle Geser sendiri, terpisah dari layar permainan. */
class PuzzleGeserHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.puzzlegeser_help_activity)
        findViewById<TextView>(R.id.puzzlegeserHelpTitle).text = PuzzleGeserHelp.TITLE
        val txt = findViewById<TextView>(R.id.puzzlegeserHelpText)
        txt.text = PuzzleGeserHelp.TEXT
        txt.contentDescription = PuzzleGeserHelp.TEXT
        findViewById<Button>(R.id.puzzlegeserHelpBack).setOnClickListener { finish() }
    }
}
