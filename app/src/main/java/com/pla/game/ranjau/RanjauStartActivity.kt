package com.pla.game.ranjau

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Ranjau: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class RanjauStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ranjau_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Ranjau",
            intro = RanjauHelp.INTRO,
            progress = RanjauProgress.create(this),
            info = findViewById(R.id.ranjauStartInfo),
            btnUtama = findViewById(R.id.ranjauStartLanjutkan),
            btnBantuan = findViewById(R.id.ranjauStartBantuan),
            btnKembali = findViewById(R.id.ranjauStartKembali),
            helpActivity = RanjauHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, RanjauActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
