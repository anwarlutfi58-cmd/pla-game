package com.pla.game.reaksicepat

/**
 * Logika Reaksi Cepat saja: konfigurasi level (ronde, target waktu, jeda),
 * status percobaan, dan hitung waktu reaksi. Tanpa tampilan.
 */
class ReaksiCepatEngine {
    enum class Fase { SIAP, MENUNGGU, SEKARANG, SELESAI }
    var fase: Fase = Fase.SIAP
        private set
    var level = 1; private set
    var konfig: ReaksiCepatKonfig = ReaksiCepatLevel.konfigurasi(1)
        private set
    /** Ronde yang sedang berjalan, mulai dari 1. */
    var rondeKe = 1; private set
    private var waktuSinyal = 0L
    var waktuReaksiTerakhir = 0L
        private set
    var terbaik: Long = Long.MAX_VALUE
        private set

    val semuaRondeSelesai: Boolean get() = rondeKe > konfig.jumlahRonde

    fun mulai(levelBaru: Int) {
        level = levelBaru
        konfig = ReaksiCepatLevel.konfigurasi(level)
        rondeKe = 1
        terbaik = Long.MAX_VALUE
        fase = Fase.SIAP
    }

    /** Jeda tunggu (milidetik) untuk ronde yang sedang berjalan. */
    fun jedaRondeIni(): Long = konfig.jedaMs[(rondeKe - 1).coerceIn(0, konfig.jedaMs.size - 1)]

    fun mulaiMenunggu() { fase = Fase.MENUNGGU }
    fun sinyalMuncul(sekarang: Long) { fase = Fase.SEKARANG; waktuSinyal = sekarang }

    /**
     * Catat ketukan saat sinyal muncul. Mengembalikan waktu reaksi;
     * ronde hanya maju bila waktu reaksi memenuhi target level.
     */
    fun ketuk(sekarang: Long): Long {
        val hasil = sekarang - waktuSinyal
        waktuReaksiTerakhir = hasil
        if (hasil < terbaik) terbaik = hasil
        if (hasil <= konfig.targetMs) rondeKe++
        fase = Fase.SELESAI
        return hasil
    }

    fun memenuhiTarget(ms: Long): Boolean = ms <= konfig.targetMs

    fun reset() { fase = Fase.SIAP }
    fun teksTerbaik(): String = if (terbaik == Long.MAX_VALUE) "" else " Waktu terbaikmu sejauh ini $terbaik milidetik."
}
