package com.pla.game.reaksicepat

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Reaksi Cepat: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class ReaksiCepatStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.reaksicepat_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Reaksi Cepat",
            intro = ReaksiCepatHelp.INTRO,
            progress = ReaksiCepatProgress.create(this),
            info = findViewById(R.id.reaksicepatStartInfo),
            btnUtama = findViewById(R.id.reaksicepatStartLanjutkan),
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
