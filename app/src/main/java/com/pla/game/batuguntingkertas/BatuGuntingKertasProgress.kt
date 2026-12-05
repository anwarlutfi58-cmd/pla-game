package com.pla.game.batuguntingkertas

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Batu Gunting Kertas: hanya membungkus LevelProgress bersama dengan nama berkas khusus permainan ini. */
object BatuGuntingKertasProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "batuguntingkertas_progress")
}
