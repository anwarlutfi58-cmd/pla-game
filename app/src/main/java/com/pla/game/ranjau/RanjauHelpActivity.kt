package com.pla.game.ranjau

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Ranjau sendiri, terpisah dari layar permainan. */
class RanjauHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ranjau_help_activity)
        findViewById<TextView>(R.id.ranjauHelpTitle).text = RanjauHelp.TITLE
        val txt = findViewById<TextView>(R.id.ranjauHelpText)
        txt.text = RanjauHelp.TEXT
        txt.contentDescription = RanjauHelp.TEXT
        findViewById<Button>(R.id.ranjauHelpBack).setOnClickListener { finish() }
    }
}
