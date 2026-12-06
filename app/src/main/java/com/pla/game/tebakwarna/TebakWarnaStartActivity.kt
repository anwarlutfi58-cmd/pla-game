package com.pla.game.tebakwarna

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Tebak Warna: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class TebakWarnaStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakwarna_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tebak Warna",
            intro = TebakWarnaHelp.INTRO,
            progress = TebakWarnaProgress.create(this),
            info = findViewById(R.id.tebakwarnaStartInfo),
            btnUtama = findViewById(R.id.tebakwarnaStartLanjutkan),
            btnBantuan = findViewById(R.id.tebakwarnaStartBantuan),
            btnKembali = findViewById(R.id.tebakwarnaStartKembali),
            helpActivity = TebakWarnaHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, TebakWarnaActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
