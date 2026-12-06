package com.pla.game.tebakdadu

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Tebak Dadu: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class TebakDaduStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakdadu_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tebak Dadu",
            intro = TebakDaduHelp.INTRO,
            progress = TebakDaduProgress.create(this),
            info = findViewById(R.id.tebakdaduStartInfo),
            btnUtama = findViewById(R.id.tebakdaduStartLanjutkan),
            btnBantuan = findViewById(R.id.tebakdaduStartBantuan),
            btnKembali = findViewById(R.id.tebakdaduStartKembali),
            helpActivity = TebakDaduHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, TebakDaduActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
