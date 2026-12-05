package com.pla.game.memori

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Memori Pasangan sendiri, terpisah dari layar permainan. */
class MemoriHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.memori_help_activity)
        findViewById<TextView>(R.id.memoriHelpTitle).text = MemoriHelp.TITLE
        val txt = findViewById<TextView>(R.id.memoriHelpText)
        txt.text = MemoriHelp.TEXT
        txt.contentDescription = MemoriHelp.TEXT
        findViewById<Button>(R.id.memoriHelpBack).setOnClickListener { finish() }
    }
}
