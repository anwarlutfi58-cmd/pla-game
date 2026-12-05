package com.pla.game.sudokumini

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Sudoku Mini sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class SudokuMiniStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sudokumini_start_activity)
        val progress = SudokuMiniProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Sudoku Mini",
            progress = progress,
            info = findViewById(R.id.sudokuminiStartInfo),
            btnLanjutkan = findViewById(R.id.sudokuminiStartLanjutkan),
            inputLevel = findViewById(R.id.sudokuminiStartInput),
            btnBuka = findViewById(R.id.sudokuminiStartBuka),
            btnAwal = findViewById(R.id.sudokuminiStartAwal),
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
