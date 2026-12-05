package com.pla.game.batuguntingkertas

/** Logika Batu Gunting Kertas saja: pilihan komputer dan skor. Tanpa tampilan. */
class BatuGuntingKertasEngine {
    val pilihan = listOf("Batu", "Gunting", "Kertas")
    var skorKamu = 0; private set
    var skorKomputer = 0; private set
    var seri = 0; private set

    fun reset() { skorKamu = 0; skorKomputer = 0; seri = 0 }

    fun main(pilihanKamu: String): String {
        val komputer = pilihan.random()
        if (pilihanKamu == komputer) {
            seri++
            return "Seri. Kamu dan komputer sama-sama memilih $pilihanKamu. Skor kamu $skorKamu, komputer $skorKomputer, seri $seri."
        }
        val menang = (pilihanKamu == "Batu" && komputer == "Gunting") ||
            (pilihanKamu == "Gunting" && komputer == "Kertas") ||
            (pilihanKamu == "Kertas" && komputer == "Batu")
        return if (menang) {
            skorKamu++
            "Kamu menang ronde ini! Kamu memilih $pilihanKamu, komputer memilih $komputer. Skor kamu $skorKamu, komputer $skorKomputer, seri $seri."
        } else {
            skorKomputer++
            "Komputer menang ronde ini. Kamu memilih $pilihanKamu, komputer memilih $komputer. Skor kamu $skorKamu, komputer $skorKomputer, seri $seri."
        }
    }
}
