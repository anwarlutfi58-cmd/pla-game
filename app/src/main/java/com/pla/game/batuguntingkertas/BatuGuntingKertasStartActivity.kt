package com.pla.game.batuguntingkertas

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Batu Gunting Kertas sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class BatuGuntingKertasStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.batuguntingkertas_start_activity)
        val progress = BatuGuntingKertasProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Batu Gunting Kertas",
            progress = progress,
            info = findViewById(R.id.batuguntingkertasStartInfo),
            btnLanjutkan = findViewById(R.id.batuguntingkertasStartLanjutkan),
            inputLevel = findViewById(R.id.batuguntingkertasStartInput),
            btnBuka = findViewById(R.id.batuguntingkertasStartBuka),
            btnAwal = findViewById(R.id.batuguntingkertasStartAwal),
            btnBantuan = findViewById(R.id.batuguntingkertasStartBantuan),
            btnKembali = findViewById(R.id.batuguntingkertasStartKembali),
            helpActivity = BatuGuntingKertasHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, BatuGuntingKertasActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
