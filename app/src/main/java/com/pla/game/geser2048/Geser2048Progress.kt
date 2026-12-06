package com.pla.game.geser2048

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Geser 2048: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object Geser2048Progress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "geser2048_progress")
}
