package com.pla.game.memori

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Memori Pasangan: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object MemoriProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "memori_progress")
}
