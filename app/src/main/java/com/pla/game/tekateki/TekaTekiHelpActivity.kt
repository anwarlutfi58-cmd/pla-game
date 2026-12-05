package com.pla.game.tekateki

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Teka-Teki sendiri, terpisah dari layar permainan. */
class TekaTekiHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tekateki_help_activity)
        findViewById<TextView>(R.id.tekatekiHelpTitle).text = TekaTekiHelp.TITLE
        val txt = findViewById<TextView>(R.id.tekatekiHelpText)
        txt.text = TekaTekiHelp.TEXT
        txt.contentDescription = TekaTekiHelp.TEXT
        findViewById<Button>(R.id.tekatekiHelpBack).setOnClickListener { finish() }
    }
}
