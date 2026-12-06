package com.pla.game.tictactoe

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.level.LevelStartHelper

/** Layar awal Tic-Tac-Toe: aplikasi mengingat sendiri level terakhir; tanpa kolom ketik level. */
class TicTacToeStartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tictactoe_start_activity)
    }

    override fun onResume() {
        super.onResume()
        LevelStartHelper.setup(
            activity = this,
            gameName = "Tic-Tac-Toe",
            intro = TicTacToeHelp.INTRO,
            progress = TicTacToeProgress.create(this),
            info = findViewById(R.id.tictactoeStartInfo),
            btnUtama = findViewById(R.id.tictactoeStartLanjutkan),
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
