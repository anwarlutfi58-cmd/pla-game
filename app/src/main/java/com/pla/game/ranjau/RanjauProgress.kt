package com.pla.game.ranjau

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Ranjau: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object RanjauProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "ranjau_progress")
}
