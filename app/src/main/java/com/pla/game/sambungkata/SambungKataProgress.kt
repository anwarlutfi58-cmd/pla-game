package com.pla.game.sambungkata

import android.content.Context
import com.pla.game.common.level.LevelProgress

/** Penyimpan progres Sambung Kata: membungkus LevelProgress dengan nama berkas khusus permainan ini. */
object SambungKataProgress {
    fun create(context: Context): LevelProgress = LevelProgress(context, "sambungkata_progress")
}
