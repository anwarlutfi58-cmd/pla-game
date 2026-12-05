package com.pla.game.tebakkata

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Tebak Kata: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object TebakKataProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "tebakkata_progress")
}
