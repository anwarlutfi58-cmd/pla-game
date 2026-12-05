package com.pla.game.kuis

/** Logika Kuis saja: soal satu level, skor, penilaian. Tanpa tampilan. */
class KuisEngine {
    private var daftar: List<KuisSoal> = emptyList()
    var level = 1; private set
    var indeks = 0; private set
    var skor = 0; private set
    var sudahJawab = false; private set
    val total: Int get() = daftar.size
    val soalSekarang: KuisSoal get() = daftar[indeks]
    val isTerakhir: Boolean get() = indeks >= daftar.size - 1

    fun mulai(levelBaru: Int) {
        level = levelBaru
        daftar = KuisLevelGenerator.soalUntukLevel(level)
        indeks = 0; skor = 0; sudahJawab = false
    }

    fun jawab(pilihan: Int): String? {
        if (sudahJawab) return null
        sudahJawab = true
        val soal = soalSekarang
        return if (pilihan == soal.jawabanBenar) {
            skor += 10
            "Benar! Skor menjadi $skor."
        } else {
            "Kurang tepat. Jawaban yang benar: ${soal.pilihan[soal.jawabanBenar]}. Skor tetap $skor."
        }
    }

    fun berikutnya(): Boolean {
        if (isTerakhir) return false
        indeks++; sudahJawab = false; return true
    }
}
