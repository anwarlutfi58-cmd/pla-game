package com.pla.game.reaksicepat

/** Logika Reaksi Cepat saja: status percobaan dan hitung waktu reaksi. Tanpa tampilan. */
class ReaksiCepatEngine {
    enum class Fase { SIAP, MENUNGGU, SEKARANG, SELESAI }
    var fase: Fase = Fase.SIAP
        private set
    private var waktuSinyal = 0L
    var waktuReaksiTerakhir = 0L
        private set
    var terbaik: Long = Long.MAX_VALUE
        private set

    fun mulaiMenunggu() { fase = Fase.MENUNGGU }
    fun sinyalMuncul(sekarang: Long) { fase = Fase.SEKARANG; waktuSinyal = sekarang }
    fun ketuk(sekarang: Long): Long {
        val hasil = sekarang - waktuSinyal
        waktuReaksiTerakhir = hasil
        if (hasil < terbaik) terbaik = hasil
        fase = Fase.SELESAI
        return hasil
    }
    fun reset() { fase = Fase.SIAP }
    fun teksTerbaik(): String = if (terbaik == Long.MAX_VALUE) "" else " Waktu terbaikmu sejauh ini $terbaik milidetik."
}
