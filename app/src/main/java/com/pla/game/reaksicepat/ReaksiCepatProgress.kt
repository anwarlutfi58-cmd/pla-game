package com.pla.game.reaksicepat

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Reaksi Cepat: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object ReaksiCepatProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "reaksicepat_progress")
}
