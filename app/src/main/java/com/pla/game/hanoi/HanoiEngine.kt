package com.pla.game.hanoi

/**
 * Logika Menara Hanoi saja: tiga tiang sebagai tumpukan cakram
 * (indeks cakram 0 = terbesar), aturan pindah, dan keadaan selesai.
 */
class HanoiEngine {
    var level = 1; private set
    lateinit var konfigurasi: HanoiLevel.Konfigurasi; private set
    /** tiang[t] = daftar cakram dari bawah ke atas. */
    val tiang = Array(3) { mutableListOf<Int>() }
    var langkah = 0; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        konfigurasi = HanoiLevel.konfigurasi(level)
        for (t in 0..2) tiang[t].clear()
        // Isi dari cakram terbesar ke terkecil sesuai posisi awal.
        for (cakram in 0 until konfigurasi.cakram) {
            tiang[konfigurasi.posisiAwal[cakram]].add(cakram)
        }
        for (t in 0..2) tiang[t].sortDescending()
        langkah = 0
    }

    fun namaCakram(cakram: Int): String = "cakram ${konfigurasi.cakram - cakram}"

    fun atasTiang(t: Int): Int? = tiang[t].lastOrNull()

    /** Memindahkan cakram teratas dari tiang asal ke tiang tujuan bila sah. */
    fun pindah(dari: Int, ke: Int): Boolean {
        if (dari == ke) return false
        val cakram = atasTiang(dari) ?: return false
        val atasTujuan = atasTiang(ke)
        if (atasTujuan != null && atasTujuan < cakram) return false
        tiang[dari].removeAt(tiang[dari].size - 1)
        tiang[ke].add(cakram)
        langkah++
        return true
    }

    fun selesai(): Boolean = tiang[konfigurasi.tiangTujuan].size == konfigurasi.cakram

    fun melebihiTarget(): Boolean = langkah > konfigurasi.targetLangkah

    fun deskripsiTiang(t: Int): String {
        if (tiang[t].isEmpty()) return "Tiang ${t + 1} kosong"
        val isi = tiang[t].joinToString(", ") { namaCakram(it) }
        return "Tiang ${t + 1} berisi, dari bawah ke atas: $isi. Paling atas ${namaCakram(tiang[t].last())}"
    }
}
