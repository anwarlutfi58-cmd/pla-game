package com.pla.game.puzzlegeser

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Puzzle Geser: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class PuzzleGeserStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.puzzlegeser_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Puzzle Geser",
            intro = PuzzleGeserHelp.INTRO,
            progress = PuzzleGeserProgress.create(this),
            info = findViewById(R.id.puzzlegeserStartInfo),
            btnUtama = findViewById(R.id.puzzlegeserStartLanjutkan),
            btnBantuan = findViewById(R.id.puzzlegeserStartBantuan),
            btnKembali = findViewById(R.id.puzzlegeserStartKembali),
            helpActivity = PuzzleGeserHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, PuzzleGeserActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
