package com.pla.game.hanoi

/**
 * Penyusun teks pengumuman Menara Hanoi untuk CSR/TalkBack: pengumuman
 * pembuka (tujuan + cara + aturan inti + syarat menang + susunan awal),
 * pengumuman memilih tiang, pengumuman sesudah memindah (termasuk
 * susunan SEMUA tiang), alasan langkah tidak sah, dan pengumuman
 * keadaan lengkap untuk tombol "Sebutkan Keadaan". Murni teks dari
 * keadaan [HanoiEngine], jadi urutannya bisa diuji tanpa layar
 * (AnnouncementFlowTest).
 */
object HanoiAnnouncer {

    /** Susunan semua tiang dalam satu kalimat. */
    fun semuaTiang(e: HanoiEngine): String =
        (0..2).joinToString(". ") { e.deskripsiTiang(it) } + "."

    /** Pengumuman pembuka level. */
    fun pembuka(e: HanoiEngine, level: Int): String {
        val k = e.konfigurasi
        return "Level $level Menara Hanoi. Tujuan permainan: pindahkan semua ${k.cakram} cakram ke Tiang ${k.tiangTujuan + 1}. " +
            "Cara bermain: ketuk tiang asal untuk mengangkat cakram teratasnya, lalu ketuk tiang tujuan untuk meletakkannya. " +
            "Aturan inti: cakram yang lebih besar tidak boleh ditaruh di atas cakram yang lebih kecil. " +
            "Syarat menang: semua cakram sudah berada di Tiang ${k.tiangTujuan + 1} dalam paling banyak ${k.targetLangkah} langkah. " +
            "Susunan awal: " + semuaTiang(e)
    }

    /** Pengumuman saat tiang sumber dipilih (cakram diangkat). */
    fun mengangkat(e: HanoiEngine, tiang: Int): String {
        val cakram = e.atasTiang(tiang)!!
        return "Mengangkat ${e.namaCakram(cakram)} dari Tiang ${tiang + 1}. Sekarang ketuk tiang tujuan untuk meletakkannya."
    }

    /** Pengumuman sesudah cakram berhasil diletakkan: hasil + susunan semua tiang. */
    fun sesudahPindah(e: HanoiEngine, cakram: Int, dari: Int, ke: Int): String =
        "${e.namaCakram(cakram)} dipindah dari Tiang ${dari + 1} ke Tiang ${ke + 1}. " +
            "Susunan sekarang: " + semuaTiang(e) +
            " Sudah ${e.langkah} langkah dari target ${e.konfigurasi.targetLangkah}."

    /** Alasan langkah tidak sah: cakram besar di atas yang lebih kecil. */
    fun tidakSah(e: HanoiEngine, cakram: Int, tiangTujuan: Int): String =
        "Tidak bisa: ${e.namaCakram(cakram)} lebih besar dan tidak boleh ditaruh di atas cakram yang lebih kecil. " +
            "${e.deskripsiTiang(tiangTujuan)}. Pilih tiang tujuan lain."

    /** Pengumuman keadaan lengkap untuk tombol "Sebutkan Keadaan". */
    fun keadaan(e: HanoiEngine, level: Int): String =
        "Keadaan Menara Hanoi level $level. Tujuan: semua ${e.konfigurasi.cakram} cakram di Tiang ${e.konfigurasi.tiangTujuan + 1}. " +
            "Susunan sekarang: " + semuaTiang(e) +
            " Sudah ${e.langkah} langkah dari target ${e.konfigurasi.targetLangkah}."
}
