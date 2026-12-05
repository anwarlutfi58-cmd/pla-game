package com.pla.game.puzzlegeser

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Puzzle Geser sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class PuzzleGeserStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.puzzlegeser_start_activity)
        val progress = PuzzleGeserProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Puzzle Geser",
            progress = progress,
            info = findViewById(R.id.puzzlegeserStartInfo),
            btnLanjutkan = findViewById(R.id.puzzlegeserStartLanjutkan),
            inputLevel = findViewById(R.id.puzzlegeserStartInput),
            btnBuka = findViewById(R.id.puzzlegeserStartBuka),
            btnAwal = findViewById(R.id.puzzlegeserStartAwal),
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
