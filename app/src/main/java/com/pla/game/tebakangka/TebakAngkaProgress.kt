package com.pla.game.tebakangka

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Tebak Angka: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object TebakAngkaProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "tebakangka_progress")
}
