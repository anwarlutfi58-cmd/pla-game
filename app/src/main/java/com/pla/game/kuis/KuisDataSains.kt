package com.pla.game.kuis

/** Bank soal Kuis kategori Sains: file ini hanya berisi soal sains dan matematika dasar. */
object KuisDataSains {
    val soal: List<KuisSoal> = listOf(
        KuisSoal("Planet terdekat dari Matahari adalah?", listOf("Venus", "Merkurius", "Bumi", "Mars"), 1),
        KuisSoal("Alat untuk mengukur suhu tubuh disebut?", listOf("Barometer", "Termometer", "Stetoskop", "Mikroskop"), 1),
        KuisSoal("Berapa jumlah sisi pada segitiga?", listOf("2", "3", "4", "5"), 1),
        KuisSoal("Hewan tercepat di darat adalah?", listOf("Singa", "Cheetah", "Kuda", "Rusa"), 1),
        KuisSoal("Gas yang kita hirup untuk bernapas adalah?", listOf("Karbon dioksida", "Nitrogen", "Oksigen", "Hidrogen"), 2),
        KuisSoal("Berapa menit dalam dua jam?", listOf("60", "90", "120", "200"), 2),
        KuisSoal("Air mendidih pada suhu berapa derajat Celsius?", listOf("50", "80", "100", "120"), 2),
        KuisSoal("Benda yang dapat menarik besi disebut?", listOf("Pegas", "Magnet", "Karet", "Plastik"), 1),
        KuisSoal("Proses tumbuhan membuat makanan dengan bantuan cahaya matahari disebut?", listOf("Respirasi", "Fotosintesis", "Fermentasi", "Penguapan"), 1),
        KuisSoal("Satuan untuk mengukur berat adalah?", listOf("Meter", "Liter", "Kilogram", "Detik"), 2)
    )
}
