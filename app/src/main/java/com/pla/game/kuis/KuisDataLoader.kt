package com.pla.game.kuis

import android.content.Context
import kotlin.random.Random

/**
 * Wadah soal Kuis yang berasal dari gudang data TXT (assets/data/kuis).
 * Diisi sekali oleh [KuisDataLoader] saat layar Kuis dibuka; kosong
 * sebelum itu (ruang soal tetap cukup dari keluarga hitungan + bank
 * tertulis, TXT menambah keragaman soal fakta).
 */
object KuisBankTxt {
    @Volatile
    var soal: List<KuisSoal> = emptyList()
        private set

    fun isi(daftar: List<KuisSoal>) {
        soal = daftar
    }
}

/**
 * Pemuat gudang data TXT Kuis. Format berkas (satu entri per baris,
 * kolom dipisah "|"):
 *  - ibukota-provinsi.txt, ibukota-dunia.txt, unsur.txt: kiri|kanan
 *    (pasangan dua arah: tiap entri menjadi dua soal)
 *  - antonim.txt, sinonim.txt: kata|pasangannya (dua arah juga)
 *  - pasangan-fakta.txt: pertanyaan|jawaban|pengecoh1|pengecoh2|pengecoh3
 *
 * Pengecoh soal pasangan diambil dari kumpulan jawaban keluarga yang
 * sama secara deterministik (berdasarkan indeks entri), jadi daftar
 * soal yang terbentuk selalu sama di semua perangkat.
 */
object KuisDataLoader {
    private const val FOLDER = "data/kuis"

    @Volatile
    private var sudahMuat = false

    fun muat(context: Context) {
        if (sudahMuat) return
        synchronized(this) {
            if (sudahMuat) return
            KuisBankTxt.isi(bangun { nama -> baca(context, nama) })
            sudahMuat = true
        }
    }

    /** Bangun seluruh soal TXT dari pembaca berkas mentah (dipakai juga oleh uji). */
    fun bangun(baca: (String) -> List<String>): List<KuisSoal> {
            val hasil = ArrayList<KuisSoal>()
            hasil += pasanganDuaArah(
                baca("ibukota-provinsi.txt"),
                { kiri -> "Ibu kota Provinsi $kiri adalah?" },
                { kanan -> "$kanan adalah ibu kota provinsi apa?" }
            )
            hasil += pasanganDuaArah(
                baca("ibukota-dunia.txt"),
                { kiri -> "Ibu kota negara $kiri adalah?" },
                { kanan -> "$kanan adalah ibu kota negara apa?" }
            )
            hasil += pasanganDuaArah(
                baca("unsur.txt"),
                { kiri -> "Simbol kimia untuk unsur $kiri adalah?" },
                { kanan -> "Unsur dengan simbol $kanan adalah?" }
            )
            hasil += pasanganDuaArah(
                baca("antonim.txt"),
                { kiri -> "Lawan kata dari \"$kiri\" adalah?" },
                { kanan -> "Lawan kata dari \"$kanan\" adalah?" }
            )
            hasil += pasanganDuaArah(
                baca("sinonim.txt"),
                { kiri -> "Persamaan kata (sinonim) dari \"$kiri\" adalah?" },
                { kanan -> "Persamaan kata (sinonim) dari \"$kanan\" adalah?" }
            )
            hasil += fakta(baca("pasangan-fakta.txt"))
            return hasil
    }

    private fun baca(context: Context, nama: String): List<String> =
        try {
            context.assets.open("$FOLDER/$nama").bufferedReader().readLines()
                .map { it.trim() }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }

    /** Tiap baris "kiri|kanan" menjadi dua soal dengan pengecoh sekumpulan. */
    private fun pasanganDuaArah(
        baris: List<String>,
        soalKiri: (String) -> String,
        soalKanan: (String) -> String
    ): List<KuisSoal> {
        val entri = baris.mapNotNull { l ->
            val p = l.split("|")
            if (p.size == 2) p[0].trim() to p[1].trim() else null
        }
        val kumpulanKiri = entri.map { it.first }
        val kumpulanKanan = entri.map { it.second }
        val hasil = ArrayList<KuisSoal>(entri.size * 2)
        entri.forEachIndexed { i, (kiri, kanan) ->
            hasil.add(soalDariPasangan(soalKiri(kiri), kanan, kumpulanKanan, i))
            hasil.add(soalDariPasangan(soalKanan(kanan), kiri, kumpulanKiri, i + 500))
        }
        return hasil
    }

    private fun soalDariPasangan(
        pertanyaan: String,
        jawaban: String,
        kumpulan: List<String>,
        indeks: Int
    ): KuisSoal {
        val n = kumpulan.size
        val pengecoh = LinkedHashSet<String>()
        var langkah = 1
        while (pengecoh.size < 3 && n > 3) {
            val calon = kumpulan[(indeks * 3 + langkah * 7) % n]
            if (calon != jawaban) pengecoh.add(calon)
            langkah++
        }
        val rng = Random(indeks * 1_000_003L + pertanyaan.length)
        val pilihan = (listOf(jawaban) + pengecoh.toList()).shuffled(rng)
        return KuisSoal(pertanyaan, pilihan, pilihan.indexOf(jawaban))
    }

    private fun fakta(baris: List<String>): List<KuisSoal> =
        baris.mapNotNull { l ->
            val p = l.split("|")
            if (p.size != 5) return@mapNotNull null
            val jawaban = p[1].trim()
            val pilihan = (listOf(jawaban) + p.subList(2, 5).map { it.trim() })
                .shuffled(Random(l.hashCode().toLong()))
            KuisSoal(p[0].trim(), pilihan, pilihan.indexOf(jawaban))
        }
}
