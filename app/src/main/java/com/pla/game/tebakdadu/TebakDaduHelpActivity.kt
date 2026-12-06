package com.pla.game.tebakdadu

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Tebak Dadu sendiri, terpisah dari layar permainan. */
class TebakDaduHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakdadu_help_activity)
        findViewById<TextView>(R.id.tebakdaduHelpTitle).text = TebakDaduHelp.TITLE
        val txt = findViewById<TextView>(R.id.tebakdaduHelpText)
        txt.text = TebakDaduHelp.TEXT
        txt.contentDescription = TebakDaduHelp.TEXT
        findViewById<Button>(R.id.tebakdaduHelpBack).setOnClickListener { finish() }
    }
}
