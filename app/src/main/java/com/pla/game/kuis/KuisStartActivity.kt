package com.pla.game.kuis

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Kuis Pengetahuan: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class KuisStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KuisDataLoader.muat(this)
        setContentView(R.layout.kuis_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Kuis Pengetahuan",
            intro = KuisHelp.INTRO,
            progress = KuisProgress.create(this),
            info = findViewById(R.id.kuisStartInfo),
            btnUtama = findViewById(R.id.kuisStartLanjutkan),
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
