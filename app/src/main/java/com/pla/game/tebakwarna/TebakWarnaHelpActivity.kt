package com.pla.game.tebakwarna

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Tebak Warna sendiri, terpisah dari layar permainan. */
class TebakWarnaHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakwarna_help_activity)
        findViewById<TextView>(R.id.tebakwarnaHelpTitle).text = TebakWarnaHelp.TITLE
        val txt = findViewById<TextView>(R.id.tebakwarnaHelpText)
        txt.text = TebakWarnaHelp.TEXT
        txt.contentDescription = TebakWarnaHelp.TEXT
        findViewById<Button>(R.id.tebakwarnaHelpBack).setOnClickListener { finish() }
    }
}
