package com.pla.game.kuis

/** Bank soal Kuis kategori Geografi: file ini hanya berisi soal geografi. */
object KuisDataGeografi {
    val soal: List<KuisSoal> = listOf(
        KuisSoal("Apa ibu kota Indonesia?", listOf("Jakarta", "Bandung", "Surabaya", "Medan"), 0),
        KuisSoal("Berapa jumlah provinsi di Pulau Jawa?", listOf("4", "5", "6", "7"), 2),
        KuisSoal("Sungai terpanjang di dunia adalah?", listOf("Amazon", "Nil", "Yangtze", "Bengawan Solo"), 1),
        KuisSoal("Samudra terluas di dunia adalah?", listOf("Atlantik", "Hindia", "Arktik", "Pasifik"), 3),
        KuisSoal("Candi Buddha terbesar di dunia yang ada di Indonesia adalah?", listOf("Prambanan", "Borobudur", "Mendut", "Penataran"), 1),
        KuisSoal("Gunung tertinggi di Indonesia adalah?", listOf("Semeru", "Puncak Jaya", "Kerinci", "Rinjani"), 1),
        KuisSoal("Apa ibu kota negara Malaysia?", listOf("Kuala Lumpur", "Bangkok", "Manila", "Hanoi"), 0),
        KuisSoal("Pulau terbesar yang sebagian wilayahnya milik Indonesia adalah?", listOf("Sumatra", "Kalimantan", "Sulawesi", "Jawa"), 1),
        KuisSoal("Selat yang memisahkan Pulau Jawa dan Sumatra adalah?", listOf("Selat Sunda", "Selat Malaka", "Selat Lombok", "Selat Makassar"), 0),
        KuisSoal("Danau terbesar di Indonesia adalah?", listOf("Danau Toba", "Danau Singkarak", "Danau Poso", "Danau Matano"), 0)
    )
}
