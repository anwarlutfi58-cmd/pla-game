package com.pla.game.candy

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Candy sendiri, terpisah dari layar permainan. */
class CandyHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.candy_help_activity)
        findViewById<TextView>(R.id.candyHelpTitle).text = CandyHelp.TITLE
        val txt = findViewById<TextView>(R.id.candyHelpText)
        txt.text = CandyHelp.TEXT
        txt.contentDescription = CandyHelp.TEXT
        findViewById<Button>(R.id.candyHelpBack).setOnClickListener { finish() }
    }
}
