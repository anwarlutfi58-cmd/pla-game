package com.pla.game.tebakkata

import kotlin.random.Random

/** Satu kata tebakan: katanya dan petunjuk yang dibacakan untuk pemain. */
data class KataTebakan(val kata: String, val petunjuk: String)

/**
 * Bank 1000 kata Tebak Kata, digabung dari file per kategori
 * (TebakKataDataHewan, TebakKataDataBuahSayur, TebakKataDataBenda,
 * TebakKataDataMakanan, TebakKataDataProfesi, TebakKataDataTempat,
 * TebakKataDataAlam, TebakKataDataKendaraan, TebakKataDataTubuh,
 * TebakKataDataSekolah, TebakKataDataFrasa) — semuanya unik, tanpa
 * pengulangan. Level 1..1000 memetakan satu-satu ke 1000 kata ini lewat
 * urutan acak tetap (benih tetap, jadi urutannya sama di semua perangkat).
 */
object TebakKataData {
    val bank: List<KataTebakan> = run {
        val hasil = mutableListOf<KataTebakan>()
        fun tambah(kategori: String, daftar: List<String>) {
            for (kata in daftar) hasil.add(KataTebakan(kata, buatPetunjuk(kata, kategori)))
        }
        tambah(TebakKataDataHewan.KATEGORI, TebakKataDataHewan.kata)
        tambah(TebakKataDataBuahSayur.KATEGORI, TebakKataDataBuahSayur.kata)
        tambah(TebakKataDataBenda.KATEGORI, TebakKataDataBenda.kata)
        tambah(TebakKataDataMakanan.KATEGORI, TebakKataDataMakanan.kata)
        tambah(TebakKataDataProfesi.KATEGORI, TebakKataDataProfesi.kata)
        tambah(TebakKataDataTempat.KATEGORI, TebakKataDataTempat.kata)
        tambah(TebakKataDataAlam.KATEGORI, TebakKataDataAlam.kata)
        tambah(TebakKataDataKendaraan.KATEGORI, TebakKataDataKendaraan.kata)
        tambah(TebakKataDataTubuh.KATEGORI, TebakKataDataTubuh.kata)
        tambah(TebakKataDataSekolah.KATEGORI, TebakKataDataSekolah.kata)
        tambah(TebakKataDataFrasa.KATEGORI, TebakKataDataFrasa.kata)
        hasil
    }

    /** Permutasi tetap indeks bank: level L memakai bank[urutan[L-1]]. */
    private val urutan: List<Int> = bank.indices.toList().shuffled(Random(987_654_321L))

    /** Kata untuk satu level (1..1000), dijamin berbeda untuk tiap level. */
    fun untukLevel(level: Int): KataTebakan {
        val idx = (level - 1).coerceIn(0, bank.size - 1)
        return bank[urutan[idx]]
    }

    private fun buatPetunjuk(kata: String, kategori: String): String {
        val huruf = kata.count { it.isLetter() }
        val jumlahKata = kata.split(' ', '-').filter { it.isNotEmpty() }.size
        val awal = kata.firstOrNull { it.isLetter() }
        return buildString {
            append("Kategori: $kategori. ")
            if (jumlahKata > 1) append("Terdiri dari $jumlahKata kata, ")
            append("jumlah hurufnya $huruf")
            if (awal != null) append(", dan huruf pertamanya $awal")
            append(".")
        }
    }
}
