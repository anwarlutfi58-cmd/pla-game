package com.pla.game.susunkata

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Susun Kata: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object SusunKataProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "susunkata_progress")
}
