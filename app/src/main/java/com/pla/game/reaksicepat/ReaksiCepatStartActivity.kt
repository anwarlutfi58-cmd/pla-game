package com.pla.game.reaksicepat

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Reaksi Cepat sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class ReaksiCepatStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.reaksicepat_start_activity)
        val progress = ReaksiCepatProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Reaksi Cepat",
            progress = progress,
            info = findViewById(R.id.reaksicepatStartInfo),
            btnLanjutkan = findViewById(R.id.reaksicepatStartLanjutkan),
            inputLevel = findViewById(R.id.reaksicepatStartInput),
            btnBuka = findViewById(R.id.reaksicepatStartBuka),
            btnAwal = findViewById(R.id.reaksicepatStartAwal),
            btnBantuan = findViewById(R.id.reaksicepatStartBantuan),
            btnKembali = findViewById(R.id.reaksicepatStartKembali),
            helpActivity = ReaksiCepatHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, ReaksiCepatActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
