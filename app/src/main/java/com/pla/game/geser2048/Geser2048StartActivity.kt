package com.pla.game.geser2048

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Geser 2048: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class Geser2048StartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.geser2048_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Geser 2048",
            intro = Geser2048Help.INTRO,
            progress = Geser2048Progress.create(this),
            info = findViewById(R.id.geser2048StartInfo),
            btnUtama = findViewById(R.id.geser2048StartLanjutkan),
            btnBantuan = findViewById(R.id.geser2048StartBantuan),
            btnKembali = findViewById(R.id.geser2048StartKembali),
            helpActivity = Geser2048HelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, Geser2048Activity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
