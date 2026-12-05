package com.pla.game.batuguntingkertas

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Batu Gunting Kertas sendiri, terpisah dari layar permainan. */
class BatuGuntingKertasHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.batuguntingkertas_help_activity)
        findViewById<TextView>(R.id.batuguntingkertasHelpTitle).text = BatuGuntingKertasHelp.TITLE
        val txt = findViewById<TextView>(R.id.batuguntingkertasHelpText)
        txt.text = BatuGuntingKertasHelp.TEXT
        txt.contentDescription = BatuGuntingKertasHelp.TEXT
        findViewById<Button>(R.id.batuguntingkertasHelpBack).setOnClickListener { finish() }
    }
}
