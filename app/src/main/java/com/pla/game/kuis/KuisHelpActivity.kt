package com.pla.game.kuis

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Kuis Pengetahuan sendiri, terpisah dari layar permainan. */
class KuisHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.kuis_help_activity)
        findViewById<TextView>(R.id.kuisHelpTitle).text = KuisHelp.TITLE
        val txt = findViewById<TextView>(R.id.kuisHelpText)
        txt.text = KuisHelp.TEXT
        txt.contentDescription = KuisHelp.TEXT
        findViewById<Button>(R.id.kuisHelpBack).setOnClickListener { finish() }
    }
}
