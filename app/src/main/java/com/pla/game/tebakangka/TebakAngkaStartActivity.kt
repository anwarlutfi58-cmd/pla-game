package com.pla.game.tebakangka

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Tebak Angka sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class TebakAngkaStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakangka_start_activity)
        val progress = TebakAngkaProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tebak Angka",
            progress = progress,
            info = findViewById(R.id.tebakangkaStartInfo),
            btnLanjutkan = findViewById(R.id.tebakangkaStartLanjutkan),
            inputLevel = findViewById(R.id.tebakangkaStartInput),
            btnBuka = findViewById(R.id.tebakangkaStartBuka),
            btnAwal = findViewById(R.id.tebakangkaStartAwal),
            btnBantuan = findViewById(R.id.tebakangkaStartBantuan),
            btnKembali = findViewById(R.id.tebakangkaStartKembali),
            helpActivity = TebakAngkaHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, TebakAngkaActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
