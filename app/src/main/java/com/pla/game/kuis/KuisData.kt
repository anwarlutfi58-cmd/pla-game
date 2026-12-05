package com.pla.game.kuis

/** Data soal Kuis: file ini hanya berisi soal. Tambah soal cukup edit file ini. */
data class KuisSoal(
    val pertanyaan: String,
    val pilihan: List<String>,
    val jawabanBenar: Int
)

object KuisData {
    val soal: List<KuisSoal> = listOf(
        KuisSoal("Apa ibu kota Indonesia?", listOf("Jakarta", "Bandung", "Surabaya", "Medan"), 0),
        KuisSoal("Berapa jumlah provinsi di Pulau Jawa?", listOf("4", "5", "6", "7"), 2),
        KuisSoal("Planet terdekat dari Matahari adalah?", listOf("Venus", "Merkurius", "Bumi", "Mars"), 1),
        KuisSoal("Siapa proklamator kemerdekaan Indonesia bersama Mohammad Hatta?", listOf("Soeharto", "Soekarno", "Jenderal Sudirman", "Tan Malaka"), 1),
        KuisSoal("Hasil dari 15 ditambah 27 adalah?", listOf("32", "42", "52", "41"), 1),
        KuisSoal("Lambang negara Indonesia adalah?", listOf("Elang Jawa", "Garuda Pancasila", "Banteng", "Komodo"), 1),
        KuisSoal("Sungai terpanjang di dunia adalah?", listOf("Amazon", "Nil", "Yangtze", "Bengawan Solo"), 1),
        KuisSoal("Alat untuk mengukur suhu tubuh disebut?", listOf("Barometer", "Termometer", "Stetoskop", "Mikroskop"), 1),
        KuisSoal("Berapa jumlah sisi pada segitiga?", listOf("2", "3", "4", "5"), 1),
        KuisSoal("Bahasa resmi negara Jepang adalah?", listOf("Mandarin", "Korea", "Jepang", "Thailand"), 2),
        KuisSoal("Hewan tercepat di darat adalah?", listOf("Singa", "Cheetah", "Kuda", "Rusa"), 1),
        KuisSoal("Gas yang kita hirup untuk bernapas adalah?", listOf("Karbon dioksida", "Nitrogen", "Oksigen", "Hidrogen"), 2),
        KuisSoal("Candi Buddha terbesar di dunia yang ada di Indonesia adalah?", listOf("Prambanan", "Borobudur", "Mendut", "Penataran"), 1),
        KuisSoal("Berapa menit dalam dua jam?", listOf("60", "90", "120", "200"), 2),
        KuisSoal("Samudra terluas di dunia adalah?", listOf("Atlantik", "Hindia", "Arktik", "Pasifik"), 3)
    )
}
