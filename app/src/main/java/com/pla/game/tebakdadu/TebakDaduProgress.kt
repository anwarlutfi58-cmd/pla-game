package com.pla.game.tebakdadu

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Tebak Dadu: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object TebakDaduProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "tebakdadu_progress")
}
