package com.pla.game.kuis

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Kuis Pengetahuan: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object KuisProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "kuis_progress")
}
