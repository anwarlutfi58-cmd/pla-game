package com.pla.game.labirin

/**
 * Logika Labirin saja: peta level ini, posisi pemain, gerakan empat
 * arah dengan pemeriksaan dinding, dan keadaan sampai keluar.
 */
class LabirinEngine {
    var level = 1; private set
    private lateinit var peta: LabirinLevel.Peta
    var baris = 0; private set
    var kolom = 0; private set
    var langkah = 0; private set

    enum class Arah { ATAS, BAWAH, KIRI, KANAN }

    fun mulai(levelBaru: Int) {
        level = levelBaru
        peta = LabirinLevel.peta(level)
        baris = peta.awal / peta.ukuran
        kolom = peta.awal % peta.ukuran
        langkah = 0
    }

    fun ukuran(): Int = peta.ukuran

    /** Apakah ada dinding dari posisi sekarang ke arah itu. */
    fun adaDinding(arah: Arah): Boolean {
        val n = peta.ukuran
        val idx = baris * n + kolom
        return when (arah) {
            Arah.ATAS -> baris == 0 || peta.dindingBawah[idx - n]
            Arah.BAWAH -> baris == n - 1 || peta.dindingBawah[idx]
            Arah.KIRI -> kolom == 0 || peta.dindingKanan[idx - 1]
            Arah.KANAN -> kolom == n - 1 || peta.dindingKanan[idx]
        }
    }

    /** Bergerak satu sel bila tidak ada dinding. True bila benar-benar bergerak. */
    fun gerak(arah: Arah): Boolean {
        if (adaDinding(arah)) return false
        when (arah) {
            Arah.ATAS -> baris--
            Arah.BAWAH -> baris++
            Arah.KIRI -> kolom--
            Arah.KANAN -> kolom++
        }
        langkah++
        return true
    }

    fun tujuanBaris(): Int = peta.tujuan / peta.ukuran
    fun tujuanKolom(): Int = peta.tujuan % peta.ukuran

    fun sampaiKeluar(): Boolean = baris == tujuanBaris() && kolom == tujuanKolom()

    /**
     * Jarak jalur terpendek (jumlah langkah) dari posisi sekarang ke
     * pintu keluar, dihitung BFS mengikuti dinding peta. -1 bila tidak
     * ada jalan (tidak terjadi pada peta yang dibangkitkan LabirinLevel).
     */
    fun jarakKeKeluar(): Int {
        val n = peta.ukuran
        val awalIdx = baris * n + kolom
        if (awalIdx == peta.tujuan) return 0
        val jarak = IntArray(n * n) { -1 }
        val antre = ArrayDeque<Int>()
        jarak[awalIdx] = 0
        antre.add(awalIdx)
        while (antre.isNotEmpty()) {
            val idx = antre.removeFirst()
            val b = idx / n
            val k = idx % n
            val tetangga = mutableListOf<Int>()
            if (!(b == 0 || peta.dindingBawah[idx - n])) tetangga.add(idx - n) // utara
            if (!(b == n - 1 || peta.dindingBawah[idx])) tetangga.add(idx + n) // selatan
            if (!(k == 0 || peta.dindingKanan[idx - 1])) tetangga.add(idx - 1) // barat
            if (!(k == n - 1 || peta.dindingKanan[idx])) tetangga.add(idx + 1) // timur
            for (t in tetangga) {
                if (jarak[t] < 0) {
                    jarak[t] = jarak[idx] + 1
                    if (t == peta.tujuan) return jarak[t]
                    antre.add(t)
                }
            }
        }
        return jarak[peta.tujuan]
    }

    /** Deskripsi sekeliling untuk pengumuman TalkBack. */
    fun deskripsiSekitar(): String {
        val bagian = mutableListOf<String>()
        bagian.add(if (adaDinding(Arah.ATAS)) "utara dinding" else "utara terbuka")
        bagian.add(if (adaDinding(Arah.BAWAH)) "selatan dinding" else "selatan terbuka")
        bagian.add(if (adaDinding(Arah.KIRI)) "barat dinding" else "barat terbuka")
        bagian.add(if (adaDinding(Arah.KANAN)) "timur dinding" else "timur terbuka")
        return bagian.joinToString(", ")
    }

    /** Peta teks untuk pemain awas: O = kamu, X = pintu keluar, titik = jalan. */
    fun petaTeks(): String {
        val n = peta.ukuran
        val sb = StringBuilder()
        for (r in 0 until n) {
            for (c in 0 until n) {
                sb.append(
                    when {
                        r == baris && c == kolom -> " O "
                        r == tujuanBaris() && c == tujuanKolom() -> " X "
                        else -> " . "
                    }
                )
            }
            sb.append("\n")
        }
        return sb.toString()
    }
}
