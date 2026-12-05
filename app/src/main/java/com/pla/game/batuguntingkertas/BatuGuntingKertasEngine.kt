package com.pla.game.batuguntingkertas

/**
 * Logika Batu Gunting Kertas saja: pertandingan satu level — siapa yang
 * lebih dulu mencapai target kemenangan dari BatuGuntingKertasLevel.
 */
class BatuGuntingKertasEngine {
    val pilihan = BatuGuntingKertasLevel.PILIHAN
    var level = 1; private set
    var targetMenang = 3; private set
    private var urutan: List<String> = emptyList()
    private var ronde = 0
    var skorKamu = 0; private set
    var skorKomputer = 0; private set
    var seri = 0; private set
    var matchSelesai = false; private set
    var pemainMenang = false; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        targetMenang = BatuGuntingKertasLevel.targetMenang(level)
        urutan = BatuGuntingKertasLevel.urutanKomputer(level)
        ronde = 0
        skorKamu = 0; skorKomputer = 0; seri = 0
        matchSelesai = false; pemainMenang = false
    }

    fun reset() { mulai(level) }

    fun main(pilihanKamu: String): String {
        if (matchSelesai) return "Pertandingan level $level sudah selesai."
        val komputer = urutan[ronde % urutan.size]
        ronde++
        val awalan: String
        if (pilihanKamu == komputer) {
            seri++
            awalan = "Seri. Kamu dan komputer sama-sama memilih $pilihanKamu."
        } else {
            val menang = (pilihanKamu == "Batu" && komputer == "Gunting") ||
                (pilihanKamu == "Gunting" && komputer == "Kertas") ||
                (pilihanKamu == "Kertas" && komputer == "Batu")
            if (menang) {
                skorKamu++
                awalan = "Kamu menang ronde ini! Kamu memilih $pilihanKamu, komputer memilih $komputer."
            } else {
                skorKomputer++
                awalan = "Komputer menang ronde ini. Kamu memilih $pilihanKamu, komputer memilih $komputer."
            }
        }
        val skor = "Skor kamu $skorKamu, komputer $skorKomputer, seri $seri. Target menang $targetMenang."
        if (skorKamu >= targetMenang) {
            matchSelesai = true; pemainMenang = true
            return "$awalan $skor Kamu mencapai target lebih dulu!"
        }
        if (skorKomputer >= targetMenang) {
            matchSelesai = true; pemainMenang = false
            return "$awalan $skor Komputer mencapai target lebih dulu."
        }
        return "$awalan $skor"
    }
}
