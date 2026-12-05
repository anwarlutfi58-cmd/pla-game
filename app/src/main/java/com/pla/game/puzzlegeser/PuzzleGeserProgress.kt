package com.pla.game.puzzlegeser

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Puzzle Geser: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object PuzzleGeserProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "puzzlegeser_progress")
}
