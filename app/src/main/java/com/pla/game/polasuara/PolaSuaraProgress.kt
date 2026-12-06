package com.pla.game.polasuara

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Ikuti Pola Suara: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object PolaSuaraProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "polasuara_progress")
}
