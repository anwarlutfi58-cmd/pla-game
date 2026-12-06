package com.pla.game.susunkata

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Susun Kata: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class SusunKataStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.susunkata_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Susun Kata",
            intro = SusunKataHelp.INTRO,
            progress = SusunKataProgress.create(this),
            info = findViewById(R.id.susunkataStartInfo),
            btnUtama = findViewById(R.id.susunkataStartLanjutkan),
            btnBantuan = findViewById(R.id.susunkataStartBantuan),
            btnKembali = findViewById(R.id.susunkataStartKembali),
            helpActivity = SusunKataHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, SusunKataActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
