package com.pla.game.tebakangka

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Tebak Angka sendiri, terpisah dari layar permainan. */
class TebakAngkaHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakangka_help_activity)
        findViewById<TextView>(R.id.tebakangkaHelpTitle).text = TebakAngkaHelp.TITLE
        val txt = findViewById<TextView>(R.id.tebakangkaHelpText)
        txt.text = TebakAngkaHelp.TEXT
        txt.contentDescription = TebakAngkaHelp.TEXT
        findViewById<Button>(R.id.tebakangkaHelpBack).setOnClickListener { finish() }
    }
}
