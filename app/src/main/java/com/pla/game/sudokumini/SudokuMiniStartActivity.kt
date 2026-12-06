package com.pla.game.sudokumini

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Sudoku Mini: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class SudokuMiniStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sudokumini_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Sudoku Mini",
            intro = SudokuMiniHelp.INTRO,
            progress = SudokuMiniProgress.create(this),
            info = findViewById(R.id.sudokuminiStartInfo),
            btnUtama = findViewById(R.id.sudokuminiStartLanjutkan),
            btnBantuan = findViewById(R.id.sudokuminiStartBantuan),
            btnKembali = findViewById(R.id.sudokuminiStartKembali),
            helpActivity = SudokuMiniHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, SudokuMiniActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
