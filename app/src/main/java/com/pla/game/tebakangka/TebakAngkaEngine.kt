package com.pla.game.tebakangka

import kotlin.random.Random

/** Logika Tebak Angka saja: angka rahasia, petunjuk, jumlah percobaan. Tanpa tampilan. */
class TebakAngkaEngine {
    private var rahasia = 0
    var percobaan = 0
        private set
    var selesai = false
        private set

    fun mulai() {
        rahasia = Random.nextInt(1, 101)
        percobaan = 0
        selesai = false
    }

    /** Mengembalikan pesan petunjuk untuk satu tebakan. */
    fun tebak(angka: Int): String {
        percobaan++
        return when {
            angka == rahasia -> {
                selesai = true
                "Tepat sekali! Angka rahasianya adalah $rahasia. Kamu berhasil dalam $percobaan percobaan."
            }
            angka < rahasia -> "Terlalu kecil. Angka rahasia lebih besar dari $angka. Percobaan ke-$percobaan."
            else -> "Terlalu besar. Angka rahasia lebih kecil dari $angka. Percobaan ke-$percobaan."
        }
    }
}
