package com.pla.game.tebakdadu

/**
 * Logika Tebak Dadu saja: ronde, poin, dan penilaian kategori tebakan
 * terhadap hasil kocokan dadu ronde itu.
 */
class TebakDaduEngine {
    var level = 1; private set
    var ronde = 0; private set
    var poin = 0; private set

    enum class Kategori { KECIL, BESAR, GENAP, GANJIL, TEPAT_TUJUH }

    fun mulai(levelBaru: Int) {
        level = levelBaru
        ronde = 0
        poin = 0
    }

    fun jumlahRonde(): Int = TebakDaduLevel.jumlahRonde(level)
    fun target(): Int = TebakDaduLevel.targetPoin(level)

    class Hasil(val dadu1: Int, val dadu2: Int, val benar: Boolean, val poinDapat: Int) {
        val jumlah: Int get() = dadu1 + dadu2
    }

    /** Memilih kategori untuk ronde ini sekaligus mengocok dadunya. */
    fun pilih(kategori: Kategori): Hasil {
        val (a, b) = TebakDaduLevel.dadu(level, ronde)
        val jumlah = a + b
        val benar = when (kategori) {
            Kategori.KECIL -> jumlah in 2..6
            Kategori.BESAR -> jumlah in 8..12
            Kategori.GENAP -> jumlah % 2 == 0
            Kategori.GANJIL -> jumlah % 2 == 1
            Kategori.TEPAT_TUJUH -> jumlah == 7
        }
        val dapat = if (benar) (if (kategori == Kategori.TEPAT_TUJUH) 30 else 10) else 0
        poin += dapat
        ronde++
        return Hasil(a, b, benar, dapat)
    }

    fun rondeHabis(): Boolean = ronde >= jumlahRonde()
    fun targetTercapai(): Boolean = poin >= target()
}
