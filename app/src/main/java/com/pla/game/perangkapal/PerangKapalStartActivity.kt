package com.pla.game.perangkapal

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Perang Kapal: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class PerangKapalStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.perangkapal_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Perang Kapal",
            intro = PerangKapalHelp.INTRO,
            progress = PerangKapalProgress.create(this),
            info = findViewById(R.id.perangkapalStartInfo),
            btnUtama = findViewById(R.id.perangkapalStartLanjutkan),
            btnBantuan = findViewById(R.id.perangkapalStartBantuan),
            btnKembali = findViewById(R.id.perangkapalStartKembali),
            helpActivity = PerangKapalHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, PerangKapalActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
