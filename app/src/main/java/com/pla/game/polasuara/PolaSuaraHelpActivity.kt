package com.pla.game.polasuara

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Ikuti Pola Suara sendiri, terpisah dari layar permainan. */
class PolaSuaraHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.polasuara_help_activity)
        findViewById<TextView>(R.id.polasuaraHelpTitle).text = PolaSuaraHelp.TITLE
        val txt = findViewById<TextView>(R.id.polasuaraHelpText)
        txt.text = PolaSuaraHelp.TEXT
        txt.contentDescription = PolaSuaraHelp.TEXT
        findViewById<Button>(R.id.polasuaraHelpBack).setOnClickListener { finish() }
    }
}
