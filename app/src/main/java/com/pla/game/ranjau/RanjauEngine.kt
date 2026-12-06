package com.pla.game.ranjau

/**
 * Logika Ranjau saja: papan, ranjau, sel terbuka, angka petunjuk,
 * dan keadaan selesai/gagal. Ketukan pertama tidak pernah kena ranjau:
 * ranjau di sel pertama dipindah ke sel kosong pertama.
 */
class RanjauEngine {
    var level = 1; private set
    var ukuran = 5; private set
    private var ranjau = mutableSetOf<Int>()
    val terbuka = mutableListOf<Boolean>()
    var kenaRanjau = false; private set
    var sudahKetuk = false; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        ukuran = RanjauLevel.ukuran(level)
        ranjau = RanjauLevel.posisiRanjau(level).toMutableSet()
        terbuka.clear()
        repeat(ukuran * ukuran) { terbuka.add(false) }
        kenaRanjau = false
        sudahKetuk = false
    }

    fun totalSel(): Int = ukuran * ukuran
    fun jumlahRanjau(): Int = ranjau.size
    fun isRanjau(posisi: Int): Boolean = posisi in ranjau

    fun angkaDi(posisi: Int): Int {
        val r = posisi / ukuran
        val c = posisi % ukuran
        var hitung = 0
        for (dr in -1..1) for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until ukuran && nc in 0 until ukuran && (nr * ukuran + nc) in ranjau) hitung++
        }
        return hitung
    }

    /** Membuka satu sel (dengan banjir buka untuk daerah angka nol). True bila aman. */
    fun buka(posisi: Int): Boolean {
        if (kenaRanjau || terbuka[posisi]) return !isRanjau(posisi)
        if (!sudahKetuk) {
            sudahKetuk = true
            if (isRanjau(posisi)) {
                ranjau.remove(posisi)
                var pengganti = 0
                while (pengganti == posisi || isRanjau(pengganti)) pengganti++
                ranjau.add(pengganti)
            }
        }
        if (isRanjau(posisi)) {
            terbuka[posisi] = true
            kenaRanjau = true
            return false
        }
        val tumpukan = mutableListOf(posisi)
        while (tumpukan.isNotEmpty()) {
            val p = tumpukan.removeAt(tumpukan.size - 1)
            if (terbuka[p] || isRanjau(p)) continue
            terbuka[p] = true
            if (angkaDi(p) == 0) {
                val r = p / ukuran
                val c = p % ukuran
                for (dr in -1..1) for (dc in -1..1) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until ukuran && nc in 0 until ukuran) tumpukan.add(nr * ukuran + nc)
                }
            }
        }
        return true
    }

    fun selAmanTerbuka(): Int = terbuka.indices.count { terbuka[it] && !isRanjau(it) }

    fun selesai(): Boolean = !kenaRanjau && selAmanTerbuka() == totalSel() - jumlahRanjau()
}
