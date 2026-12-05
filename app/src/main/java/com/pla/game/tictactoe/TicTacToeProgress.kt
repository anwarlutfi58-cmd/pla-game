package com.pla.game.tictactoe

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Tic-Tac-Toe: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object TicTacToeProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "tictactoe_progress")
}
