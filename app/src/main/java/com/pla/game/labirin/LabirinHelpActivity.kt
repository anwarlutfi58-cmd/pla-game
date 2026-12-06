package com.pla.game.labirin

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Labirin sendiri, terpisah dari layar permainan. */
class LabirinHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.labirin_help_activity)
        findViewById<TextView>(R.id.labirinHelpTitle).text = LabirinHelp.TITLE
        val txt = findViewById<TextView>(R.id.labirinHelpText)
        txt.text = LabirinHelp.TEXT
        txt.contentDescription = LabirinHelp.TEXT
        findViewById<Button>(R.id.labirinHelpBack).setOnClickListener { finish() }
    }
}
