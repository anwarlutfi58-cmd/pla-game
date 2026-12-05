package com.pla.game.tekateki

/** Logika Teka-Teki saja: urutan soal, skor, penilaian jawaban. Tanpa tampilan. */
class TekaTekiEngine {
    private var daftar: List<TekaTekiSoal> = emptyList()
    var indeks: Int = 0
        private set
    var skor: Int = 0
        private set
    var sudahJawab: Boolean = false
        private set

    val total: Int get() = daftar.size
    val soalSekarang: TekaTekiSoal get() = daftar[indeks]
    val isTerakhir: Boolean get() = indeks >= daftar.size - 1

    fun mulai() {
        daftar = TekaTekiData.soal.shuffled()
        indeks = 0
        skor = 0
        sudahJawab = false
    }

    /** Mengembalikan pesan hasil jawaban, atau null bila sudah menjawab soal ini. */
    fun jawab(pilihan: Int): String? {
        if (sudahJawab) return null
        sudahJawab = true
        val soal = soalSekarang
        val benar = pilihan == soal.jawabanBenar
        if (benar) skor += 10
        val teksBenar = soal.pilihan[soal.jawabanBenar]
        return if (benar) {
            "Benar! Skor bertambah 10 menjadi $skor. ${soal.penjelasan}"
        } else {
            "Kurang tepat. Jawaban yang benar: $teksBenar. ${soal.penjelasan}"
        }
    }

    fun berikutnya(): Boolean {
        if (isTerakhir) return false
        indeks++
        sudahJawab = false
        return true
    }
}
