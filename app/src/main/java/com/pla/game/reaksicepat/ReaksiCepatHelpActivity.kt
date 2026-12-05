package com.pla.game.reaksicepat

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Reaksi Cepat sendiri, terpisah dari layar permainan. */
class ReaksiCepatHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.reaksicepat_help_activity)
        findViewById<TextView>(R.id.reaksicepatHelpTitle).text = ReaksiCepatHelp.TITLE
        val txt = findViewById<TextView>(R.id.reaksicepatHelpText)
        txt.text = ReaksiCepatHelp.TEXT
        txt.contentDescription = ReaksiCepatHelp.TEXT
        findViewById<Button>(R.id.reaksicepatHelpBack).setOnClickListener { finish() }
    }
}
