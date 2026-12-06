package com.pla.game.hanoi

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar bantuan Menara Hanoi sendiri, terpisah dari layar permainan. */
class HanoiHelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.hanoi_help_activity)
        findViewById<TextView>(R.id.hanoiHelpTitle).text = HanoiHelp.TITLE
        val txt = findViewById<TextView>(R.id.hanoiHelpText)
        txt.text = HanoiHelp.TEXT
        txt.contentDescription = HanoiHelp.TEXT
        findViewById<Button>(R.id.hanoiHelpBack).setOnClickListener { finish() }
    }
}
