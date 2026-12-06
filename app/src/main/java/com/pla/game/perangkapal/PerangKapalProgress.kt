package com.pla.game.perangkapal

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Perang Kapal: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object PerangKapalProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "perangkapal_progress")
}
