package com.pla.game.perangkapal

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Perang Kapal sendiri, terpisah dari layar permainan. */
class PerangKapalHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.perangkapal_help_activity)
        findViewById<TextView>(R.id.perangkapalHelpTitle).text = PerangKapalHelp.TITLE
        val txt = findViewById<TextView>(R.id.perangkapalHelpText)
        txt.text = PerangKapalHelp.TEXT
        txt.contentDescription = PerangKapalHelp.TEXT
        findViewById<Button>(R.id.perangkapalHelpBack).setOnClickListener { finish() }
    }
}
