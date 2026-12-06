package com.pla.game.sambungkata

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Sambung Kata sendiri, terpisah dari layar permainan. */
class SambungKataHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sambungkata_help_activity)
        findViewById<TextView>(R.id.sambungkataHelpTitle).text = SambungKataHelp.TITLE
        val txt = findViewById<TextView>(R.id.sambungkataHelpText)
        txt.text = SambungKataHelp.TEXT
        txt.contentDescription = SambungKataHelp.TEXT
        findViewById<Button>(R.id.sambungkataHelpBack).setOnClickListener { finish() }
    }
}
