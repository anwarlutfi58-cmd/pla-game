package com.pla.game.batuguntingkertas

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Batu Gunting Kertas: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class BatuGuntingKertasStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.batuguntingkertas_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Batu Gunting Kertas",
            intro = BatuGuntingKertasHelp.INTRO,
            progress = BatuGuntingKertasProgress.create(this),
            info = findViewById(R.id.batuguntingkertasStartInfo),
            btnUtama = findViewById(R.id.batuguntingkertasStartLanjutkan),
            btnBantuan = findViewById(R.id.batuguntingkertasStartBantuan),
            btnKembali = findViewById(R.id.batuguntingkertasStartKembali),
            helpActivity = BatuGuntingKertasHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, BatuGuntingKertasActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
