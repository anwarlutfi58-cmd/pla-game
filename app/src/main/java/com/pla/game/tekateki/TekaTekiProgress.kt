package com.pla.game.tekateki

import android.content.Context
import com.pla.game.common.level.LevelProgress

/**
 * Penyimpan progres Teka-Teki: satu berkas bersama, tetapi level, level
 * tertinggi, dan skor disimpan TERPISAH per tema (awalan kunci per tema),
 * ditambah tema yang terakhir dimainkan.
 */
object TekaTekiProgress {
    private const val PREFS = "tekateki_progress"
    private const val KEY_TEMA_TERAKHIR = "tema_terakhir"

    fun create(context: Context, temaId: String): LevelProgress =
        LevelProgress(context, PREFS, "tema_$temaId")

    fun temaTerakhir(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TEMA_TERAKHIR, TekaTekiTema.daftar.first().id)
            ?: TekaTekiTema.daftar.first().id

    fun simpanTemaTerakhir(context: Context, temaId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_TEMA_TERAKHIR, temaId).apply()
    }
}
