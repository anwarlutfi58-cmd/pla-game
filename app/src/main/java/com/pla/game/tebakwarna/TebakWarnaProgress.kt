package com.pla.game.tebakwarna

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Tebak Warna: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object TebakWarnaProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "tebakwarna_progress")
}
