package com.pla.game.kuis

/** Bank soal Kuis kategori Umum dan Budaya: file ini hanya berisi soal umum dan budaya Indonesia. */
object KuisDataUmum {
    val soal: List<KuisSoal> = listOf(
        KuisSoal("Lambang negara Indonesia adalah?", listOf("Elang Jawa", "Garuda Pancasila", "Banteng", "Komodo"), 1),
        KuisSoal("Bahasa resmi negara Jepang adalah?", listOf("Mandarin", "Korea", "Jepang", "Thailand"), 2),
        KuisSoal("Hasil dari 15 ditambah 27 adalah?", listOf("32", "42", "52", "41"), 1),
        KuisSoal("Alat musik tradisional yang berasal dari Jawa adalah?", listOf("Gamelan", "Sasando", "Kolintang", "Tifa"), 0),
        KuisSoal("Makanan khas Palembang adalah?", listOf("Rendang", "Pempek", "Gudeg", "Papeda"), 1),
        KuisSoal("Tari Saman berasal dari daerah?", listOf("Bali", "Aceh", "Papua", "Nusa Tenggara Timur"), 1),
        KuisSoal("Rumah adat Tongkonan berasal dari?", listOf("Sumatra Utara", "Sulawesi Selatan", "Kalimantan Barat", "Jawa Tengah"), 1),
        KuisSoal("Dalam sepak bola, jumlah pemain satu tim di lapangan adalah?", listOf("9 orang", "10 orang", "11 orang", "12 orang"), 2),
        KuisSoal("Warna bendera negara Indonesia adalah?", listOf("Merah dan putih", "Merah dan kuning", "Putih dan hijau", "Merah dan biru"), 0),
        KuisSoal("Lagu kebangsaan Indonesia adalah?", listOf("Garuda Pancasila", "Indonesia Raya", "Maju Tak Gentar", "Halo-Halo Bandung"), 1)
    )
}
