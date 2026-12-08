package com.pla.game.candy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Candy: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class CandyStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.candy_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Candy",
            intro = CandyHelp.INTRO,
            progress = CandyProgress.create(this),
            info = findViewById(R.id.candyStartInfo),
            btnUtama = findViewById(R.id.candyStartLanjutkan),
            btnBantuan = findViewById(R.id.candyStartBantuan),
            btnKembali = findViewById(R.id.candyStartKembali),
            helpActivity = CandyHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, CandyActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
