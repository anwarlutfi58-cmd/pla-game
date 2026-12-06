package com.pla.game.tebakangka

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Tebak Angka: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class TebakAngkaStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakangka_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tebak Angka",
            intro = TebakAngkaHelp.INTRO,
            progress = TebakAngkaProgress.create(this),
            info = findViewById(R.id.tebakangkaStartInfo),
            btnUtama = findViewById(R.id.tebakangkaStartLanjutkan),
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
