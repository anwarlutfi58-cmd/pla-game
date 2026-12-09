package com.pla.game.labirin

/**
 * Penyusun teks pengumuman Labirin untuk CSR/TalkBack: pengumuman
 * pembuka (tujuan + cara + syarat menang), pengumuman sesudah langkah,
 * pengumuman menabrak dinding, dan pengumuman keadaan lengkap untuk
 * tombol "Saya di Mana". Murni teks dari keadaan [LabirinEngine], jadi
 * urutannya bisa diuji tanpa layar (AnnouncementFlowTest).
 */
object LabirinAnnouncer {

    fun namaArah(arah: LabirinEngine.Arah): String = when (arah) {
        LabirinEngine.Arah.ATAS -> "utara"
        LabirinEngine.Arah.BAWAH -> "selatan"
        LabirinEngine.Arah.KIRI -> "barat"
        LabirinEngine.Arah.KANAN -> "timur"
    }

    /** Arah-arah yang bisa dilalui dari posisi sekarang, dalam kalimat. */
    fun arahTerbuka(e: LabirinEngine): String {
        val terbuka = LabirinEngine.Arah.values().filter { !e.adaDinding(it) }.map { namaArah(it) }
        return when {
            terbuka.isEmpty() -> "Semua arah tertutup dinding"
            terbuka.size == 1 -> "Yang bisa dilalui hanya ke ${terbuka[0]}"
            else -> "Yang bisa dilalui: " + terbuka.dropLast(1).joinToString(", ") + " dan " + terbuka.last()
        }
    }

    fun posisi(e: LabirinEngine): String =
        "Kamu di baris ${e.baris + 1} kolom ${e.kolom + 1} dari ${e.ukuran()}. " +
            "Pintu keluar di baris ${e.tujuanBaris() + 1} kolom ${e.tujuanKolom() + 1}. " +
            "Jarak terdekat ke pintu keluar ${e.jarakKeKeluar()} langkah."

    /** Pengumuman pembuka level: tujuan, cara bermain, syarat menang, keadaan awal. */
    fun pembuka(e: LabirinEngine, level: Int): String =
        "Level $level Labirin. Tujuan permainan: bawa dirimu dari titik awal sampai ke pintu keluar. " +
            "Cara bermain: bergeraklah satu sel setiap langkah dengan tombol arah atau usapan pada peta; dinding menghalangi jalan, jadi dengarkan arah mana yang terbuka. " +
            "Syarat menang: kamu menang bila sampai di sel pintu keluar. " +
            posisi(e) + " " + arahTerbuka(e) + ". Sekitarmu: ${e.deskripsiSekitar()}."

    /** Pengumuman sesudah langkah yang sah. */
    fun sesudahGerak(e: LabirinEngine, arah: LabirinEngine.Arah): String =
        "Bergerak ke ${namaArah(arah)}. " + posisi(e) + " " + arahTerbuka(e) +
            ". Sekitarmu: ${e.deskripsiSekitar()}. Sudah ${e.langkah} langkah."

    /** Pengumuman langkah yang tertahan dinding. */
    fun menabrak(e: LabirinEngine, arah: LabirinEngine.Arah): String =
        "Tidak bisa ke ${namaArah(arah)}, ada dinding. Kamu tetap di tempat. " +
            posisi(e) + " " + arahTerbuka(e) + "."

    /** Pengumuman keadaan lengkap untuk tombol "Saya di Mana". */
    fun keadaan(e: LabirinEngine, level: Int): String =
        "Keadaan Labirin level $level. " + posisi(e) + " " + arahTerbuka(e) +
            ". Sekitarmu: ${e.deskripsiSekitar()}. Sudah ${e.langkah} langkah dipakai."
}
