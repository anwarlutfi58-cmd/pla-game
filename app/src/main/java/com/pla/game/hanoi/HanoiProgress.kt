package com.pla.game.hanoi

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Menara Hanoi: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object HanoiProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "hanoi_progress")
}
