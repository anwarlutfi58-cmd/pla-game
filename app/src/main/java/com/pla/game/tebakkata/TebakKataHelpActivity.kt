package com.pla.game.tebakkata

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Tebak Kata sendiri, terpisah dari layar permainan. */
class TebakKataHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakkata_help_activity)
        findViewById<TextView>(R.id.tebakkataHelpTitle).text = TebakKataHelp.TITLE
        val txt = findViewById<TextView>(R.id.tebakkataHelpText)
        txt.text = TebakKataHelp.TEXT
        txt.contentDescription = TebakKataHelp.TEXT
        findViewById<Button>(R.id.tebakkataHelpBack).setOnClickListener { finish() }
    }
}
