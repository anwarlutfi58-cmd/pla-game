package com.pla.game.candy

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Candy: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object CandyProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "candy_progress")
}
