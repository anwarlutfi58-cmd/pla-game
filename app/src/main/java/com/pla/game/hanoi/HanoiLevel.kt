package com.pla.game.hanoi

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil level Menara Hanoi: jumlah cakram, tiang awal & tujuan,
 * susunan awal (hasil langkah-langkah sah berbenih dari menara penuh),
 * dan target langkah = penyelesaian optimal (dihitung BFS) + kelonggaran.
 * Semua deterministik dari nomor level.
 */
object HanoiLevel {
    fun jumlahCakram(level: Int): Int = 3 + (level - 1) / 125 % 6

    class Konfigurasi(
        val cakram: Int,
        val tiangAwal: Int,
        val tiangTujuan: Int,
        /** posisi[i] = tiang tempat cakram ke-i (0 = cakram terbesar). */
        val posisiAwal: IntArray,
        val targetLangkah: Int
    )

    private fun kode(posisi: IntArray): Int {
        var k = 0
        var pangkat = 1
        for (p in posisi) {
            k += p * pangkat
            pangkat *= 3
        }
        return k
    }

    /** Jarak optimal dari satu susunan ke susunan menara penuh di tiang tujuan (BFS). */
    fun jarakOptimal(posisi: IntArray, tujuan: Int): Int {
        val n = posisi.size
        val goal = IntArray(n) { tujuan }
        if (posisi.contentEquals(goal)) return 0
        val total = Math.pow(3.0, n.toDouble()).toInt()
        val jarak = IntArray(total) { -1 }
        val antre = ArrayDeque<Int>()
        jarak[kode(posisi)] = 0
        antre.add(kode(posisi))
        val pos = posisi.copyOf()
        while (antre.isNotEmpty()) {
            val kini = antre.removeFirst()
            // uraikan kode ke posisi
            var sisa = kini
            for (i in 0 until n) {
                pos[i] = sisa % 3
                sisa /= 3
            }
            // cakram teratas tiap tiang = cakram terkecil di tiang itu
            val atas = intArrayOf(-1, -1, -1)
            for (i in n - 1 downTo 0) atas[pos[i]] = i
            for (dari in 0..2) {
                val cakram = atas[dari]
                if (cakram < 0) continue
                for (ke in 0..2) {
                    if (ke == dari) continue
                    val atasTujuan = atas[ke]
                    if (atasTujuan >= 0 && atasTujuan < cakram) continue
                    val lama = pos[cakram]
                    pos[cakram] = ke
                    val kodeBaru = kode(pos)
                    pos[cakram] = lama
                    if (jarak[kodeBaru] < 0) {
                        jarak[kodeBaru] = jarak[kini] + 1
                        if (kodeBaru == kode(goal)) return jarak[kodeBaru]
                        antre.add(kodeBaru)
                    }
                }
            }
        }
        return jarak[kode(goal)]
    }

    fun konfigurasi(level: Int): Konfigurasi {
        val n = jumlahCakram(level)
        // Indeks global di antara semua level yang jumlah cakramnya sama
        // (jumlah cakram berputar tiap 125 level, jadi satu nilai n bisa
        // muncul di dua tingkat: indeks globalnya 0..249).
        val indeksGlobal = ((level - 1) / 125 / 6) * 125 + (level - 1) % 125
        // Ruang kombinasi (posisi cakram x tiang awal x tiang tujuan x
        // kelonggaran target) adalah 3^n x 6 x 5, untuk n = 3 saja sudah
        // 810, jauh di atas 250 level per nilai n. Level dipilih sebagai
        // kombinasi bukan-tujuan ke-indeksGlobal dari titik awal berbenih n,
        // jadi dua level dengan jumlah cakram sama TIDAK PERNAH berbagi
        // konfigurasi yang sama.
        var total = 30
        repeat(n) { total *= 3 }
        val titikAwal = Random(InstallSeed.mix(18L, n)).nextInt(total)
        var terhitung = -1
        var combo = titikAwal
        var posisi = IntArray(n)
        var awal = 0
        var tujuan = 0
        var kelonggaran = 2
        while (true) {
            kelonggaran = 2 + combo % 5
            val sisaCombo = combo / 5
            val nilaiPosisi = sisaCombo / 6
            awal = (sisaCombo % 6) / 2
            tujuan = (awal + 1 + (sisaCombo % 2)) % 3
            var sisa = nilaiPosisi
            for (i in 0 until n) {
                posisi[i] = sisa % 3
                sisa /= 3
            }
            val sudahTujuan = posisi.all { it == tujuan }
            if (!sudahTujuan) {
                terhitung++
                if (terhitung == indeksGlobal) break
            }
            combo = (combo + 1) % total
        }
        val optimal = jarakOptimal(posisi, tujuan)
        return Konfigurasi(n, awal, tujuan, posisi, optimal + kelonggaran)
    }

    fun deskriptor(level: Int): String {
        val k = konfigurasi(level)
        return "cakram=${k.cakram};awal=${k.tiangAwal};tujuan=${k.tiangTujuan};posisi=${k.posisiAwal.joinToString(",")};target=${k.targetLangkah}"
    }
}
