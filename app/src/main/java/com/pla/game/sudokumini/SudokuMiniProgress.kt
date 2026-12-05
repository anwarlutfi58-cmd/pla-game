package com.pla.game.sudokumini

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Sudoku Mini: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object SudokuMiniProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "sudokumini_progress")
}
