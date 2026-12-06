package com.pla.game.labirin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Labirin: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class LabirinStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.labirin_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Labirin",
            intro = LabirinHelp.INTRO,
            progress = LabirinProgress.create(this),
            info = findViewById(R.id.labirinStartInfo),
            btnUtama = findViewById(R.id.labirinStartLanjutkan),
            btnBantuan = findViewById(R.id.labirinStartBantuan),
            btnKembali = findViewById(R.id.labirinStartKembali),
            helpActivity = LabirinHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, LabirinActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
