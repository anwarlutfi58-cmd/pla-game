package com.pla.game.memori

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Memori Pasangan sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class MemoriStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.memori_start_activity)
        val progress = MemoriProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Memori Pasangan",
            progress = progress,
            info = findViewById(R.id.memoriStartInfo),
            btnLanjutkan = findViewById(R.id.memoriStartLanjutkan),
            inputLevel = findViewById(R.id.memoriStartInput),
            btnBuka = findViewById(R.id.memoriStartBuka),
            btnAwal = findViewById(R.id.memoriStartAwal),
            btnBantuan = findViewById(R.id.memoriStartBantuan),
            btnKembali = findViewById(R.id.memoriStartKembali),
            helpActivity = MemoriHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, MemoriActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
