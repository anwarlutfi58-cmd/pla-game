package com.pla.game.kuis

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Kuis Pengetahuan sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class KuisStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.kuis_start_activity)
        val progress = KuisProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Kuis Pengetahuan",
            progress = progress,
            info = findViewById(R.id.kuisStartInfo),
            btnLanjutkan = findViewById(R.id.kuisStartLanjutkan),
            inputLevel = findViewById(R.id.kuisStartInput),
            btnBuka = findViewById(R.id.kuisStartBuka),
            btnAwal = findViewById(R.id.kuisStartAwal),
            btnBantuan = findViewById(R.id.kuisStartBantuan),
            btnKembali = findViewById(R.id.kuisStartKembali),
            helpActivity = KuisHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, KuisActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
