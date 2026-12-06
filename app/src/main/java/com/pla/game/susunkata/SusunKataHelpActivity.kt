package com.pla.game.susunkata

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Susun Kata sendiri, terpisah dari layar permainan. */
class SusunKataHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.susunkata_help_activity)
        findViewById<TextView>(R.id.susunkataHelpTitle).text = SusunKataHelp.TITLE
        val txt = findViewById<TextView>(R.id.susunkataHelpText)
        txt.text = SusunKataHelp.TEXT
        txt.contentDescription = SusunKataHelp.TEXT
        findViewById<Button>(R.id.susunkataHelpBack).setOnClickListener { finish() }
    }
}
