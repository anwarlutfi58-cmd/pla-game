package com.pla.game.sambungkata

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Sambung Kata: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class SambungKataStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sambungkata_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Sambung Kata",
            intro = SambungKataHelp.INTRO,
            progress = SambungKataProgress.create(this),
            info = findViewById(R.id.sambungkataStartInfo),
            btnUtama = findViewById(R.id.sambungkataStartLanjutkan),
            btnBantuan = findViewById(R.id.sambungkataStartBantuan),
            btnKembali = findViewById(R.id.sambungkataStartKembali),
            helpActivity = SambungKataHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, SambungKataActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
