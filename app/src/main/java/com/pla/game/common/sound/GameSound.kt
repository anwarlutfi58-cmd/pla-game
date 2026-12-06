package com.pla.game.common.sound

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Suara permainan bersama untuk semua game baru (game 3–12).
 *
 * Memakai pola yang sama persis dengan SoundHelper asli milik Lutfi di
 * Ular Tangga: ToneGenerator pada STREAM_MUSIC dengan volume 60.
 * Durasi disengaja pendek dan seragam di semua game: efek biasa
 * 60–120 milidetik, benar/salah sekitar 200 milidetik, dan suara
 * kemenangan paling lama 400 milidetik — tidak terlalu panjang dan
 * tidak terlalu pendek, seperti game aslinya.
 *
 * Satu file = satu tanggung jawab: file ini hanya mengurus suara.
 * Setiap Activity yang memakai kelas ini wajib memanggil [release]
 * pada onDestroy.
 */
class GameSound {

    private var tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME)
    } catch (e: Exception) {
        null
    }

    /** Saklar suara: bila false semua fungsi diam. */
    var enabled: Boolean = true

    private fun bunyi(nada: Int, durasiMs: Int) {
        if (!enabled) return
        try {
            tone?.startTone(nada, durasiMs)
        } catch (e: Exception) {
            // Suara tidak boleh membuat permainan berhenti.
        }
    }

    /** Klik/tombol biasa. */
    fun klik() = bunyi(ToneGenerator.TONE_PROP_BEEP, DUR_KLIK)

    /** Geseran berhasil (mis. ubin Puzzle Geser bergerak). */
    fun geser() = bunyi(ToneGenerator.TONE_PROP_BEEP2, DUR_GESER)

    /** Membalik/membuka sesuatu (mis. kartu Memori terbuka). */
    fun balik() = bunyi(ToneGenerator.TONE_PROP_BEEP2, DUR_BALIK)

    /** Jawaban atau langkah benar. */
    fun benar() = bunyi(ToneGenerator.TONE_PROP_ACK, DUR_BENAR)

    /** Jawaban atau langkah salah / tidak bisa dilakukan. */
    fun salah() = bunyi(ToneGenerator.TONE_PROP_NACK, DUR_SALAH)

    /** Menang satu pertandingan/permainan. */
    fun menang() = bunyi(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, DUR_MENANG)

    /** Kalah. */
    fun kalah() = bunyi(ToneGenerator.TONE_PROP_NACK, DUR_KALAH)

    /** Satu level selesai dan level berikutnya terbuka. */
    fun selesaiLevel() = bunyi(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, DUR_SELESAI_LEVEL)

    /**
     * Nada bernomor 1..4 untuk Ikuti Pola Suara: memakai nada DTMF yang
     * berbeda jelas satu sama lain agar urutan nada bisa diikuti telinga.
     */
    fun nada(indeks: Int) {
        val nada = when (indeks.coerceIn(1, 4)) {
            1 -> ToneGenerator.TONE_DTMF_1
            2 -> ToneGenerator.TONE_DTMF_4
            3 -> ToneGenerator.TONE_DTMF_7
            else -> ToneGenerator.TONE_DTMF_0
        }
        bunyi(nada, DUR_NADA)
    }

    /** Lepaskan ToneGenerator; panggil dari onDestroy Activity. */
    fun release() {
        try {
            tone?.release()
        } catch (e: Exception) {
            // Abaikan: hanya pembersihan.
        }
        tone = null
    }

    companion object {
        const val VOLUME = 60
        const val DUR_KLIK = 60
        const val DUR_GESER = 80
        const val DUR_BALIK = 80
        const val DUR_BENAR = 200
        const val DUR_SALAH = 200
        const val DUR_MENANG = 400
        const val DUR_KALAH = 300
        const val DUR_SELESAI_LEVEL = 400
        const val DUR_NADA = 280
    }
}
