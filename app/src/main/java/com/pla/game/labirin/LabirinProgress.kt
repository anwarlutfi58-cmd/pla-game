package com.pla.game.labirin

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Labirin: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object LabirinProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "labirin_progress")
}
