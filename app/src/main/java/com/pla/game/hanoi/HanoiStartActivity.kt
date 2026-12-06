package com.pla.game.hanoi

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Menara Hanoi: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class HanoiStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.hanoi_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Menara Hanoi",
            intro = HanoiHelp.INTRO,
            progress = HanoiProgress.create(this),
            info = findViewById(R.id.hanoiStartInfo),
            btnUtama = findViewById(R.id.hanoiStartLanjutkan),
            btnBantuan = findViewById(R.id.hanoiStartBantuan),
            btnKembali = findViewById(R.id.hanoiStartKembali),
            helpActivity = HanoiHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, HanoiActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
