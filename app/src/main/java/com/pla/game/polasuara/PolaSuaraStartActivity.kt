package com.pla.game.polasuara

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Ikuti Pola Suara: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class PolaSuaraStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.polasuara_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Ikuti Pola Suara",
            intro = PolaSuaraHelp.INTRO,
            progress = PolaSuaraProgress.create(this),
            info = findViewById(R.id.polasuaraStartInfo),
            btnUtama = findViewById(R.id.polasuaraStartLanjutkan),
            btnBantuan = findViewById(R.id.polasuaraStartBantuan),
            btnKembali = findViewById(R.id.polasuaraStartKembali),
            helpActivity = PolaSuaraHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, PolaSuaraActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
