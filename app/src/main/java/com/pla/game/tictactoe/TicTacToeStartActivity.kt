package com.pla.game.tictactoe

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar pilihan Tic-Tac-Toe sebelum bermain: lanjutkan level terakhir, pilih level, atau mulai dari awal. */
class TicTacToeStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tictactoe_start_activity)
        val progress = TicTacToeProgress.create(this)
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tic-Tac-Toe",
            progress = progress,
            info = findViewById(R.id.tictactoeStartInfo),
            btnLanjutkan = findViewById(R.id.tictactoeStartLanjutkan),
            inputLevel = findViewById(R.id.tictactoeStartInput),
            btnBuka = findViewById(R.id.tictactoeStartBuka),
            btnAwal = findViewById(R.id.tictactoeStartAwal),
            btnBantuan = findViewById(R.id.tictactoeStartBantuan),
            btnKembali = findViewById(R.id.tictactoeStartKembali),
            helpActivity = TicTacToeHelpActivity::class.java
        ) { level ->
            startActivity(
                Intent(this, TicTacToeActivity::class.java)
                    .putExtra(LevelProgress.EXTRA_LEVEL, level)
            )
        }
    }
}
