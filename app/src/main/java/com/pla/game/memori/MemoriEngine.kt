package com.pla.game.memori

/** Logika Memori Pasangan saja: susunan kartu level ini, kartu terbuka, pasangan ditemukan. Tanpa tampilan. */
class MemoriEngine {
    var level = 1; private set
    var kartu: List<String> = emptyList()
        private set
    val terbuka = mutableSetOf<Int>()
    val ketemu = mutableSetOf<Int>()
    var pertama: Int = -1
        private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        kartu = MemoriLevel.susunanUntuk(level)
        terbuka.clear()
        ketemu.clear()
        pertama = -1
    }

    sealed class Hasil {
        data class BukaPertama(val nama: String) : Hasil()
        data class Pasangan(val nama: String, val selesai: Boolean) : Hasil()
        data class Beda(val nama1: String, val nama2: String) : Hasil()
        object Abaikan : Hasil()
    }

    fun buka(posisi: Int): Hasil {
        if (posisi in ketemu || posisi in terbuka) return Hasil.Abaikan
        terbuka.add(posisi)
        if (pertama == -1) {
            pertama = posisi
            return Hasil.BukaPertama(kartu[posisi])
        }
        val p1 = pertama
        pertama = -1
        return if (kartu[p1] == kartu[posisi]) {
            ketemu.add(p1); ketemu.add(posisi)
            terbuka.remove(p1); terbuka.remove(posisi)
            Hasil.Pasangan(kartu[posisi], ketemu.size == kartu.size)
        } else {
            val n1 = kartu[p1]; val n2 = kartu[posisi]
            terbuka.remove(p1); terbuka.remove(posisi)
            Hasil.Beda(n1, n2)
        }
    }

    fun jumlahPasangan(): Int = kartu.size / 2
    fun jumlahPasanganKetemu(): Int = ketemu.size / 2
}
