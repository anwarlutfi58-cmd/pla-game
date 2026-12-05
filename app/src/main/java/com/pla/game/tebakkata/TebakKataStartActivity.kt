package com.pla.game.tebakkata

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Tebak Kata sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class TebakKataStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakkata_start_activity)
        val progress = TebakKataProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tebak Kata",
            progress = progress,
            info = findViewById(R.id.tebakkataStartInfo),
            btnLanjutkan = findViewById(R.id.tebakkataStartLanjutkan),
            inputLevel = findViewById(R.id.tebakkataStartInput),
            btnBuka = findViewById(R.id.tebakkataStartBuka),
            btnAwal = findViewById(R.id.tebakkataStartAwal),
            btnBantuan = findViewById(R.id.tebakkataStartBantuan),
            btnKembali = findViewById(R.id.tebakkataStartKembali),
            helpActivity = TebakKataHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, TebakKataActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
