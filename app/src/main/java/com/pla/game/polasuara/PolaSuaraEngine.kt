package com.pla.game.polasuara

/**
 * Logika Ikuti Pola Suara saja: urutan nada level ini dan pemeriksaan
 * tekanan pemain nada demi nada.
 */
class PolaSuaraEngine {
    var level = 1; private set
    var urutan: List<Int> = emptyList(); private set
    var posisiInput = 0; private set
    var gagal = false; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        urutan = PolaSuaraLevel.urutan(level)
        posisiInput = 0
        gagal = false
    }

    /** Hasil tekanan satu nada: 1 = urutan selesai, 0 = benar lanjut, -1 = salah. */
    fun tekan(nada: Int): Int {
        if (gagal || posisiInput >= urutan.size) return -1
        if (nada != urutan[posisiInput]) {
            gagal = true
            return -1
        }
        posisiInput++
        return if (posisiInput >= urutan.size) 1 else 0
    }

    fun selesai(): Boolean = !gagal && posisiInput >= urutan.size && urutan.isNotEmpty()
}
