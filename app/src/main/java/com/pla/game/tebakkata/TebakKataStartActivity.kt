package com.pla.game.tebakkata

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Tebak Kata: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class TebakKataStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakkata_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tebak Kata",
            intro = TebakKataHelp.INTRO,
            progress = TebakKataProgress.create(this),
            info = findViewById(R.id.tebakkataStartInfo),
            btnUtama = findViewById(R.id.tebakkataStartLanjutkan),
            btnBantuan = findViewById(R.id.tebakkataStartBantuan),
            btnKembali = findViewById(R.id.tebakkataStartKembali),
            helpActivity = TebakKataHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, TebakKataActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
