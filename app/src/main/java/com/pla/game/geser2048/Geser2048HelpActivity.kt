package com.pla.game.geser2048

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Geser 2048 sendiri, terpisah dari layar permainan. */
class Geser2048HelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.geser2048_help_activity)
        findViewById<TextView>(R.id.geser2048HelpTitle).text = Geser2048Help.TITLE
        val txt = findViewById<TextView>(R.id.geser2048HelpText)
        txt.text = Geser2048Help.TEXT
        txt.contentDescription = Geser2048Help.TEXT
        findViewById<Button>(R.id.geser2048HelpBack).setOnClickListener { finish() }
    }
}
